package service;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.GamePhase;
import model.GameState;
import model.Player;
import model.SetupStage;
import model.Territory;

public final class InitialArmyPlacementTest {

    private GameSetupService service;
    private GameState gameState;
    private Player firstPlayer;
    private Player secondPlayer;
    private Territory firstTerritory;
    private Territory secondTerritory;

    @BeforeEach
    void setUp() {
        service = new GameSetupService();
        firstPlayer = new Player(
                0, "P1", PlayerColor.BLUE, 3, new ArrayList<>());
        secondPlayer = new Player(
                1, "P2", PlayerColor.GREEN, 2, new ArrayList<>());
        firstTerritory = new Territory();
        firstTerritory.setOwner(firstPlayer);
        firstTerritory.setArmyCount(1);
        secondTerritory = new Territory();
        secondTerritory.setOwner(secondPlayer);
        secondTerritory.setArmyCount(1);
        firstPlayer.addControlledTerritory(firstTerritory);
        secondPlayer.addControlledTerritory(secondTerritory);

        gameState = new GameState();
        gameState.setPlayers(List.of(firstPlayer, secondPlayer));
        gameState.setActivePlayers(List.of(firstPlayer, secondPlayer));
        gameState.setTurnOrder(List.of(firstPlayer, secondPlayer));
        gameState.setTerritories(
                List.of(firstTerritory, secondTerritory));
        gameState.setCurrentPlayer(firstPlayer);
        gameState.setCurrentPhase(GamePhase.SETUP);
        gameState.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);
    }

    @Test
    void placeInitialArmies_addsArmiesToOwnedTerritory() {
        service.placeInitialArmies(
                gameState, firstPlayer, firstTerritory, 2);

        assertEquals(3, firstTerritory.getArmyCount());
    }

    @Test
    void placeInitialArmies_decreasesRemainingArmyCount() {
        service.placeInitialArmies(
                gameState, firstPlayer, firstTerritory, 2);

        assertEquals(1, firstPlayer.getRemainingArmiesToPlace());
    }

    @Test
    void placeInitialArmies_rejectsEnemyTerritory() {
        assertThrows(IllegalArgumentException.class,
                () -> service.placeInitialArmies(
                        gameState, firstPlayer, secondTerritory, 1));
    }

    @Test
    void placeInitialArmies_rejectsNonCurrentPlayer() {
        assertThrows(IllegalArgumentException.class,
                () -> service.placeInitialArmies(
                        gameState, secondPlayer, secondTerritory, 1));
    }

    @Test
    void placeInitialArmies_rejectsZeroArmies() {
        assertThrows(IllegalArgumentException.class,
                () -> service.placeInitialArmies(
                        gameState, firstPlayer, firstTerritory, 0));
    }

    @Test
    void placeInitialArmies_rejectsNegativeArmies() {
        assertThrows(IllegalArgumentException.class,
                () -> service.placeInitialArmies(
                        gameState, firstPlayer, firstTerritory, -1));
    }

    @Test
    void placeInitialArmies_rejectsMoreThanRemainingArmies() {
        assertThrows(IllegalArgumentException.class,
                () -> service.placeInitialArmies(
                        gameState, firstPlayer, firstTerritory, 4));
    }

    @Test
    void findNextSetupPlayer_skipsPlayersWithNoArmiesRemaining() {
        Player thirdPlayer = new Player(
                2, "P3", PlayerColor.YELLOW, 1, new ArrayList<>());
        secondPlayer.setRemainingArmiesToPlace(0);
        gameState.setPlayers(
                List.of(firstPlayer, secondPlayer, thirdPlayer));
        gameState.setTurnOrder(
                List.of(firstPlayer, secondPlayer, thirdPlayer));

        assertSame(thirdPlayer, service.findNextSetupPlayer(gameState));
    }

    @Test
    void findNextSetupPlayer_rejectsCompletedPlacement() {
        firstPlayer.setRemainingArmiesToPlace(0);
        secondPlayer.setRemainingArmiesToPlace(0);

        assertThrows(IllegalStateException.class,
                () -> service.findNextSetupPlayer(gameState));
    }

    @Test
    void placeInitialArmies_advancesAccordingToTurnOrder() {
        service.placeInitialArmies(
                gameState, firstPlayer, firstTerritory, 1);

        assertSame(secondPlayer, gameState.getCurrentPlayer());
    }

    @Test
    void placeInitialArmies_keepsGameInSetupAfterFinalPlacement() {
        service.placeInitialArmies(
                gameState, firstPlayer, firstTerritory, 3);
        service.placeInitialArmies(
                gameState, secondPlayer, secondTerritory, 2);

        assertTrue(service.isInitialArmyPlacementComplete(gameState));
        assertSame(secondPlayer, gameState.getCurrentPlayer());
        assertEquals(GamePhase.SETUP, gameState.getCurrentPhase());
        assertEquals(
                SetupStage.INITIAL_ARMY_PLACEMENT,
                gameState.getSetupStage()
        );
    }

    @Test
    void completeSetup_rejectsIncompletePlacement() {
        assertThrows(IllegalStateException.class,
                () -> service.completeSetup(gameState));
    }

    @Test
    void completeSetup_entersFirstPlayersReinforcementPhase() {
        firstPlayer.setRemainingArmiesToPlace(0);
        secondPlayer.setRemainingArmiesToPlace(0);
        gameState.setCurrentPlayer(secondPlayer);

        service.completeSetup(gameState);

        assertSame(firstPlayer, gameState.getCurrentPlayer());
        assertEquals(
                GamePhase.REINFORCEMENT,
                gameState.getCurrentPhase()
        );
        assertEquals(3, firstPlayer.getRemainingArmiesToPlace());
        assertEquals(SetupStage.COMPLETE, gameState.getSetupStage());
    }

    @Test
    void setupOrchestration_startsInSetupPhase() {
        GameState newGame = service.setupOrchestration(
                List.of("P1", "P2"),
                List.of(PlayerColor.BLUE, PlayerColor.GREEN)
        );

        assertEquals(GamePhase.SETUP, newGame.getCurrentPhase());
        assertFalse(service.isInitialArmyPlacementComplete(gameState));
        firstPlayer.setRemainingArmiesToPlace(0);
        secondPlayer.setRemainingArmiesToPlace(0);
        assertTrue(service.isInitialArmyPlacementComplete(gameState));
    }
}

