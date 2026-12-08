package service;


import model.GameState;
import model.Player;

import java.util.ArrayList;
import java.util.List;
import model.Territory;
import java.util.Collections;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;


public class WinnerServiceTest {

    @Test
    void TC1_evaluateWinner_setsWinnerWhenOnePlayerOwnsAllTerritories() {
        WinnerService ws = new WinnerService();
        GameState gameState = new GameState();
        List<Player> players = new ArrayList<>();
        List<Territory> playerTer1 = Collections.nCopies(42, new Territory());
        Player player1 = new Player(1, "A", PlayerColor.RED, 4, playerTer1);
        gameState.setTerritories(playerTer1);
        players.add(player1);
        gameState.setPlayers(players);
        gameState.setActivePlayers(players);
        gameState.setTurnOrder(players);
        boolean result = ws.evaluateWinner(gameState);
        assertTrue(result);
    }

    @Test
    void TC2_evaluateWinner_doesNotEndGameWithMultipleOwners() {
        WinnerService ws = new WinnerService();
        GameState gameState = new GameState();
        List<Player> players = new ArrayList<>();
        List<Territory> territories = Collections.nCopies(42, new Territory());
        List<Territory> playerTer1 = Collections.nCopies(21, new Territory());
        Player player1 = new Player(1, "A", PlayerColor.RED, 4, playerTer1);
        List<Territory> playerTer2 = Collections.nCopies(21, new Territory());
        Player player2 = new Player(1, "A", PlayerColor.RED, 4, playerTer2);
        gameState.setTerritories(territories);
        players.add(player1);
        players.add(player2);
        gameState.setPlayers(players);
        gameState.setActivePlayers(players);
        gameState.setTurnOrder(players);
        boolean result1 = ws.evaluateWinner(gameState);
        assertFalse(result1);
    }

    @Test
    void TC3_shouldSetWinnerWhenGameEnds() {
        WinnerService ws = new WinnerService();
        GameState gameState = new GameState();
        List<Player> players = new ArrayList<>();
        List<Territory> playerTer1 = Collections.nCopies(42, new Territory());
        Player player1 = new Player(1, "A", PlayerColor.RED, 4, playerTer1);
        gameState.setTerritories(playerTer1);
        players.add(player1);
        gameState.setPlayers(players);
        gameState.setActivePlayers(players);
        gameState.setTurnOrder(players);
        boolean result = ws.evaluateWinner(gameState);
        assertTrue(result);
        assertEquals(player1, gameState.getWinner());

    }

    @Test
    void TC4_evaluateWinner_marksGameFinished() {
        WinnerService ws = new WinnerService();
        GameState gameState = new GameState();
        List<Player> players = new ArrayList<>();
        List<Territory> playerTer1 = Collections.nCopies(42, new Territory());
        Player player1 = new Player(1, "A", PlayerColor.RED, 4, playerTer1);
        gameState.setTerritories(playerTer1);
        players.add(player1);
        gameState.setPlayers(players);
        gameState.setActivePlayers(players);
        gameState.setTurnOrder(players);
        boolean result = ws.evaluateWinner(gameState);
        assertTrue(result);
        ws.evaluateWinner(gameState);
        assertEquals(player1, gameState.getWinner());
        assertTrue(gameState.getGameFinished());

    }

}

