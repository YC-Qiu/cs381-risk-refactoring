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
        this.currentPlayer = newCurrentPlayer;
    }

    public final GamePhase getCurrentPhase() {
        return currentPhase;
    }

    public final void setCurrentPhase(final GamePhase newCurrentPhase) {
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

    public final void setGameFinished(final boolean gameEnd) {
        this.gameFinished = gameEnd;
    }

    public final boolean getGameFinished() {
        return gameFinished;
    }

    public final void setWinner(final Player player) {
        this.winner = player;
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


