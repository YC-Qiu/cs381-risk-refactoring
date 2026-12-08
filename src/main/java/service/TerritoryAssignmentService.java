package service;

import java.util.List;

import domain.GameConstants;
import model.GameState;
import model.Player;
import model.SetupStage;
import model.Territory;

public class TerritoryAssignmentService {

    public final void assignTerritoryToPlayer(
            final Territory territory,
            final Player player) {

        territory.setOwner(player);
    }

    /**
     * Assign armies to a named territory in the given game state.
     */
    public static void assignArmyToTerritory(
            final GameState state,
            final Player player,
            final String territoryName,
            final int armyCount
    ) {

        if (player.getRemainingArmiesToPlace() < armyCount) {
            throw new IllegalArgumentException(
                    "Player does not have enough armies to place"
            );
        }

        if (!TerritoryService.playerOwnsTerritory(
                player,
                state,
                territoryName)) {
            throw new IllegalArgumentException(
                    "Player does not own the specified territory"
            );
        }

        model.Territory territory
                = TerritoryService.findTerritoryByName(state, territoryName);
        territory.setArmyCount(territory.getArmyCount() + armyCount);
        player.setRemainingArmiesToPlace(
                player.getRemainingArmiesToPlace() - armyCount
        );
    }

    public final void assignTerritories(final GameState gameState) {
        List<Player> players = gameState.getPlayers();
        if (players.isEmpty()) {
            throw new IllegalArgumentException(
                    "gameState must have at least one player"
            );
        }

        TerritoryAdjacencyService adjacencyService =
                new TerritoryAdjacencyService();
        List<Territory> territories =
                adjacencyService.createAllTerritories();
        int playerCount = players.size();

        for (int i = 0; i < territories.size(); i++) {
            Territory territory = territories.get(i);
            Player player = players.get(i % playerCount);
            territory.setOwner(player);
            territory.setArmyCount(1);
            player.addControlledTerritory(territory);
        }

        gameState.setTerritories(territories);
    }

    public final boolean canClaimTerritory(
            final GameState gameState,
            final Player player,
            final Territory territory
    ) {
        return gameState.getSetupStage() == SetupStage.TERRITORY_SELECTION
                && gameState.getCurrentPlayer() == player
                && gameState.getTerritories().contains(territory)
                && territory.getOwner() == null;
    }

    public final void claimTerritory(
            final GameState gameState,
            final Player player,
            final Territory territory
    ) {
        if (!canClaimTerritory(gameState, player, territory)) {
            throw new IllegalArgumentException(
                    "Territory cannot be claimed by this player"
            );
        }

        territory.setOwner(player);
        territory.setArmyCount(1);
        player.addControlledTerritory(territory);
        gameState.setCurrentPlayer(findNextDraftPlayer(gameState));
    }

    public final boolean isTerritoryDraftComplete(
            final GameState gameState
    ) {
        List<Territory> territories = gameState.getTerritories();
        return territories.size() == GameConstants.TOTAL_TERRITORIES
                && territories.stream().allMatch(
                        territory -> territory.getOwner() != null
                );
    }

    public final Player findNextDraftPlayer(final GameState gameState) {
        List<Player> turnOrder = gameState.getTurnOrder();
        int currentPlayerIndex =
                turnOrder.indexOf(gameState.getCurrentPlayer());
        if (currentPlayerIndex < 0) {
            throw new IllegalStateException(
                    "Current player must be in the draft turn order"
            );
        }
        int nextPlayerIndex = (currentPlayerIndex + 1) % turnOrder.size();
        return turnOrder.get(nextPlayerIndex);
    }

    public final void completeTerritoryDraft(final GameState gameState) {
        if (gameState.getSetupStage() != SetupStage.TERRITORY_SELECTION
                || !isTerritoryDraftComplete(gameState)) {
            throw new IllegalStateException(
                    "Territory draft cannot complete while territories "
                    + "remain unowned"
            );
        }

        GameSetupService setupService = new GameSetupService();
        setupService.initializeRemainingSetupArmies(gameState);
        gameState.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);
    }

    public final void placeInitialOneArmyPerTerritory(
            final GameState state
    ) {

        List<Territory> allTeritories = state.getTerritories();

        for (int i = 0; i < allTeritories.size(); i++) {
            Territory territory = state.getTerritories().get(i);
            territory.setArmyCount(1);
        }
    }
}

