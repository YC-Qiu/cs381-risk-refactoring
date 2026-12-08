package service;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import model.Continent;
import model.GameState;
import model.Player;
import model.Territory;


public class EliminationServiceTest {

    @Test
    void TC1_eliminatePlayerIfNecessary_removesPlayerWithNoTerritories() {
        List<Territory> controlledTer = new ArrayList<>();
        List<Player> players = new ArrayList<>();
        List<Player> turnOrder = new ArrayList<>();
        GameState gameState = new GameState();
        Player player = new Player(1, "A", PlayerColor.BLUE, 0, controlledTer);
        players.add(player);
        turnOrder.add(player);
        gameState.setPlayers(players);
        gameState.setActivePlayers(players);
        gameState.setTurnOrder(turnOrder);
        EliminationService eS = new EliminationService();
        assertTrue(eS.eliminatePlayerIfNecessary(player, gameState));
        assertFalse(gameState.getActivePlayers().contains(player));

    }
    @Test
    void TC2_eliminatePlayerIfNecessary_keepsPlayerWithTerritory() {
        List<Territory> controlledTer = new ArrayList<>();
        GameState gameState = new GameState();
        List<Player> players = new ArrayList<>();
        List<Player> turnOrder = new ArrayList<>();
        List<Player> activePlayers = new ArrayList<>();
        Player player = new Player(1, "A", PlayerColor.BLUE, 0, controlledTer);
        Territory t1 = new Territory("Japan", player, 5, Continent.ASIA);
        players.add(player);
        turnOrder.add(player);
        activePlayers.add(player);
        controlledTer.add(t1);
        gameState.setPlayers(players);
        gameState.setActivePlayers(activePlayers);
        gameState.setTurnOrder(turnOrder);

        player.setControlledTerritories(controlledTer);
        EliminationService eS = new EliminationService();
        assertFalse(eS.eliminatePlayerIfNecessary(player, gameState));
        assertTrue(gameState.getActivePlayers().contains(player));
    }

    @Test
    void TC3_eliminatePlayerIfNecessary_removesPlayerFromTurnOrder() {
        List<Territory> controlledTer = new ArrayList<>();
        List<Player> players = new ArrayList<>();
        List<Player> turnOrder = new ArrayList<>();
        GameState gameState = new GameState();
        Player player = new Player(1, "A", PlayerColor.BLUE, 0, controlledTer);
        players.add(player);
        turnOrder.add(player);
        gameState.setPlayers(players);
        gameState.setActivePlayers(players);
        gameState.setTurnOrder(turnOrder);
        EliminationService eS = new EliminationService();
        eS.eliminatePlayerIfNecessary(player, gameState);
        assertFalse(gameState.getTurnOrder().contains(player));

    }

    @Test
    void TC4_shouldUpdateActivePlayerListAfterElimination() {

        List<Territory> controlledTer = new ArrayList<>();
        List<Player> players = new ArrayList<>();
        List<Player> turnOrder = new ArrayList<>();
        GameState gameState = new GameState();
        Player player = new Player(1, "A", PlayerColor.BLUE, 0, controlledTer);
        players.add(player);
        turnOrder.add(player);
        gameState.setPlayers(players);
        gameState.setActivePlayers(players);
        gameState.setTurnOrder(turnOrder);
        int preLength = gameState.getActivePlayers().size() - 1;
        EliminationService eS = new EliminationService();
        eS.eliminatePlayerIfNecessary(player, gameState);
        assertEquals(preLength, gameState.getActivePlayers().size());
    }

}

