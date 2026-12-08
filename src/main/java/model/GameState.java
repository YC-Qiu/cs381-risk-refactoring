package model;

import java.util.ArrayList;
import java.util.List;

public class GameState {

    private List<Player> players;
    private List<Territory> territories;
    private List<Player> turnOrder;
    private Player currentPlayer;
    private GamePhase currentPhase;
    private SetupStage setupStage;
    private List<Player> activePlayers;
    private boolean gameFinished;
    private Player winner;
    private PendingConquest pendingConquest;

    public GameState() {
        this.players = new ArrayList<>();
        this.territories = new ArrayList<>();
        this.turnOrder = new ArrayList<>();
        this.activePlayers = new ArrayList<>();
    }

    public final List<Player> getPlayers() {
        return List.copyOf(players);
    }

    public final void setPlayers(final List<Player> newPlayers) {
        this.players = List.copyOf(newPlayers);
    }

    public final List<Territory> getTerritories() {
        return List.copyOf(territories);
    }

    public final void setTerritories(final List<Territory> newTerritories) {
        this.territories = List.copyOf(newTerritories);
    }

    public final List<Player> getTurnOrder() {
        return List.copyOf(turnOrder);
    }

    public final void setTurnOrder(final List<Player> newTurnOrder) {
        this.turnOrder = List.copyOf(newTurnOrder);
    }

    public final Player getCurrentPlayer() {
        return currentPlayer;
    }

    public final void setCurrentPlayer(final Player newCurrentPlayer) {
        if (gameFinished) {
            throw new IllegalStateException(
                    "A finished game cannot change turns");
        }
        this.currentPlayer = newCurrentPlayer;
    }

    public final GamePhase getCurrentPhase() {
        return currentPhase;
    }

    public final void setCurrentPhase(final GamePhase newCurrentPhase) {
        if (newCurrentPhase == GamePhase.ENDGAME || gameFinished) {
            throw new IllegalStateException("Use finishGame to enter endgame");
        }
        this.currentPhase = newCurrentPhase;
    }

    public final SetupStage getSetupStage() {
        return setupStage;
    }

    public final void setSetupStage(final SetupStage newSetupStage) {
        this.setupStage = newSetupStage;
    }

    public final List<Player> getActivePlayers() {
        return List.copyOf(activePlayers);
    }

    public final void setActivePlayers(final List<Player> newActivePlayers) {
        this.activePlayers = List.copyOf(newActivePlayers);
    }


    public final boolean getGameFinished() {
        return gameFinished;
    }

    /**
     * Records all endgame fields together after the service decides victory.
     */
    public final void finishGame(final Player winningPlayer) {
        if (winningPlayer == null || !activePlayers.contains(winningPlayer)) {
            throw new IllegalArgumentException(
                    "Winner must be an active player");
        }
        if (gameFinished && winner != winningPlayer) {
            throw new IllegalStateException(
                    "A finished game's winner cannot change");
        }
        winner = winningPlayer;
        gameFinished = true;
        currentPhase = GamePhase.ENDGAME;
        pendingConquest = null;
    }

    /** Commits the next player, phase, and allocation only after validation. */
    public final void beginReinforcement(
            final Player player, final int armies) {
        if (gameFinished || (currentPhase != GamePhase.SETUP
                && currentPhase != GamePhase.FORTIFY)) {
            throw new IllegalStateException("Cannot begin reinforcement now");
        }
        if (player == null || !turnOrder.contains(player)
                || !activePlayers.contains(player) || armies < 0
                || pendingConquest != null) {
            throw new IllegalArgumentException("Invalid turn state");
        }
        player.setRemainingArmiesToPlace(armies);
        currentPlayer = player;
        currentPhase = GamePhase.REINFORCEMENT;
        setupStage = SetupStage.COMPLETE;
    }

    public final Player getWinner() {
        return winner;
    }

    public final boolean isConquestMoveRequired() {
        return pendingConquest != null;
    }

    public final PendingConquest getPendingConquest() {
        return pendingConquest;
    }

    public final void setPendingConquest(
            final PendingConquest newPendingConquest
    ) {
        if (newPendingConquest == null) {
            throw new NullPointerException("pendingConquest");
        }
        pendingConquest = newPendingConquest;
    }

    public final void clearPendingConquest() {
        pendingConquest = null;
    }
}



