package service;

import java.util.List;
import java.util.Objects;

import model.GamePhase;
import model.GameState;
import model.Player;

/**
 * Coordinates legal phase transitions and current-player advancement.
 */
public final class GameFlowService {

    private final ReinforcementService reinforcementService;

    public GameFlowService() {
        this(new ReinforcementService());
    }

    public GameFlowService(
            final ReinforcementService injectedReinforcementService
    ) {
        reinforcementService = Objects.requireNonNull(
                injectedReinforcementService,
                "reinforcementService"
        );
    }

    public void requireActiveGame(final GameState gameState) {
        Objects.requireNonNull(gameState, "gameState");
        if (gameState.getGameFinished()
                || gameState.getCurrentPhase() == GamePhase.ENDGAME) {
            throw new IllegalStateException("The game has already ended");
        }
    }

    public void requirePhase(
            final GameState gameState,
            final GamePhase requiredPhase
    ) {
        requireActiveGame(gameState);
        Objects.requireNonNull(requiredPhase, "requiredPhase");
        if (gameState.getCurrentPhase() != requiredPhase) {
            throw new IllegalStateException(
                    "Expected phase " + requiredPhase
                            + " but was " + gameState.getCurrentPhase()
            );
        }
    }

    public void beginTurn(final GameState gameState) {
        requireActiveGame(gameState);
        GamePhase currentPhase = gameState.getCurrentPhase();
        if (currentPhase != GamePhase.SETUP
                && currentPhase != GamePhase.FORTIFY) {
            throw new IllegalStateException(
                    "A turn can only begin after setup or fortification"
            );
        }
        Player currentPlayer = gameState.getCurrentPlayer();
        if (currentPlayer == null
                || !gameState.getTurnOrder().contains(currentPlayer)
                || !gameState.getActivePlayers().contains(currentPlayer)) {
            throw new IllegalStateException(
                    "Current player must be active and in the turn order"
            );
        }

        reinforcementService.startReinforcementPhase(gameState);
    }

    public void completeReinforcementPhase(final GameState gameState) {
        requirePhase(gameState, GamePhase.REINFORCEMENT);
        if (reinforcementService.canCompleteReinforcementPhase(gameState)) {
            gameState.setCurrentPhase(GamePhase.ATTACK);
        }
    }

    public void completeAttackPhase(final GameState gameState) {
        requirePhase(gameState, GamePhase.ATTACK);
        if (gameState.isConquestMoveRequired()) {
            throw new IllegalStateException("Complete the conquest move first");
        }
        gameState.setCurrentPhase(GamePhase.FORTIFY);
    }

    public void completeFortifyPhase(final GameState gameState) {
        endTurn(gameState);
    }

    public void endTurn(final GameState gameState) {
        requirePhase(gameState, GamePhase.FORTIFY);
        Player nextPlayer = findNextActivePlayer(gameState);
        int armies = reinforcementService.calculateTotalReinforcements(
                nextPlayer, gameState);
        gameState.beginReinforcement(nextPlayer, armies);
    }

    public Player findNextActivePlayer(final GameState gameState) {
        requireActiveGame(gameState);
        List<Player> turnOrder = gameState.getTurnOrder();
        List<Player> activePlayers = gameState.getActivePlayers();
        Player currentPlayer = gameState.getCurrentPlayer();
        int currentPlayerIndex = turnOrder.indexOf(currentPlayer);

        if (turnOrder.isEmpty() || activePlayers.isEmpty()) {
            throw new IllegalStateException(
                    "Turn order and active players must not be empty"
            );
        }
        if (currentPlayerIndex < 0) {
            throw new IllegalStateException(
                    "Current player must be in the turn order"
            );
        }

        for (int offset = 1; offset <= turnOrder.size(); offset++) {
            int nextPlayerIndex =
                    (currentPlayerIndex + offset) % turnOrder.size();
            Player candidate = turnOrder.get(nextPlayerIndex);
            if (activePlayers.contains(candidate)) {
                return candidate;
            }
        }

        throw new IllegalStateException(
                "No active player exists in the turn order"
        );
    }
}

