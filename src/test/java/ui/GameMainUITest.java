package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import domain.TerritoryCatalog;
import model.BattleResult;
import model.Continent;
import model.GamePhase;
import model.GameState;
import model.PendingConquest;
import model.Player;
import model.Territory;
import service.PlayerColor;
import service.TerritoryAdjacencyService;

class GameMainUITest {

    private final GameMainUI gameMainUI = new GameMainUI();

    @Test
    void reinforcementStatusReportsGrantedAndRemainingArmies() {
        GameState gameState = createReinforcementGame(5);

        String status = gameMainUI.gameStatusText(gameState, 5);

        assertTrue(status.contains("Place all 5 reinforcement armies"));
        assertTrue(status.contains("Armies remaining: 5"));
        assertFalse(status.contains("Reinforcement phase"));
        assertFalse(status.contains("Current"));
    }

    @Test
    void continentBonusContributorsAppearOnlyDuringReinforcement() {
        GameState gameState = createControlledContinentGame(
                Continent.AUSTRALIA
        );

        assertEquals(
                List.of(Continent.AUSTRALIA),
                gameMainUI.continentBonusContributors(gameState)
        );

        gameState.setCurrentPhase(GamePhase.ATTACK);

        assertTrue(
                gameMainUI.continentBonusContributors(gameState).isEmpty()
        );
    }

