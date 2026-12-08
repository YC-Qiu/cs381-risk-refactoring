# CS381 Software Design Principles and Practices

Project: Final Report — Risk Game Refactoring

## Contributors

Yucheng Qiu — individual refactoring project. The starting application was developed by Team 13 for the earlier Software Quality Engineering course. This submission builds on that team implementation. My work for CS381 is the controller boundary, grouped state transitions, dice abstraction, regression tests, and the design analysis presented below.

## Option

Option 2: Refactor a Previous Project

## Link to the Project GitHub Repository

Submission repository: https://github.com/YC-Qiu/cs381-risk-refactoring

Original team repository: https://github.com/nu-cs-sqe/course-project-20252603-team-13-20252603

Baseline commit: 8b081cdbbea0bd10b669f559608678cb08d214f8. The before diagram describes this revision. The after diagram describes the submitted source in src/main/java; the new regression tests are in src/test/java/controller/GameControllerTest.java.

## Software Requirements

### Purpose, users, and scope

The application lets two to six people play a local, turn-based Risk game on one computer. Players choose names and colors, claim territories, place armies, reinforce, attack, and fortify. The game tracks territory ownership, army counts, turn order, elimination, and victory. Target users are small groups who want to play through a graphical board without tracking these values manually.

The project preserves the existing 42-territory game and JavaFX interface while making gameplay coordination easier to test and change. Online multiplayer, saved games, cards, and AI opponents are outside this refactoring scope. Victory means controlling all 42 territories. The existing interface uses the maximum legal dice counts, places one army per click, and transfers one army per fortification action. Multiple legal fortification actions may occur before the player ends that phase; the application does not enforce the board game’s single-move restriction.

### Use cases

The primary actor in UC-01 is the group setting up a game. In UC-02 through UC-06, it is the current player. These flows describe normal gameplay with all simulation switches disabled.

#### UC-01: Start a new game

Precondition: The main menu is open. Success: A game exists with 2–6 distinct players, an unclaimed board, a fixed randomized turn order, and the first player ready to claim a territory.

1. The group selects Start Game. The system displays the six available colors.

2. Each player selects an unused color. The system opens a name entry popup.

3. The player enters a name and joins. The system records the selection and disables that color.

4. After at least two players have joined, the group selects Start. The system validates the player count, distinct names and colors, and the 15-character name limit.

5. The system creates the 42 territories, assigns starting army budgets, randomizes the turn order once, and displays the board and current player.

Alternatives: Blank names cannot be submitted through the popup. Fewer than two players keeps Start disabled. Duplicate names/colors, oversized names, or invalid player counts submitted to the setup service are rejected before a game is returned.

#### UC-02: Claim an unowned territory

Precondition: The game is in SETUP / TERRITORY_SELECTION. Success: One previously unowned territory belongs to the current player and contains one army.

1. The system shows the current player and available territories.

2. The player clicks an unowned territory. The system validates the player, setup stage, and ownership.

3. The system assigns ownership, places one army, deducts it from the player’s starting allocation, and advances the draft turn.

4. Players repeat the action until all 42 territories are owned. The system advances to initial army placement.

Alternatives: Selecting an occupied territory or acting out of turn is rejected. Ownership, army counts, and current player remain unchanged.

#### UC-03: Place initial armies

Precondition: Every territory is claimed and SETUP / INITIAL_ARMY_PLACEMENT is active. Success: All starting armies are placed and the first normal turn begins.

1. The system identifies the current player and remaining starting armies.

2. The player clicks an owned territory. The system checks ownership and allocation, adds one army, and reduces the remaining allocation by one.

3. The system advances placement to the next eligible player. Players repeat until everyone has placed their starting armies.

4. The system calculates the first turn’s reinforcement allocation and enters REINFORCEMENT for the first player in the turn order.

Alternatives: Placement on another player’s territory, an out-of-turn request, or an amount exceeding the allocation is rejected before changing armies. The controller/service API also accepts a batch amount; the interface supplies one.

