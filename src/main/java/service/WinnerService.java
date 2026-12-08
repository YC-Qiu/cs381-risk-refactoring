package service;

import model.GamePhase;
import model.GameState;
import model.Player;

public class WinnerService {

    private static final int TOTALTERRITORIES = 42;
    /**
     * determines if a player has won
     */
    private Player findWinner(
            final GameState gameState) {
        for (Player player : gameState.getActivePlayers()) {
            if (player.getControlledTerritories().size() == TOTALTERRITORIES) {
                return player;
            }
        }

        return null;
    }

    /**
     * if a player has won, declare winner, & end game
     */
    public boolean evaluateWinner(
            final GameState gameState) {
        Player winner = findWinner(gameState);
        if (winner == null) {
            return false;
        }

        gameState.setCurrentPhase(GamePhase.ENDGAME);
        gameState.setGameFinished(true);
        gameState.setWinner(winner);
        return true;
    }
}
