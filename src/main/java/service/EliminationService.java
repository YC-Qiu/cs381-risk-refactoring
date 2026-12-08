package service;

import model.GameState;
import model.Player;

import java.util.ArrayList;
import java.util.List;

public final class EliminationService {

    /**
     * Determines if a player should be eliminated
     * They control no territories
     */
    public boolean shouldEliminate(final Player player) {
        return player.getControlledTerritories().isEmpty();
    }

    /**
     * eliminates player if needed
     * Removes them from activePlayers and TurnOrder, but not players
     */
    public boolean eliminatePlayerIfNecessary(final Player player,
                                   final GameState gameState) {
        if (!shouldEliminate(player)) {
            return false;
        }

        List<Player> activePlayers = gameState.getActivePlayers();
        List<Player> players = new ArrayList<>(activePlayers);
        players.remove(player);
        gameState.setActivePlayers(players);

        List<Player> turnOrderInitial = gameState.getTurnOrder();
        List<Player> turnOrder = new ArrayList<>(turnOrderInitial);
        turnOrder.remove(player);
        gameState.setTurnOrder(turnOrder);

        return true;
    }

}