#### UC-04: Reinforce owned territories

Precondition: A normal turn has begun in REINFORCEMENT. Success: All newly granted armies are placed and the game enters ATTACK.

1. The system grants max(3, floor(owned territories / 3)) armies plus bonuses for completely owned continents, and displays the allocation.

2. The player clicks an owned territory. The system validates the request, places one army, and updates the remaining allocation.

3. The player repeats placement until no reinforcements remain. The system automatically changes the phase to ATTACK.

Alternatives: Invalid ownership, a nonpositive amount, or an amount larger than the remaining allocation is rejected. A controller request to end the phase while armies remain is rejected; the interface exposes no early reinforcement-skip action.

#### UC-05: Attack and complete a conquest

Precondition: ATTACK is active, the game is unfinished, and no prior conquest move is pending. Success: A battle updates armies; a conquest also updates ownership, elimination, and possibly victory.

1. The player selects an enemy target and an eligible adjacent owned source. The system shows the attack confirmation and maximum legal dice counts.

2. The player confirms the attack. The system validates ownership, adjacency, armies, board membership, phase, and dice counts before resolving the round.

3. The system rolls and sorts the dice, compares corresponding rolls, and removes losing armies. Ties favor the defender. The interface displays the result.

4. If defenders remain, the player may attack again or end ATTACK. If the target reaches zero armies, the system requires a conquest move before another attack or phase change.

5. The player chooses a movement amount within the displayed bounds. If only one amount is legal, the system applies it automatically. At least the attacking dice count must move and at least one army must remain at the source.

6. The system transfers armies and ownership, clears the pending conquest, eliminates a defender with no territories, and checks victory. A player controlling all 42 territories is recorded as winner and shown the winner screen.

Alternatives: Canceling confirmation leaves the board unchanged. An illegal attack or conquest amount is rejected before the relevant mutation. A pending conquest blocks ending ATTACK. After victory, gameplay services reject further turns or attacks.

#### UC-06: Fortify or end the turn

Precondition: The player has ended ATTACK with no pending conquest. Success: Any legal movement is applied and the next active player receives a fresh reinforcement allocation.

1. The player selects End Attack. The system enters FORTIFY and highlights eligible source territories.

2. To move an army, the player selects an owned source with more than one army and an owned destination connected through owned territories.

3. The system validates the path and remaining source army, transfers one army, and refreshes the board. The player may make another legal transfer under the existing implementation.

4. The player selects End Fortify, with or without moving armies. The system skips eliminated players, calculates the next active player’s reinforcements, and updates player, allocation, and phase together.

Alternatives: An enemy destination, disconnected path, same source/destination, or amount that empties the source is rejected. Ending a turn outside FORTIFY is rejected without advancing the player.

## Software Architectural Design

### Architectural choice

The application uses an in-process layered design with an MVC-style separation. JavaFX views gather input and display state. GameController coordinates use cases and delegates rule decisions to services. Services work with GameState, Player, Territory, and domain catalogs. ui.Main assembles the normal application’s dependencies. There is no persistence or network layer.

The separation is pragmatic: views still read domain objects to render the board, so this is not a strict layered architecture in which each layer sees only its immediate neighbor. GameMainUI also keeps animation, selection state, localization, and disabled development simulation helpers. These are presentation concerns; normal gameplay commands now pass through GameController. Compatibility constructors call the Main factory, so dependency composition has a central location but is not completely isolated from every view constructor.

MVC fits because the project has substantial interaction and display logic over a shared game model. A layered monolith keeps rule checks local and makes a turn easy to follow. Microservices would add serialization, deployment, and consistency problems to a single-computer game without independent scaling needs. An event-driven backend could help future replay or networking, but an event bus is unnecessary for the current synchronous turn flow. JavaFX event callbacks remain appropriate for presentation.

### Quality attribute priorities and scenarios

