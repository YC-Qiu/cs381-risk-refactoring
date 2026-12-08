package service;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import model.GamePhase;
import model.GameState;
import model.Player;
import model.SetupStage;
import model.Territory;

public final class SetupSimulationServiceTest {

    @Test
    void createDefaultTwoPlayerGame_createsAdaAndBobWithBlackAndWhite() {
        GameState gameState =
                new SetupSimulationService(new Random(1))
                        .createDefaultTwoPlayerGame();

        assertEquals(List.of("Ada", "Bob"),
                gameState.getPlayers().stream()
                        .map(Player::getName)
                        .collect(Collectors.toList()));
        assertEquals(List.of(PlayerColor.BLACK, PlayerColor.WHITE),
                gameState.getPlayers().stream()
                        .map(Player::getColor)
                        .collect(Collectors.toList()));
    }

    @Test
    void setupSimulationService_defaultConstructorCreatesDefaultGame() {
        GameState gameState = new SetupSimulationService()
                .createDefaultTwoPlayerGame();

        assertEquals(List.of("Ada", "Bob"),
                gameState.getPlayers().stream()
                        .map(Player::getName)
                        .collect(Collectors.toList()));
        assertEquals(List.of(PlayerColor.BLACK, PlayerColor.WHITE),
                gameState.getPlayers().stream()
                        .map(Player::getColor)
                        .collect(Collectors.toList()));
    }

    @Test
    void simulateTerritorySelection_assignsEveryTerritory() {
        GameState gameState = createSimulatedTerritoryDraft(2);

        assertTrue(gameState.getTerritories().stream()
                .allMatch(territory -> territory.getOwner() != null));
    }

