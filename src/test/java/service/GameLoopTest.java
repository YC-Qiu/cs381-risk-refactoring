package service;

import model.GamePhase;
import model.GameState;
import model.Player;
import model.Territory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameLoopTest {

    @Test
    void TC1_shouldContinueGameWhenNoPlayerIsEliminatedAndNoOneHasWon() {
        EliminationService es = new EliminationService();
        WinnerService ws = new WinnerService();
        GameLoopService gls = new GameLoopService(ws, es);
        GameState gameState = new GameState();
        gameState.setGameFinished(false);
        gameState.setCurrentPhase(GamePhase.FORTIFY);
        List<Territory> controlledT1 = Collections.nCopies(28, new Territory());
        List<Territory> controlledT2 = Collections.nCopies(14, new Territory());
        Player player1 = new Player(1, "A", PlayerColor.BLUE, 9, controlledT1);
        Player player2 = new Player(2, "B", PlayerColor.RED, 9, controlledT2);
        List<Player> activePlayer = new ArrayList<>();
        activePlayer.add(player1);
        activePlayer.add(player2);
        gameState.setPlayers(activePlayer);
        gameState.setActivePlayers(activePlayer);
        gls.resolvePostConquestState(player2, gameState);
        assertEquals(2, gameState.getActivePlayers().size());
        assertFalse(gameState.getGameFinished());
    }

    @Test
    void TC2_shouldEliminatePlayerAfterLastTerritoryIsLost() {
        EliminationService es = new EliminationService();
        WinnerService ws = new WinnerService();
        GameLoopService gls = new GameLoopService(ws, es);
        GameState gameState = new GameState();
        gameState.setGameFinished(false);
        gameState.setCurrentPhase(GamePhase.FORTIFY);
        List<Territory> controlledT1 = Collections.nCopies(28, new Territory());
        List<Territory> controlledT2 = Collections.nCopies(14, new Territory());
        List<Territory> controlledT3 = Collections.nCopies(0, new Territory());
        Player player1 = new Player(1, "A", PlayerColor.BLUE, 9, controlledT1);
        Player player2 = new Player(2, "B", PlayerColor.RED, 9, controlledT2);
        Player player3 = new Player(3, "C", PlayerColor.BLACK, 9, controlledT3);
        List<Player> activePlayer = new ArrayList<>();
        activePlayer.add(player1);
        activePlayer.add(player2);
        activePlayer.add(player3);
        gameState.setPlayers(activePlayer);
        gameState.setActivePlayers(activePlayer);
        gameState.setTurnOrder(activePlayer);
        gls.resolvePostConquestState(player3, gameState);
        assertEquals(2, gameState.getActivePlayers().size());

    }

    @Test
    void TC3_shouldEndGameImmediatelyWhenOnlyOnePlayerRemainsPostElimination() {
        EliminationService es = new EliminationService();
        WinnerService ws = new WinnerService();
        GameLoopService gls = new GameLoopService(ws, es);
        GameState gameState = new GameState();
        gameState.setGameFinished(false);
        gameState.setCurrentPhase(GamePhase.FORTIFY);
        List<Territory> controlledT1 = Collections.nCopies(42, new Territory());
        List<Territory> controlledT2 = Collections.nCopies(0, new Territory());
        Player player1 = new Player(1, "A", PlayerColor.BLUE, 9, controlledT1);
        Player player2 = new Player(2, "B", PlayerColor.RED, 9, controlledT2);
        List<Player> activePlayer = new ArrayList<>();
        activePlayer.add(player1);
        activePlayer.add(player2);
        gameState.setPlayers(activePlayer);
        gameState.setActivePlayers(activePlayer);
        gameState.setTerritories(controlledT1);
        gls.resolvePostConquestState(player2, gameState);
        assertEquals(1, gameState.getActivePlayers().size());
        assertTrue(gameState.getGameFinished());
        assertEquals(GamePhase.ENDGAME, gameState.getCurrentPhase());
    }

    @Test
    void TC4_shouldEndGameImmediatelyWhenOnlyOnePlayerRemainsInTurnChange() {
        EliminationService es = new EliminationService();
        WinnerService ws = new WinnerService();
        GameLoopService gls = new GameLoopService(ws, es);
        GameState gameState = new GameState();
        gameState.setGameFinished(false);
        gameState.setCurrentPhase(GamePhase.FORTIFY);
        List<Territory> controlledT1 = Collections.nCopies(42, new Territory());
        Player player1 = new Player(1, "A", PlayerColor.BLUE, 9, controlledT1);
        List<Player> activePlayer = new ArrayList<>();
        activePlayer.add(player1);
        gameState.setPlayers(activePlayer);
        gameState.setActivePlayers(activePlayer);
        gameState.setTerritories(controlledT1);
        gls.resolveEndOfTurn(gameState);
        assertEquals(GamePhase.ENDGAME, gameState.getCurrentPhase());

    }

    @Test
    void TC5_shouldPassTurnOnlyWhenGameHasNotEnded_Ex1() {
        EliminationService es = new EliminationService();
        WinnerService ws = new WinnerService();
        GameLoopService gls = new GameLoopService(ws, es);
        GameState gameState = new GameState();
        gameState.setGameFinished(false);
        gameState.setCurrentPhase(GamePhase.FORTIFY);
        List<Territory> controlledT1 = Collections.nCopies(14, new Territory());
        List<Territory> controlledT2 = Collections.nCopies(14, new Territory());
        List<Territory> controlledT3 = Collections.nCopies(14, new Territory());
        Player player1 = new Player(1, "A", PlayerColor.BLUE, 9, controlledT1);
        Player player2 = new Player(2, "B", PlayerColor.RED, 9, controlledT2);
        Player player3 = new Player(3, "C", PlayerColor.BLACK, 9, controlledT3);
        List<Player> activePlayer = new ArrayList<>();
        activePlayer.add(player1);
        activePlayer.add(player2);
        activePlayer.add(player3);
        gameState.setPlayers(activePlayer);
        gameState.setActivePlayers(activePlayer);
        gameState.setTurnOrder(activePlayer);
        gameState.setCurrentPlayer(player1);
        gls.resolveEndOfTurn(gameState);
        assertEquals(3, gameState.getActivePlayers().size());
        assertEquals(player2, gameState.getCurrentPlayer());
    }

    @Test
    void TC6_shouldPassTurnOnlyWhenGameHasNotEnded_Ex2() {
        EliminationService es = new EliminationService();
        WinnerService ws = new WinnerService();
        GameLoopService gls = new GameLoopService(ws, es);
        GameState gameState = new GameState();
        gameState.setGameFinished(false);
        gameState.setCurrentPhase(GamePhase.FORTIFY);
        List<Territory> controlledT1 = Collections.nCopies(14, new Territory());
        List<Territory> controlledT2 = Collections.nCopies(14, new Territory());
        List<Territory> controlledT3 = Collections.nCopies(14, new Territory());
        Player player1 = new Player(1, "A", PlayerColor.BLUE, 9, controlledT1);
        Player player2 = new Player(2, "B", PlayerColor.RED, 9, controlledT2);
        Player player3 = new Player(3, "C", PlayerColor.BLACK, 9, controlledT3);
        List<Player> activePlayer = new ArrayList<>();
        activePlayer.add(player1);
        activePlayer.add(player2);
        activePlayer.add(player3);
        gameState.setPlayers(activePlayer);
        gameState.setActivePlayers(activePlayer);
        gameState.setTurnOrder(activePlayer);
        gameState.setCurrentPlayer(player2);
        gls.resolveEndOfTurn(gameState);
        assertEquals(3, gameState.getActivePlayers().size());
        assertEquals(player3, gameState.getCurrentPlayer());
    }

    @Test
    void TC7_shouldPassTurnOnlyWhenGameHasNotEnded_Ex2() {
        EliminationService es = new EliminationService();
        WinnerService ws = new WinnerService();
        GameLoopService gls = new GameLoopService(ws, es);
        GameState gameState = new GameState();
        gameState.setGameFinished(false);
        gameState.setCurrentPhase(GamePhase.FORTIFY);
        List<Territory> controlledT1 = Collections.nCopies(14, new Territory());
        List<Territory> controlledT2 = Collections.nCopies(14, new Territory());
        List<Territory> controlledT3 = Collections.nCopies(14, new Territory());
        Player player1 = new Player(1, "A", PlayerColor.BLUE, 9, controlledT1);
        Player player2 = new Player(2, "B", PlayerColor.RED, 9, controlledT2);
        Player player3 = new Player(3, "C", PlayerColor.BLACK, 9, controlledT3);
        List<Player> activePlayer = new ArrayList<>();
        activePlayer.add(player1);
        activePlayer.add(player2);
        activePlayer.add(player3);
        gameState.setPlayers(activePlayer);
        gameState.setActivePlayers(activePlayer);
        gameState.setTurnOrder(activePlayer);
        gameState.setCurrentPlayer(player3);
        gls.resolveEndOfTurn(gameState);
        assertEquals(3, gameState.getActivePlayers().size());
        assertEquals(player1, gameState.getCurrentPlayer());
    }

    @Test
    void TC8_shouldSkipEmptyPlayersWhenAdvancingTurn() {
        EliminationService es = new EliminationService();
        WinnerService ws = new WinnerService();
        GameLoopService gls = new GameLoopService(ws, es);
        GameState gameState = new GameState();
        gameState.setGameFinished(false);
        gameState.setCurrentPhase(GamePhase.FORTIFY);
        List<Territory> controlledT1 = Collections.nCopies(14, new Territory());
        List<Territory> controlledT2 = Collections.emptyList();
        List<Territory> controlledT3 = Collections.nCopies(14, new Territory());
        Player player1 = new Player(1,
                "A",
                PlayerColor.BLUE,
                9,
                controlledT1
        );
        Player player2 = new Player(
                2,
                "B",
                PlayerColor.RED,
                9,
                controlledT2);
        Player player3 = new Player(
                3,
                "C",
                PlayerColor.BLACK,
                9,
                controlledT3
        );
        List<Player> activePlayer = new ArrayList<>();
        activePlayer.add(player1);
        activePlayer.add(player2);
        activePlayer.add(player3);
        gameState.setPlayers(activePlayer);
        gameState.setActivePlayers(activePlayer);
        gameState.setTurnOrder(activePlayer);
        gameState.setCurrentPlayer(player1);

        gls.resolveEndOfTurn(gameState);

        assertEquals(3, gameState.getActivePlayers().size());
        assertEquals(player3, gameState.getCurrentPlayer());
        assertEquals(GamePhase.REINFORCEMENT, gameState.getCurrentPhase());
    }

    // Don't think I need to include this test, because fortification feels
    // unnecessary to include, yes the previous phase should be fortification
    // but that is a completely prior and separate state to turn changing and
    // checking for elimination and winner scenarios
    // @Test
    // void TC8_shouldIntegrateFortifyEliminationAndWinConditionCorrectly() {}

}