Priority order: (1) correctness, because a broken turn or conquest invalidates a game; (2) maintainability, because the purpose of the refactoring is to localize future changes; (3) testability, because random combat and multi-step transitions need reproducible verification; (4) usability, because players need clear phase and action feedback. Performance is secondary for a local 42-territory board; no latency benchmark is claimed.

#### QA-1: Correctness — reject an invalid transition

Source: a player command or controller client. Stimulus: request End Turn during ATTACK. Environment: an unfinished game with allocated armies. Artifact: GameFlowService and GameState. Response: reject the command before changing current player, allocation, or phase. Measure: all three values equal their pre-call values in the regression test. This targets a concrete ordering bug in the initial design.

#### QA-2: Maintainability — change the reinforcement formula

Source: a developer. Stimulus: change the territory divisor or minimum reinforcement. Environment: maintenance of the existing local game. Artifact: ReinforcementService and rule tests. Response: update the formula and expected allocations without editing view event handlers. Measure: no production changes in ui or controller for a formula-only change; affected expected-value tests may change. This is a change-impact target, not a completed feature experiment.

#### QA-3: Testability — reproduce a conquest

Source: a test developer. Stimulus: reproduce a battle ending in conquest and elimination. Environment: JUnit without launching JavaFX. Artifact: GameController, AttackService, and DiceRoller. Response: inject rolls [6, 5, 4] and [1], resolve the round, then complete the required movement. Measure: exact losses, pending-conquest bounds, ownership, and eliminated-player state are asserted with no reliance on random seeds. The new controller test exercises this scenario.

#### QA-4: Usability — guide the next legal action

Source: the current player. Stimulus: finish reinforcement or win a battle requiring movement. Environment: normal JavaFX play. Artifact: GameMainUI and its popup/board helpers. Response: refresh the phase label and legal territory choices, and require conquest movement before continuing. Measure: the next action is identified after each transition and End Attack is disabled while conquest is pending. Existing UI logic tests provide partial evidence; a complete interactive walkthrough remains a manual check.

## Software Design Analysis

### Design Diagram Code

The two PlantUML diagrams below show the before and after class relationships for the six use cases. Method signatures are abbreviated to keep the diagrams readable. Display helpers, resource catalogs, getters, and other unchanged methods are omitted; the diagrams describe the refactoring scope rather than every source file. Solid arrows denote stored references and dashed arrows denote use or creation. Model associations do not imply exclusive lifetime ownership.

#### Initial design — before.puml

```plantuml
@startuml
title Risk: initial design (selected responsibilities)
skinparam classAttributeIconSize 0
hide empty members
package ui {
  class Main
  class PlayerSetupUI
  class GameMainUI
}
package service {
  class GameSetupService
  class TerritoryAssignmentService
  class ReinforcementService
  class GameFlowService
  class AttackService {
    -diceService : DiceService
    +executeAttackRound(state, from, to, aDice, dDice)
    +completeConquest(state, armies)
  }
  class DiceService {
    +multiRollDice(numberOfRolls) : List<Integer>
  }
  class FortifyService
  class TerritoryAdjacencyService
  class GameLoopService
  class WinnerService
  class EliminationService
  class TerritoryService
}
package model {
  class GameState {
    -currentPlayer : Player
    -currentPhase : GamePhase
    -winner : Player
    -gameFinished : boolean
    +setCurrentPlayer(player)
    +setCurrentPhase(phase)
    +setWinner(player)
    +setGameFinished(finished)
  }
  class Player
  class Territory
  class PendingConquest
  class BattleResult
  enum GamePhase
}
Main ..> PlayerSetupUI : creates
Main ..> GameMainUI : creates
PlayerSetupUI --> GameSetupService
GameMainUI --> GameSetupService
GameMainUI --> TerritoryAssignmentService
GameMainUI --> ReinforcementService
GameMainUI --> GameFlowService
GameMainUI --> AttackService
GameMainUI --> FortifyService
GameMainUI --> TerritoryAdjacencyService
GameMainUI --> GameLoopService
GameMainUI ..> TerritoryService
GameMainUI ..> GameState : reads / coordinates updates
GameSetupService --> ReinforcementService
GameFlowService --> ReinforcementService
AttackService --> DiceService
AttackService --> TerritoryAdjacencyService
AttackService ..> TerritoryService
AttackService ..> BattleResult
AttackService ..> PendingConquest
FortifyService --> TerritoryAdjacencyService
FortifyService --> GameFlowService
GameLoopService --> WinnerService
GameLoopService --> EliminationService
WinnerService ..> GameState : separate setters
GameFlowService ..> GameState : separate setters
GameState "1" --> "2..6" Player : players / turn order
GameState "1" --> "42" Territory : board
GameState "1" --> "0..1" PendingConquest
GameState --> GamePhase
Player "0..1" -- "0..42" Territory : ownership
PendingConquest --> Territory : source / destination
note bottom of GameMainUI
  Also owns presentation, animation and popup logic.
  Gameplay service composition occurs in this view.
end note
note bottom of GameState
  Focused diagram: getters, catalogs and presentation
  helpers are omitted. Edges show the refactoring scope.
end note
@enduml
```

