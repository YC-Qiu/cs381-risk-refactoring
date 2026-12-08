package service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import domain.TerritoryCatalog;
import model.Continent;
import model.GameState;
import model.Player;
import model.Territory;
import model.GamePhase;

public class ReinforcementService {


    private static final Map<Continent, Integer> CONTINENT_BONUSES = Map.of(
            Continent.ASIA, 7,
            Continent.EUROPE, 5,
            Continent.NORTH_AMERICA, 5,
            Continent.SOUTH_AMERICA, 2,
            Continent.AUSTRALIA, 2,
            Continent.AFRICA, 3
    );
    private static final int MIN_REINFORCEMENT = 3;
    private static final int REINFORCEMENTDIVIDER = 3;

    /**
     * Determine if reinforcement phase has been initiated
     * if no, then distribute reinforcement armies
     * if yes, no nothing
     */
    public void startReinforcementPhase(
            final GameState gameState) {
        if (gameState.getCurrentPhase() == GamePhase.REINFORCEMENT) {
            return;
        }
        if (gameState.getCurrentPhase() != GamePhase.SETUP
                && gameState.getCurrentPhase() != GamePhase.FORTIFY) {
            throw new IllegalStateException(
                    "Reinforcement can only start after setup or fortification"
            );
        }

        Player currentPlayer = gameState.getCurrentPlayer();
        int reinforcements =
                calculateTotalReinforcements(currentPlayer, gameState);
        gameState.beginReinforcement(currentPlayer, reinforcements);
    }

    /**
     * Validates and performs placement of reinforcements, throws Illegal
     * Argument Exception is placement is invalid
     */
    public void placeReinforcements(
            final Player player,
            final Territory territory,
            final int armies,
            final GameState gameState
    ) {
        boolean result = canPlaceReinforcements(player,
                territory,
                armies,
                gameState
        );
        if (result) {
            List<Territory> territories = player.getControlledTerritories();
            int territoryIndex = territories.indexOf(territory);
            Territory trFound = territories.get(territoryIndex);
            int currentArmiesUnplaced = player.getRemainingArmiesToPlace();
            int newRemainingArmies = currentArmiesUnplaced - armies;
            int currentTerritoriesPlaced = trFound.getArmyCount();
            int newTerritoryArmy = armies + currentTerritoriesPlaced;
            trFound.setArmyCount(newTerritoryArmy);
            player.setRemainingArmiesToPlace(newRemainingArmies);
        } else {
            throw new IllegalArgumentException(
                    "Your army value or territory or "
                    + "game phase or player is not valid, "
                    + "please try again."
            );
        }

    }

    /**
     * Determines if placement is valid: must not exceed remaining armies and
     * territory is owned by player
     */
   public boolean canPlaceReinforcements(
            final Player player,
            final Territory territory,
            final int armies,
            final GameState gameState) {
        // get all territories owned by player
       if (gameState.getCurrentPhase() != GamePhase.REINFORCEMENT) {
           return false;
       }
        List<Territory> territories = player.getControlledTerritories();
        int territoryIndex = territories.indexOf(territory);
        if (!player.equals(gameState.getCurrentPlayer())) {
            return false;
        }
        // if the territory is not found (index is -1)
        if (territoryIndex == -1) {
            return false;
        }
        if (!player.equals(territory.getOwner())) {
            return false;
        }
        // if the armies we want to place is
        // greater than the remaining armies of the player
        if (player.getRemainingArmiesToPlace() < armies || armies <= 0) {
            return false;
        }
        return true;
    }

    /**
     * Calculates Continent Bonus: accumulates bonus for every continent a
     * player controls entirety
     */
    public int calculateContinentBonus(
            final Player player,
            final GameState gameState
    ) {
        int totalBonuses = 0;
        for (Continent continent : Continent.values()) {
            if (controlsContinent(player, continent, gameState)) {
                totalBonuses += CONTINENT_BONUSES.get(continent);
            }
        }
        return totalBonuses;
    }

    /**
     * Calculates the players total reinforcements
     * from both base and continental
     */
    public int calculateTotalReinforcements(
            final Player player,
            final GameState gameState) {
        return calculateBaseReinforcements(player, gameState)
                + calculateContinentBonus(player, gameState);
    }

    /**
     * Determines if a player controls territories of an entire continent
     */
    public boolean controlsContinent(
            final Player player,
            final Continent continent,
            final GameState gameState) {
        // get all controlled territories
        List<Territory> territories = player.getControlledTerritories();
        Set<String> controlledTerritoryNames = territories.stream()
                .filter(territory -> territory.getContinent() == continent)
                .filter(territory -> player.equals(territory.getOwner()))
                .map(Territory::getName)
                .collect(Collectors.toSet());
        // get all territories in the provided continent
        List<String> continentTerritories
                = TerritoryCatalog.TERRITORIES_BY_CONTINENT.get(continent);
        return controlledTerritoryNames.containsAll(continentTerritories);
    }

    /**
     * calculates reinforcements a player received based on current territories
     * owned
     */
    public int calculateBaseReinforcements(
            final Player player,
            final GameState gameState
    ) {
        // get controlled territories
        int ownerTerritories = player.getControlledTerritoryCount();
        // take the territories divide by 3,
        // minimally, we should get three troops
        int baseReinforcements = Math.max(
                MIN_REINFORCEMENT,
                ownerTerritories / REINFORCEMENTDIVIDER
        );
        return baseReinforcements;
    }

    /**
     * Determines if a player has completed reinforcement: no armies left
     */
    public boolean canCompleteReinforcementPhase(
            final GameState gameState) {
        return gameState.getCurrentPlayer().getRemainingArmiesToPlace() == 0;
    }

}

