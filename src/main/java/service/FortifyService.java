package service;

import java.util.Objects;

import model.GamePhase;
import model.GameState;
import model.Player;
import model.Territory;

/**
 * Validates and performs the optional army movement during fortification.
 */
public final class FortifyService {

    private final TerritoryAdjacencyService adjacencyService;
    private final GameFlowService gameFlowService;

    public FortifyService() {
        this(new TerritoryAdjacencyService(), new GameFlowService());
    }

    public FortifyService(
            final TerritoryAdjacencyService injectedAdjacencyService
    ) {
        this(injectedAdjacencyService, new GameFlowService());
    }

    public FortifyService(
            final TerritoryAdjacencyService injectedAdjacencyService,
            final GameFlowService injectedGameFlowService
    ) {
        adjacencyService = Objects.requireNonNull(
                injectedAdjacencyService,
                "adjacencyService"
        );
        gameFlowService = Objects.requireNonNull(
                injectedGameFlowService,
                "gameFlowService"
        );
    }

    public boolean canFortify(
            final GameState gameState,
            final Player player,
            final Territory source,
            final Territory destination,
            final int armiesToMove
    ) {
        if (gameState.getCurrentPhase() != GamePhase.FORTIFY
                || !player.equals(gameState.getCurrentPlayer())
                || source == destination
                || armiesToMove <= 0
                || source.getArmyCount() <= armiesToMove
                || !player.equals(source.getOwner())
                || !player.equals(destination.getOwner())) {
            return false;
        }

        prepareBoard(gameState);
        return adjacencyService.areConnectedThroughOwnedTerritories(
                player,
                source,
                destination,
                gameState
        );
    }

    public void fortify(
            final GameState gameState,
            final Player player,
            final Territory source,
            final Territory destination,
            final int armiesToMove
    ) {
        gameFlowService.requirePhase(gameState, GamePhase.FORTIFY);
        if (!canFortify(
                gameState,
                player,
                source,
                destination,
                armiesToMove
        )) {
            throw new IllegalArgumentException("Invalid fortification");
        }

        source.setArmyCount(source.getArmyCount() - armiesToMove);
        destination.setArmyCount(destination.getArmyCount() + armiesToMove);
    }

    public void prepareBoard(final GameState gameState) {
        adjacencyService.initializeTerritoryAdjacency(
                gameState.getTerritories());
    }

    public void skipFortification(final GameState gameState) {
        gameFlowService.completeFortifyPhase(gameState);
    }
}