#### Improved design — after.puml

```plantuml
@startuml
title Risk: refactored design (selected responsibilities)
skinparam classAttributeIconSize 0
hide empty members
package ui {
  class Main {
    {static} ~createGameController() : GameController
  }
  class PlayerSetupUI
  class GameMainUI
}
package controller {
  class GameController {
    +createNewGame(names, colors) : GameState
    +claimTerritory(state, player, territory)
    +placeInitialArmies(state, player, territory, armies)
    +placeReinforcements(player, territory, armies, state)
    +executeAttackRound(state, from, to, aDice, dDice)
    +completeConquest(state, armies)
    +fortify(state, player, from, to, armies)
    +skipFortification(state)
    +endPhase(state)
  }
}
package service {
  class GameSetupService
  class TerritoryAssignmentService
  class ReinforcementService
  class GameFlowService
  class AttackService {
    -diceService : DiceRoller
    +executeAttackRound(state, from, to, aDice, dDice)
    +completeConquest(state, armies)
  }
  interface DiceRoller {
    +multiRollDice(numberOfRolls : int) : List<Integer>
  }
  class DiceService
  class FortifyService {
    +prepareBoard(state)
    +canFortify(state, player, from, to, armies) : boolean
  }
  class TerritoryAdjacencyService
  class GameLoopService
  class WinnerService
  class EliminationService
  class TerritoryService
}
package model {
  class GameState {
    -currentPlayer : Player
    -currentPhase : GamePhase
    -winner : Player
    -gameFinished : boolean
    +beginReinforcement(player : Player, armies : int)
    +finishGame(winningPlayer : Player)
    +setCurrentPlayer(player)
    +setCurrentPhase(phase)
  }
  class Player
  class Territory
  class PendingConquest
  class BattleResult
  enum GamePhase
}
class "GameControllerTest.ScriptedDice" as ScriptedDice <<test only>>
Main ..> GameController : creates service graph
Main ..> PlayerSetupUI : injects controller
Main ..> GameMainUI : injects controller
PlayerSetupUI --> GameController
GameMainUI --> GameController
GameMainUI ..> GameState : reads for rendering
GameController --> GameSetupService
GameController --> TerritoryAssignmentService
GameController --> ReinforcementService
GameController --> GameFlowService
GameController --> AttackService
GameController --> FortifyService
GameController --> GameLoopService
GameController ..> TerritoryService : lookup
GameController ..> GameState
GameSetupService --> ReinforcementService
GameFlowService --> ReinforcementService
AttackService --> DiceRoller
DiceService ..|> DiceRoller
ScriptedDice ..|> DiceRoller
AttackService --> TerritoryAdjacencyService
AttackService ..> TerritoryService
AttackService ..> BattleResult
AttackService ..> PendingConquest
FortifyService --> TerritoryAdjacencyService
FortifyService --> GameFlowService
GameLoopService --> WinnerService
GameLoopService --> EliminationService
GameLoopService ..> ReinforcementService : legacy end-turn path
WinnerService ..> GameState : finishGame
GameFlowService ..> GameState : beginReinforcement
GameSetupService ..> GameState : beginReinforcement
ReinforcementService ..> GameState : beginReinforcement
GameState "1" --> "2..6" Player : players / turn order
GameState "1" --> "42" Territory : board
GameState "1" --> "0..1" PendingConquest
GameState --> GamePhase
Player "0..1" -- "0..42" Territory : ownership
PendingConquest --> Territory : source / destination
note bottom of GameState
  finishGame commits winner, finished flag, ENDGAME
  and clears pending conquest after validation.
  beginReinforcement commits player, allocation,
  phase and setup completion after validation.
  Other mutable model APIs remain.
end note
note bottom of GameMainUI
  Localization and disabled simulation helpers remain
  outside the gameplay boundary. Views read models.
end note
@enduml
```