    @Test
    void simulateTerritorySelection_rejectsInvalidSetupStage() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(2));
        GameState gameState = new GameState();
        gameState.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);

        assertEquals(
                SetupStage.INITIAL_ARMY_PLACEMENT,
                gameState.getSetupStage()
        );
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalStateException.class,
                () -> service.simulateTerritorySelection(gameState),
                "Territory simulation requires territory selection"
        );
    }

    @Test
    void simulateTerritorySelection_placesOneArmyOnEveryTerritory() {
        GameState gameState = createSimulatedTerritoryDraft(3);

        assertTrue(gameState.getTerritories().stream()
                .allMatch(territory -> territory.getArmyCount() == 1));
    }

    @Test
    void simulateTerritorySelection_balancesTerritoryCounts() {
        GameState gameState = createSimulatedTerritoryDraft(4);
        int firstCount =
                gameState.getPlayers().get(0).getControlledTerritoryCount();
        int secondCount =
                gameState.getPlayers().get(1).getControlledTerritoryCount();

        assertTrue(Math.abs(firstCount - secondCount) <= 1);
    }

    @Test
    void simulateTerritorySelection_entersInitialArmyPlacement() {
        GameState gameState = createSimulatedTerritoryDraft(5);

        assertEquals(
                SetupStage.INITIAL_ARMY_PLACEMENT,
                gameState.getSetupStage()
        );
        assertEquals(GamePhase.SETUP, gameState.getCurrentPhase());
    }

    @Test
    void simulateTerritorySelection_usesShuffledDraftOrder() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(1));
        GameState gameState = new GameState();
        Player player1 = new Player(
                1,
                "Ada",
                PlayerColor.BLACK,
                0,
                new java.util.ArrayList<>()
        );
        Player player2 = new Player(
                2,
                "Bob",
                PlayerColor.WHITE,
                0,
                new java.util.ArrayList<>()
        );
        List<Territory> territories = new java.util.ArrayList<>();
        for (int i = 1; i <= 42; i++) {
            territories.add(new Territory(
                    "T" + i,
                    null,
                    0,
                    model.Continent.AFRICA
            ));
        }
        gameState.setPlayers(List.of(player1, player2));
        gameState.setActivePlayers(List.of(player1, player2));
        gameState.setTurnOrder(List.of(player1, player2));
        gameState.setCurrentPlayer(player1);
        gameState.setCurrentPhase(GamePhase.SETUP);
        gameState.setSetupStage(SetupStage.TERRITORY_SELECTION);
        gameState.setTerritories(territories);

        service.simulateTerritorySelection(gameState);

        Territory t24 = gameState.getTerritories().get(23);
        Territory t28 = gameState.getTerritories().get(27);
        assertTrue(t24.getOwner() == player1);
        assertTrue(t28.getOwner() == player1);
        assertEquals(SetupStage.INITIAL_ARMY_PLACEMENT,
                gameState.getSetupStage());
    }

    @Test
    void simulateInitialArmyPlacement_startsFirstReinforcementTurn() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(6));
        GameState gameState = service.createDefaultTwoPlayerGame();
        service.simulateTerritorySelection(gameState);

        service.simulateInitialArmyPlacement(gameState);

        Player currentPlayer = gameState.getCurrentPlayer();
        int expectedReinforcements =
                new ReinforcementService().calculateTotalReinforcements(
                        currentPlayer,
                        gameState
                );
        assertEquals(
                expectedReinforcements,
                currentPlayer.getRemainingArmiesToPlace()
        );
        assertTrue(gameState.getPlayers().stream().allMatch(
                player -> player == currentPlayer
                        || player.getRemainingArmiesToPlace() == 0
        ));
        assertEquals(80, gameState.getTerritories().stream()
                .mapToInt(Territory::getArmyCount)
                .sum());
    }

    @Test
    void simulateInitialArmyPlacement_usesOnlyOwnedTerritories() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(7));
        GameState gameState = service.createDefaultTwoPlayerGame();
        service.simulateTerritorySelection(gameState);

        service.simulateInitialArmyPlacement(gameState);

        for (Player player : gameState.getPlayers()) {
            assertTrue(player.getControlledTerritories().stream()
                    .allMatch(territory -> territory.getOwner() == player));
        }
    }

    @Test
    void simulateInitialArmyPlacement_entersReinforcement() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(8));
        GameState gameState = service.createDefaultTwoPlayerGame();
        service.simulateTerritorySelection(gameState);

        service.simulateInitialArmyPlacement(gameState);

        assertEquals(GamePhase.REINFORCEMENT, gameState.getCurrentPhase());
        assertEquals(SetupStage.COMPLETE, gameState.getSetupStage());
        assertEquals(
                gameState.getTurnOrder().get(0),
                gameState.getCurrentPlayer()
        );
    }

    @Test
    void simulateInitialArmyPlacement_rejectsWrongSetupStage() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(12));
        GameState gameState = new GameState();
        gameState.setSetupStage(SetupStage.TERRITORY_SELECTION);

        assertThrows(IllegalStateException.class,
                () -> service.simulateInitialArmyPlacement(gameState),
                "Army simulation requires initial army placement");
    }

    @Test
    void simulateInitialArmyPlacement_rejectsPlayerWithNoTerritories() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(13));
        GameState gameState = new GameState();
        Player player = new Player(
                1,
                "Ada",
                PlayerColor.BLACK,
                1,
                new java.util.ArrayList<>()
        );
        gameState.setPlayers(List.of(player));
        gameState.setTurnOrder(List.of(player));
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.SETUP);
        gameState.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);

        assertThrows(IllegalStateException.class,
                () -> service.simulateInitialArmyPlacement(gameState),
                "Setup player must control at least one territory");
    }

    @Test
    void simulateReinforcementPlacement_placesEveryReinforcementArmy() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(9));
        GameState gameState = simulateCompleteSetup(service);
        Player currentPlayer = gameState.getCurrentPlayer();
        int reinforcements = currentPlayer.getRemainingArmiesToPlace();
        int armiesBefore = currentPlayer.getControlledTerritories().stream()
                .mapToInt(Territory::getArmyCount)
                .sum();

        service.simulateReinforcementPlacement(gameState);

        int armiesAfter = currentPlayer.getControlledTerritories().stream()
                .mapToInt(Territory::getArmyCount)
                .sum();
        assertEquals(armiesBefore + reinforcements, armiesAfter);
        assertEquals(0, currentPlayer.getRemainingArmiesToPlace());
    }

    @Test
    void simulateReinforcementPlacement_usesOnlyOwnedTerritories() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(10));
        GameState gameState = simulateCompleteSetup(service);
        Player currentPlayer = gameState.getCurrentPlayer();
        Player otherPlayer = gameState.getPlayers().stream()
                .filter(player -> player != currentPlayer)
                .findFirst()
                .orElseThrow();
        List<Integer> otherPlayerArmiesBefore =
                otherPlayer.getControlledTerritories().stream()
                        .map(Territory::getArmyCount)
                        .collect(Collectors.toList());

        service.simulateReinforcementPlacement(gameState);

        assertEquals(
                otherPlayerArmiesBefore,
                otherPlayer.getControlledTerritories().stream()
                        .map(Territory::getArmyCount)
                        .collect(Collectors.toList())
        );
    }

    @Test
    void simulateReinforcementPlacement_entersAttackPhase() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(11));
        GameState gameState = simulateCompleteSetup(service);

        service.simulateReinforcementPlacement(gameState);

        assertEquals(GamePhase.ATTACK, gameState.getCurrentPhase());
    }

    @Test
    void simulateReinforcementPlacement_rejectsWrongPhase() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(14));
        GameState gameState = new GameState();
        Player player = new Player(
                1,
                "Ada",
                PlayerColor.BLACK,
                1,
                new java.util.ArrayList<>()
        );
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.SETUP);

        assertThrows(IllegalStateException.class,
                () -> service.simulateReinforcementPlacement(gameState),
                "Reinforcement simulation requires reinforcement phase");
    }

    @Test
    void simulateReinforcementPlacement_rejectsPlayerWithNoTerritories() {
        SetupSimulationService service =
                new SetupSimulationService(new Random(15));
        GameState gameState = new GameState();
        Player player = new Player(
                1,
                "Ada",
                PlayerColor.BLACK,
                1,
                new java.util.ArrayList<>()
        );
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.REINFORCEMENT);

        assertThrows(IllegalStateException.class,
                () -> service.simulateReinforcementPlacement(gameState),
                "Current player must control at least one territory");
    }

    @Test
    void simulationWithSeed_producesDeterministicResult() {
        GameState firstGame = simulateCompleteSetup(12);
        GameState secondGame = simulateCompleteSetup(12);

        assertEquals(ownerNames(firstGame), ownerNames(secondGame));
        assertEquals(armyCounts(firstGame), armyCounts(secondGame));
    }

    private GameState createSimulatedTerritoryDraft(final int seed) {
        SetupSimulationService service =
                new SetupSimulationService(new Random(seed));
        GameState gameState = service.createDefaultTwoPlayerGame();
        service.simulateTerritorySelection(gameState);
        return gameState;
    }

    private GameState simulateCompleteSetup(final int seed) {
        SetupSimulationService service =
                new SetupSimulationService(new Random(seed));
        return simulateCompleteSetup(service);
    }

    private GameState simulateCompleteSetup(
            final SetupSimulationService service
    ) {
        GameState gameState = service.createDefaultTwoPlayerGame();
        service.simulateTerritorySelection(gameState);
        service.simulateInitialArmyPlacement(gameState);
        return gameState;
    }

    private List<String> ownerNames(final GameState gameState) {
        return gameState.getTerritories().stream()
                .map(territory -> territory.getOwner().getName())
                .collect(Collectors.toList());
    }

    private List<Integer> armyCounts(final GameState gameState) {
        return gameState.getTerritories().stream()
                .map(Territory::getArmyCount)
                .collect(Collectors.toList());
    }
}