    @Test
    void reinforcementEnablesOnlyCurrentPlayersTerritoryButtons() {
        GameState gameState = createReinforcementGame(3);
        Player currentPlayer = gameState.getCurrentPlayer();
        Territory owned = currentPlayer.getControlledTerritories().get(0);
        Player enemy = new Player(
                2,
                "Enemy",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );
        Territory enemyTerritory = new Territory(
                "Greenland",
                enemy,
                1,
                Continent.NORTH_AMERICA
        );

        assertTrue(gameMainUI.shouldEnableTerritoryButton(gameState, owned));
        assertFalse(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                enemyTerritory
        ));
    }

    @Test
    void reinforcementClickUpdatesRemainingArmiesWithoutEndingEarly() {
        GameState gameState = createReinforcementGame(2);
        Territory territory = gameState.getCurrentPlayer()
                .getControlledTerritories().get(0);

        gameMainUI.placeReinforcementFromMap(gameState, territory);

        assertEquals(2, territory.getArmyCount());
        assertEquals(
                1,
                gameState.getCurrentPlayer().getRemainingArmiesToPlace()
        );
        assertEquals(GamePhase.REINFORCEMENT, gameState.getCurrentPhase());
        assertTrue(gameMainUI.gameStatusText(gameState, 2)
                .contains("Armies remaining: 1"));
    }

    @Test
    void finalReinforcementClickAppliesConfiguredPhaseSkips() {
        GameState gameState = createReinforcementGame(1);
        Territory territory = gameState.getCurrentPlayer()
                .getControlledTerritories().get(0);

        gameMainUI.placeReinforcementFromMap(gameState, territory);

        assertEquals(2, territory.getArmyCount());
        GamePhase expectedPhase = GamePhase.ATTACK;
        if (Main.PLAYER_AUTO_SKIPPED_ATTACK_PHASE_FOR_TEST) {
            expectedPhase = GamePhase.FORTIFY;
        }
        if (Main.PLAYER_AUTO_SKIPPED_ATTACK_PHASE_FOR_TEST
                && Main.PLAYER_AUTO_SKIPPED_FORTIFY_PHASE_FOR_TEST) {
            expectedPhase = GamePhase.REINFORCEMENT;
        }
        assertEquals(expectedPhase, gameState.getCurrentPhase());
    }

    @Test
    void attackPhaseEnablesOnlyAttackableEnemyTerritories() {
        GameState gameState = createAttackGame();
        Player enemy = new Player(
                2,
                "Enemy",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );
        Territory enemyTerritory = new Territory(
                "Eastern United States",
                enemy,
                1,
                Continent.NORTH_AMERICA
        );
        Territory unreachableEnemyTerritory = new Territory(
                "Iceland",
                enemy,
                1,
                Continent.EUROPE
        );
        enemy.addControlledTerritory(enemyTerritory);
        enemy.addControlledTerritory(unreachableEnemyTerritory);
        gameState.setPlayers(List.of(gameState.getCurrentPlayer(), enemy));
        gameState.setActivePlayers(List.of(
                gameState.getCurrentPlayer(),
                enemy
        ));
        gameState.setTurnOrder(List.of(
                gameState.getCurrentPlayer(),
                enemy
        ));
        gameState.setTerritories(List.of(
                gameState.getTerritories().get(0),
                enemyTerritory,
                unreachableEnemyTerritory
        ));
        gameState.setCurrentPhase(GamePhase.ATTACK);

        assertTrue(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                enemyTerritory
        ));
        assertFalse(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                unreachableEnemyTerritory
        ));
        assertFalse(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                gameState.getCurrentPlayer()
                        .getControlledTerritories().get(0)
        ));
    }

    @Test
    void selectedAttackTargetEnablesOnlyValidOwnedSources() {
        GameState gameState = createAttackGame();
        Player enemy = new Player(
                2,
                "Enemy",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );
        Territory target = new Territory(
                "Eastern United States",
                enemy,
                2,
                Continent.NORTH_AMERICA
        );
        Territory validSource = gameState.getTerritories().get(0);
        Territory invalidSource = new Territory(
                "Brazil",
                gameState.getCurrentPlayer(),
                4,
                Continent.SOUTH_AMERICA
        );
        gameState.getCurrentPlayer().addControlledTerritory(invalidSource);
        enemy.addControlledTerritory(target);
        gameState.setTerritories(List.of(
                validSource,
                invalidSource,
                target
        ));

        assertTrue(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                validSource,
                target
        ));
        assertFalse(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                invalidSource,
                target
        ));
        assertFalse(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                target,
                target
        ));
        assertTrue(gameMainUI.gameStatusText(gameState, 0, target)
                .contains("Select one of your adjacent territories"));
    }

    @Test
    void pendingConquestDisablesTerritoriesAndReportsMovementBounds() {
        GameState gameState = createAttackGame();
        Territory source = gameState.getTerritories().get(0);
        Territory destination = new Territory(
                "Eastern United States",
                new Player(
                        2,
                        "Enemy",
                        PlayerColor.BLUE,
                        0,
                        new ArrayList<>()
                ),
                0,
                Continent.NORTH_AMERICA
        );
        gameState.setPendingConquest(new PendingConquest(
                source,
                destination,
                2,
                3
        ));

        assertFalse(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                source
        ));
        assertTrue(gameMainUI.gameStatusText(gameState, 0)
                .contains("move 2 to 3 armies"));
    }

    @Test
    void conquestArmySelectorAdjustsWithinMovementBounds() {
        assertEquals(
                3,
                gameMainUI.adjustConquestArmyCount(2, 1, 2, 4)
        );
        assertEquals(
                2,
                gameMainUI.adjustConquestArmyCount(2, -1, 2, 4)
        );
        assertEquals(
                4,
                gameMainUI.adjustConquestArmyCount(4, 1, 2, 4)
        );
    }

    @Test
    void conquestMovementSelectorIsSkippedForSingleLegalOption() {
        Territory source = createAttackGame().getTerritories().get(0);
        Territory destination = new Territory(
                "Eastern United States",
                null,
                0,
                Continent.NORTH_AMERICA
        );

        assertTrue(gameMainUI.hasSingleConquestMovementOption(
                new PendingConquest(source, destination, 2, 2)
        ));
        assertFalse(gameMainUI.hasSingleConquestMovementOption(
                new PendingConquest(source, destination, 2, 3)
        ));
    }

    @Test
    void conquestMovementInstructionOmitsRangeForSingleOption() {
        Territory source = createAttackGame().getTerritories().get(0);
        Territory destination = new Territory(
                "Eastern United States",
                null,
                0,
                Continent.NORTH_AMERICA
        );

        assertEquals(
                "Move 2 armies to complete the conquest.",
                gameMainUI.conquestMovementInstruction(
                        new PendingConquest(source, destination, 2, 2)
                )
        );
        assertEquals(
                "Move 2 to 4 armies to complete the conquest.",
                gameMainUI.conquestMovementInstruction(
                        new PendingConquest(source, destination, 2, 4)
                )
        );
    }

    @Test
    void battleComparisonDisplaysAttackerWinOnlyForHigherRoll() {
        BattleResult result = new BattleResult(
                1,
                1,
                List.of(6, 4),
                List.of(5, 4)
        );

        assertEquals("Win", gameMainUI.comparisonOutcome(result, 0));
        assertEquals("Lose", gameMainUI.comparisonOutcome(result, 1));
    }

    @Test
    void battleResultAccumulatesLossesAcrossRounds() {
        BattleResult firstRound = new BattleResult(
                1,
                1,
                List.of(6, 3),
                List.of(5, 4)
        );
        BattleResult secondRound = new BattleResult(
                0,
                2,
                List.of(6, 5),
                List.of(2, 1)
        );

        BattleResult total = gameMainUI.accumulateBattleResults(
                firstRound,
                secondRound
        );

        assertEquals(1, total.getAttackerLosses());
        assertEquals(3, total.getDefenderLosses());
        assertEquals(secondRound.getAttackerRolls(),
                total.getAttackerRolls());
        assertEquals(secondRound.getDefenderRolls(),
                total.getDefenderRolls());
    }

    @Test
    void battleCanContinueWhileSourceAndTargetRemainAttackable() {
        GameState gameState = createAttackGame();
        Territory source = gameState.getTerritories().get(0);
        Player defender = new Player(
                2,
                "Enemy",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );
        Territory target = new Territory(
                "Eastern United States",
                defender,
                2,
                Continent.NORTH_AMERICA
        );
        defender.addControlledTerritory(target);

        assertTrue(gameMainUI.canContinueBattle(
                gameState,
                source,
                target
        ));

        source.setArmyCount(1);

        assertFalse(gameMainUI.canContinueBattle(
                gameState,
                source,
                target
        ));
    }

    @Test
    void continueBattleButtonReportsArmiesAvailableToAttack() {
        Territory source = createAttackGame().getTerritories().get(0);

        assertEquals(
                "Continue Battle with 3 Army",
                gameMainUI.continueBattleButtonText(source));
    }

    void fortifyStatusIdentifiesTransferFromAndTransferTo() {
        GameState gameState = createFortifyGame();
        Territory source = findTerritory(
                gameState,
                "Western United States"
        );

        assertTrue(gameMainUI.gameStatusText(gameState, 0)
                .contains("Transfer from"));
        assertTrue(gameMainUI.gameStatusText(
                gameState,
                0,
                null,
                source
        ).contains("Transfer from: Western United States"));
        assertTrue(gameMainUI.gameStatusText(
                gameState,
                0,
                null,
                source
        ).contains("Transfer to"));
    }

    @Test
    void fortifyEnablesOwnedSourceWithMoreThanOneArmy() {
        GameState gameState = createFortifyGame();
        Territory source = findTerritory(
                gameState,
                "Western United States"
        );
        Territory oneArmyTerritory = findTerritory(gameState, "Ontario");
        Territory enemyTerritory = findTerritory(
                gameState,
                "Eastern United States"
        );

        assertTrue(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                source
        ));
        assertFalse(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                oneArmyTerritory
        ));
        assertFalse(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                enemyTerritory
        ));
    }

    @Test
    void fortifyDisablesSourceWithoutConnectedOwnedDestination() {
        GameState gameState = createFortifyGame();
        Territory isolatedSource = findTerritory(gameState, "Brazil");
        isolatedSource.setArmyCount(4);

        assertFalse(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                isolatedSource
        ));
        assertFalse(gameMainUI.hasFortifyDestination(
                gameState,
                isolatedSource
        ));
    }

    @Test
    void selectedFortifySourceEnablesOnlyConnectedOwnedDestinations() {
        GameState gameState = createFortifyGame();
        Territory source = findTerritory(
                gameState,
                "Western United States"
        );
        Territory connected = findTerritory(gameState, "Quebec");
        Territory disconnected = findTerritory(gameState, "Brazil");
        Territory enemy = findTerritory(
                gameState,
                "Eastern United States"
        );

        assertTrue(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                connected,
                null,
                source
        ));
        assertFalse(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                disconnected,
                null,
                source
        ));
        assertFalse(gameMainUI.shouldEnableTerritoryButton(
                gameState,
                enemy,
                null,
                source
        ));
    }

    @Test
    void fortifyMapSelectionAllowsMultipleMovesBeforeEnd() {
        GameState gameState = createFortifyGame();
        Territory source = findTerritory(
                gameState,
                "Western United States"
        );
        Territory destination = findTerritory(gameState, "Ontario");
        Territory secondDestination = findTerritory(gameState, "Quebec");
        Player currentPlayer = gameState.getCurrentPlayer();

        gameMainUI.fortifyFromMap(gameState, source, destination);
        gameMainUI.fortifyFromMap(
                gameState,
                destination,
                secondDestination
        );

        assertEquals(4, source.getArmyCount());
        assertEquals(1, destination.getArmyCount());
        assertEquals(2, secondDestination.getArmyCount());
        assertEquals(currentPlayer, gameState.getCurrentPlayer());
        assertEquals(GamePhase.FORTIFY, gameState.getCurrentPhase());
    }

    @Test
    void endFortifyPhaseAppliesNextPlayersPhaseAutomation() {
        GameState gameState = createFortifyGame();
        Territory source = findTerritory(
                gameState,
                "Western United States"
        );
        Territory destination = findTerritory(gameState, "Ontario");
        Player nextPlayer = gameState.getTurnOrder().get(1);

        gameMainUI.skipFortificationFromMap(gameState);

        assertEquals(5, source.getArmyCount());
        assertEquals(1, destination.getArmyCount());
        assertEquals(nextPlayer, gameState.getCurrentPlayer());
        if (Main.PLAYER_REINFORCE_ARMY_PLACEMENT_SIMULATION_FOR_TEST) {
            assertEquals(0, nextPlayer.getRemainingArmiesToPlace());
            assertEquals(
                    expectedPhaseAfterConfiguredAutomation(),
                    gameState.getCurrentPhase()
            );
        } else {
            assertEquals(
                    GamePhase.REINFORCEMENT,
                    gameState.getCurrentPhase()
            );
        }
    }

    @Test
    void fortifyPhaseUsesEndFortifyPhaseButtonText() {
        GameState gameState = createFortifyGame();

        assertEquals(
                "End Fortify Phase",
                gameMainUI.phaseCompletionButtonText(gameState)
        );
    }

    @Test
    void completedGameRequestsWinnerScreen() {
        GameState gameState = createAttackGame();
        gameState.finishGame(gameState.getCurrentPlayer());

        assertTrue(gameMainUI.shouldShowWinnerScreen(gameState));


        assertFalse(gameMainUI.shouldShowWinnerScreen(createAttackGame()));
    }

    @Test
    void winnerViewUsesWinPhaseBackgroundAndWinnerName() {
        Player winner = createAttackGame().getCurrentPlayer();

        assertNotNull(WinnerView.class.getResource(
                WinnerView.BACKGROUND_RESOURCE
        ));
        assertEquals("Current Wins!", WinnerView.winnerHeadline(winner));
    }

    private GameState createReinforcementGame(final int remainingArmies) {
        List<Territory> territories = new ArrayList<>();
        Player player = new Player(
                1,
                "Current",
                PlayerColor.RED,
                remainingArmies,
                territories
        );
        Territory territory = new Territory(
                "Indonesia",
                player,
                1,
                Continent.AUSTRALIA
        );
        territories.add(territory);
        player.setControlledTerritories(territories);

        GameState gameState = new GameState();
        gameState.setPlayers(List.of(player));
        gameState.setTurnOrder(List.of(player));
        gameState.setActivePlayers(List.of(player));
        gameState.setTerritories(territories);
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.REINFORCEMENT);
        return gameState;
    }

    private GameState createControlledContinentGame(
            final Continent continent
    ) {
        List<Territory> territories = new ArrayList<>();
        Player player = new Player(
                1,
                "Current",
                PlayerColor.RED,
                3,
                territories
        );
        for (String territoryName
                : TerritoryCatalog.TERRITORIES_BY_CONTINENT.get(continent)) {
            territories.add(new Territory(
                    territoryName,
                    player,
                    1,
                    continent
            ));
        }
        player.setControlledTerritories(territories);

        GameState gameState = new GameState();
        gameState.setPlayers(List.of(player));
        gameState.setTurnOrder(List.of(player));
        gameState.setActivePlayers(List.of(player));
        gameState.setTerritories(territories);
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.REINFORCEMENT);
        return gameState;
    }

    private GameState createAttackGame() {
        List<Territory> territories = new ArrayList<>();
        Player player = new Player(
                1,
                "Current",
                PlayerColor.RED,
                0,
                territories
        );
        Territory territory = new Territory(
                "Western United States",
                player,
                4,
                Continent.NORTH_AMERICA
        );
        territories.add(territory);
        player.setControlledTerritories(territories);

        GameState gameState = new GameState();
        gameState.setPlayers(List.of(player));
        gameState.setTurnOrder(List.of(player));
        gameState.setActivePlayers(List.of(player));
        gameState.setTerritories(territories);
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.ATTACK);
        return gameState;
    }

    private GameState createFortifyGame() {
        TerritoryAdjacencyService adjacencyService =
                new TerritoryAdjacencyService();
        List<Territory> territories = adjacencyService.createAllTerritories();
        Player currentPlayer = new Player(
                1,
                "Current",
                PlayerColor.RED,
                0,
                new ArrayList<>()
        );
        Player nextPlayer = new Player(
                2,
                "Next",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );

        for (Territory territory : territories) {
            territory.setOwner(nextPlayer);
            territory.setArmyCount(1);
            nextPlayer.addControlledTerritory(territory);
        }
        assignTerritory(
                adjacencyService,
                territories,
                currentPlayer,
                nextPlayer,
                "Western United States",
                5
        );
        assignTerritory(
                adjacencyService,
                territories,
                currentPlayer,
                nextPlayer,
                "Ontario",
                1
        );
        assignTerritory(
                adjacencyService,
                territories,
                currentPlayer,
                nextPlayer,
                "Quebec",
                1
        );
        assignTerritory(
                adjacencyService,
                territories,
                currentPlayer,
                nextPlayer,
                "Brazil",
                1
        );

        GameState gameState = new GameState();
        gameState.setPlayers(List.of(currentPlayer, nextPlayer));
        gameState.setTurnOrder(List.of(currentPlayer, nextPlayer));
        gameState.setActivePlayers(List.of(currentPlayer, nextPlayer));
        gameState.setTerritories(territories);
        gameState.setCurrentPlayer(currentPlayer);
        gameState.setCurrentPhase(GamePhase.FORTIFY);
        gameMainUI.prepareFortification(gameState);
        return gameState;
    }

    private void assignTerritory(
            final TerritoryAdjacencyService adjacencyService,
            final List<Territory> territories,
            final Player currentPlayer,
            final Player nextPlayer,
            final String territoryName,
            final int armyCount
    ) {
        Territory territory = adjacencyService.findByName(
                territories,
                territoryName
        );
        nextPlayer.removeControlledTerritory(territory);
        territory.setOwner(currentPlayer);
        territory.setArmyCount(armyCount);
        currentPlayer.addControlledTerritory(territory);
    }

    private Territory findTerritory(
            final GameState gameState,
            final String territoryName
    ) {
        for (Territory territory : gameState.getTerritories()) {
            if (territory.getName().equals(territoryName)) {
                return territory;
            }
        }
        throw new IllegalArgumentException(
                "Territory not found: " + territoryName
        );
    }

    private GamePhase expectedPhaseAfterConfiguredAutomation() {
        if (!Main.PLAYER_AUTO_SKIPPED_ATTACK_PHASE_FOR_TEST) {
            return GamePhase.ATTACK;
        }
        if (!Main.PLAYER_AUTO_SKIPPED_FORTIFY_PHASE_FOR_TEST) {
            return GamePhase.FORTIFY;
        }
        return GamePhase.REINFORCEMENT;
    }
}