### Analysis of Design Principles

#### Encapsulation and object integrity

GameState now provides finishGame and beginReinforcement for related state changes. finishGame validates the winner before setting winner, finished, ENDGAME, and clearing a pending conquest. beginReinforcement validates the player, phase, allocation, and pending-conquest condition before updating the next turn. This prevents the targeted partial states. Encapsulation remains incomplete: Player and Territory are mutable, collection copies are shallow, and some setup/phase setters remain public. Restricting every model mutation would require a broader migration of the existing services and tests.

#### Information hiding

GameController hides which services must be called after a claim, final initial placement, reinforcement placement, or conquest. AttackService depends on a dice contract and does not need the random generator’s implementation. Views still receive GameState and can inspect domain objects, so representation details are not fully hidden. Read-only view models would improve that boundary at the cost of additional mapping code.

#### Delegation

GameController delegates combat to AttackService, movement to FortifyService, and turn transitions to GameFlowService. It coordinates a completed conquest with elimination/victory checking instead of reproducing those rules. The controller contains some simple forwarding methods so views can use one gameplay entry point; these methods are deliberate indirection, although the public surface could be reduced later.

#### Single Responsibility Principle

Rule services have narrower reasons to change than the original GameMainUI. The controller changes when use-case coordination changes, the view changes when interaction or display changes, and DiceService changes when random-roll generation changes. Main handles wiring. GameMainUI is still large because animations, popups, and selection handling remain together. GameLoopService also retains an older end-turn path alongside post-conquest handling, so responsibility separation is improved rather than complete.

#### Encapsulate what varies

Dice generation is an explicit variation point behind DiceRoller. Reinforcement calculations already live in ReinforcementService and victory evaluation in WinnerService. Those two rules are localized but are not yet interchangeable strategies: changing them still edits concrete service code. The refactoring adds an interface where there is an immediate second implementation, scripted dice, rather than adding unused interfaces to every class.

#### Favor composition over inheritance

GameController receives collaborating services through its constructor; AttackService receives a DiceRoller. Tests compose real rule services with scripted dice instead of subclassing the view or duplicating combat logic. DiceService implements the small interface. JavaFX’s required Main extends Application remains a framework inheritance relationship. No new gameplay inheritance hierarchy is introduced.

#### Program to an interface, not an implementation

AttackService stores DiceRoller rather than DiceService. Production uses DiceService and tests use ScriptedDice through the same contract. Most other controller dependencies remain concrete service types. This keeps the current design small but means replacing those collaborators requires a compatible concrete type or a future interface extraction.

#### Loose coupling and low coupling

The board view no longer stores the eight ordinary gameplay service references used by the baseline; it uses GameController for that work. The controller and rule services import no JavaFX classes, which allows their tests to run without a window. Coupling still exists through shared mutable domain objects and the controller’s seven service dependencies. The goal is to move necessary coordination to an explicit boundary, not to claim all dependencies have disappeared.

