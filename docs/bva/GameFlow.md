# GameFlowService BVA

### Method under test: `requireActiveGame(GameState gameState)`
|                                      | State of the System                      | Expected output                     | Implemented?       |
|--------------------------------------|------------------------------------------|-------------------------------------|--------------------|
| TC1: Finished game is rejected      | `gameFinished` is true                   | IllegalStateException               | :white_check_mark: |
| TC2: Endgame phase is rejected      | Current phase is `ENDGAME`               | IllegalStateException               | :white_check_mark: |

### Method under test: `requirePhase(GameState gameState, GamePhase requiredPhase)`
|                                      | State of the System                      | Expected output                     | Implemented?       |
|--------------------------------------|------------------------------------------|-------------------------------------|--------------------|
| TC1: Wrong phase is rejected        | Game is in `ATTACK`, required is `REINFORCEMENT` | IllegalStateException      | :white_check_mark: |
| TC2: Finished game is rejected      | `gameFinished` is true and required phase matches | IllegalStateException      | :white_check_mark: |

### Method under test: `beginTurn(GameState gameState)`
|                                      | State of the System                      | Expected output                     | Implemented?       |
|--------------------------------------|------------------------------------------|-------------------------------------|--------------------|
| TC1: Begins reinforcement turn      | Game is in `FORTIFY`, current player active | Phase becomes `REINFORCEMENT`; remaining armies initialized | :white_check_mark: |
| TC1b: Begins reinforcement turn from setup | Game is in `SETUP`, current player active | Phase becomes `REINFORCEMENT`; remaining armies initialized | :white_check_mark: |
| TC2: Rejects attack phase           | Game is in `ATTACK`                      | IllegalStateException               | :white_check_mark: |
| TC3: Rejects finished game          | Game is in `FORTIFY` and game is finished | IllegalStateException               | :white_check_mark: |
| TC4: Rejects disallowed active phase | Game is active but phase is `ATTACK`     | IllegalStateException               | :white_check_mark: |
| TC5b: Rejects null current player    | Current player is null                   | IllegalStateException               | :white_check_mark: |
| TC5: Rejects current player missing from turn order | Current player is not in turn order | IllegalStateException | :white_check_mark: |
| TC5c: Rejects current player not in active players | Current player is not active but is in turn order | IllegalStateException | :white_check_mark: |
| TC6: Rejects attack phase before reinforcement service runs | Attack phase with no-op reinforcement service | IllegalStateException | :white_check_mark: |

### Method under test: `completeAttackPhase(GameState gameState)`
|                                      | State of the System                      | Expected output                     | Implemented?       |
|--------------------------------------|------------------------------------------|-------------------------------------|--------------------|
| TC1: Moves to fortify               | Game is in `ATTACK`                      | Phase becomes `FORTIFY`             | :white_check_mark: |
| TC2: Rejects invalid transition     | Game is in `REINFORCEMENT`              | IllegalStateException               | :white_check_mark: |

### Method under test: `completeReinforcementPhase(GameState gameState)`
|                                      | State of the System                      | Expected output                     | Implemented?       |
|--------------------------------------|------------------------------------------|-------------------------------------|--------------------|
| TC1: Moves to attack when complete  | Game is in `REINFORCEMENT` and no armies remain | Phase becomes `ATTACK`     | :white_check_mark: |
| TC1b: Stays in reinforcement when armies remain | Game is in `REINFORCEMENT` and armies remain | Phase stays `REINFORCEMENT` | :white_check_mark: |
| TC2: Rejects wrong phase            | Game is in `ATTACK`                      | IllegalStateException               | :white_check_mark: |

### Method under test: `completeFortifyPhase(GameState gameState)`
|                                      | State of the System                      | Expected output                     | Implemented?       |
|--------------------------------------|------------------------------------------|-------------------------------------|--------------------|
| TC1: Ends turn and starts next reinforcements | Game is in `FORTIFY` and next player is active | Current player advances; phase becomes `REINFORCEMENT` | :white_check_mark: |
| TC2: Rejects wrong phase            | Game is in `ATTACK`                      | IllegalStateException               | :white_check_mark: |

### Method under test: `endTurn(GameState gameState)`
|                                      | State of the System                      | Expected output                     | Implemented?       |
|--------------------------------------|------------------------------------------|-------------------------------------|--------------------|
| TC1: Advances to next active player | Game is in `FORTIFY`                    | Current player becomes next active player | :white_check_mark: |
| TC2: Wraps to first active player    | Current player is last in turn order     | Current player wraps to first active player | :white_check_mark: |
| TC3: Skips eliminated player        | Middle player is inactive                | Current player skips inactive player | :white_check_mark: |

### Method under test: `findNextActivePlayer(GameState gameState)`
|                                      | State of the System                      | Expected output                     | Implemented?       |
|--------------------------------------|------------------------------------------|-------------------------------------|--------------------|
| TC1: Finished game is rejected      | `gameFinished` is true                   | IllegalStateException               | :white_check_mark: |
| TC2: Empty turn order is rejected    | Turn order is empty                      | IllegalStateException               | :white_check_mark: |
| TC2b: Empty active players is rejected | Active players are empty                | IllegalStateException               | :white_check_mark: |
| TC2c: Empty turn order and active players are rejected | Turn order and active players are empty | IllegalStateException | :white_check_mark: |
| TC3: Current player missing          | Current player is not in the turn order  | IllegalStateException               | :white_check_mark: |
| TC4: No active player in turn order   | Active players contain no turn-order player | IllegalStateException            | :white_check_mark: |
| TC5: Wraps to current player         | Only current player is active            | Current player is returned          | :white_check_mark: |