#### High cohesion

Combat validation, dice comparison, and pending conquest remain in AttackService. Turn ordering and phase transitions remain in GameFlowService. Grouped state operations keep tightly related fields together in GameState. A remaining weak point is duplicated end-turn logic in GameLoopService.resolveEndOfTurn; it is retained for compatibility and guarded, while the normal UI path uses GameFlowService.

#### Open–Closed Principle

A new dice implementation can be supplied without editing AttackService, so dice behavior is open to extension behind a stable interface. The whole application is not closed to all rule changes: a new phase would affect GamePhase, GameFlowService, controller dispatch, and presentation. A rule strategy or state-object design would be justified if those changes became common; introducing them now would enlarge this focused refactoring.

#### Hollywood Principle / inversion of control

JavaFX owns the event loop and calls registered handlers. Main supplies the service graph, and AttackService calls the injected DiceRoller when rolls are needed. Low-level dice generation does not call into the UI or decide when a battle starts. Convenience constructors still create default dependencies, so the injected path is the primary application path rather than the only possible construction path.

#### Principle of Least Knowledge / Law of Demeter

Views submit gameplay operations to one controller instead of coordinating several service objects. Services still navigate GameState to Player or PendingConquest and then Territory. This is a remaining form of knowledge about model structure. The grouped GameState methods reduce knowledge needed to commit a turn or a win, but they do not eliminate all navigation chains. Replacing every read with a wrapper method would add substantial boilerplate to the board renderer.

#### Liskov Substitution Principle

DiceRoller implementations must accept a positive requested count and return that many values in the range 1–6. Results need not be sorted; AttackService sorts them. Both production random dice and the scripted test implementation honor that behavior for supplied test sequences. ScriptedDice is a finite fixture and is only substitutable within its configured sequence, not an unlimited production generator. AttackService validates legal battle counts before calling the abstraction.

#### Interface Segregation Principle

DiceRoller exposes only multiRollDice, the operation AttackService needs. Consumers do not depend on generator seeding, animation, or display APIs. GameController has a broader concrete interface because it serves the complete local game; a second client using only setup or read-only queries might justify smaller interfaces. The current project does not add those speculative interfaces.

#### Dependency Inversion Principle

Combat policy depends on the DiceRoller abstraction, and DiceService implements it. Main chooses the concrete implementation, while the test chooses scripted dice. This is a specific application of DIP. Constructor injection alone does not make the rest of the design fully compliant: GameController still names concrete services, and the legacy GameLoopService end-turn path constructs services directly.

#### DRY, simplicity, and separation of concerns

The shared controller reduces repeated completion checks in view handlers, and the Main factory centralizes the normal service graph. Gameplay rules stay separate from drawing and animation. Remaining duplication in phase checks is partly defensive validation at public entry points, while the two end-turn paths are genuine maintenance debt. Keeping the local layered structure avoids adding distributed infrastructure or a large pattern hierarchy without a current requirement.

### Anticipated requirement changes

#### Change A: Adjust the reinforcement formula

A different minimum, territory divisor, or continent bonus changes ReinforcementService and its expected-value tests. The controller still asks the service to allocate reinforcements, and views display the returned state. If the new rule needs additional inputs such as cards, the affected scope grows to the model and user input; the existing boundary does not make new information unnecessary.

#### Change B: Add an alternate victory condition

A rule based only on existing ownership data can be implemented in WinnerService while keeping finishGame as the outcome operation. Tests must cover the new condition and any changed game expectations. A turn-limit victory rule would additionally need a turn counter and checks at turn completion, because the normal application currently checks victory after conquest. A selectable family of rules would justify a VictoryRule interface; that interface is not part of this submission.

#### Change C: Add a console or second desktop interface

A new local interface can call GameController, read GameState, and supply a service graph without JavaFX. It must implement its own input parsing, error display, and rendering; it cannot reuse the JavaFX selection and animation code. Because the model is mutable and no transport protocol exists, an online client would require more than replacing the view, including command serialization and authoritative state handling.

## Analysis of the Changes

#### 1. Introduced the gameplay controller and centralized normal wiring

Before: GameMainUI stored gameplay services, created several of them, and coordinated the completion of setup, reinforcement, and conquest. After: PlayerSetupUI and GameMainUI receive GameController; Main builds the shared service graph. The controller performs use-case completion steps while services retain rule checks. This gives the six use cases a testable boundary and keeps a new view from reproducing service-call sequences. Localization, disabled simulations, and presentation state remain in the UI.

#### 2. Grouped turn-start and endgame mutations

Before: callers independently set winner, finished, phase, and current player. In GameFlowService.endTurn, the player changed before beginTurn rejected an invalid phase. After: endTurn checks FORTIFY first, finds the next active player, calculates allocation, and calls beginReinforcement. WinnerService calls finishGame. If phase validation or allocation calculation fails, the tested turn fields remain unchanged. These operations provide validation-before-mutation in the single-threaded game; they are not database transactions or a thread-safety mechanism.

#### 3. Separated dice generation from combat policy

Before: AttackService depended directly on DiceService. After: it accepts DiceRoller, while production still uses DiceService. Scripted dice drive exact conquest and elimination tests through the controller. Positive dice counts are validated in AttackService, so that validation no longer depends on a particular dice implementation. The refactoring preserves the existing comparison rules and production randomness.

#### 4. Moved fortification preparation into the service boundary

Before: the UI initialized the adjacency lookup required for connected-territory movement. After: FortifyService prepares the lookup for the supplied GameState during a valid movement query. A caller can use the controller without remembering a hidden UI setup step, and switching game states refreshes the lookup. Rebuilding a 42-territory lookup has a small bounded cost; no performance improvement is claimed.

#### 5. Added regression coverage and aligned supporting configuration

Fourteen new controller tests exercise UC-01 through UC-06 and invalid-state cases. Existing test fixtures were updated to use valid grouped state transitions and real board membership. The PIT target configuration now includes controller.* so a future mutation run includes the new code; no mutation score is claimed. The README now correctly states that all simulation switches are disabled by default, matching Main.

### Validation and evidence

The baseline passed 424 of 424 JUnit tests. The refactored source passed 438 of 438, with zero skipped or failed tests. Checkstyle 10.23.0 passed for main, UI, and test sources using the repository’s respective configurations. A separate javac compilation including module-info.java also succeeded. Evidence logs are included under docs/final-submission/evidence.

The tests ran through the JUnit Platform launcher with JDK 11.0.29 and the cached declared dependencies, including JavaFX 17.0.2 and JUnit Jupiter 5.10.0. Gradle could not connect to its daemon in the execution environment, so these results are direct compilation/test results rather than a successful Gradle build. SpotBugs, JaCoCo coverage, and PIT mutation testing were not completed. An interactive end-to-end JavaFX walkthrough was not completed; the manual checklist is supplied separately.

The new tests cover player validation, the complete claim/initial-placement/reinforcement sequence, repeated-claim rejection, scripted conquest and elimination, legal and illegal fortification, early phase-end rejection, invalid dice, final conquest, invalid winners, reopening a finished game, failed reinforcement calculation, and invalid allocation without partial turn updates. Passing tests support these behaviors; they do not prove every possible sequence of mutations through the remaining public model APIs is valid.

### Implementation and provenance

The repository contains the runnable JavaFX source, resources, Gradle wrapper, regression tests, report, and before/after PlantUML files. README instructions distinguish launching the game from running the slower analysis tasks. The original team project and baseline revision are credited above. Commit timestamps should be read as the actual implementation record; this report does not assert unrecorded weekly progress or prior milestone submission.

## (Optional) Confidential Team Member Contribution Evaluation

Not applicable. This CS381 refactoring submission is individual; the original application was a team project.
