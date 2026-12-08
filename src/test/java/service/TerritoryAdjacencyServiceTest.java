package service;

import java.util.ArrayList;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import domain.GameConstants;
import domain.TerritoryAdjacencyCatalog;
import model.Continent;
import model.GameState;
import model.Player;
import model.Territory;

public class TerritoryAdjacencyServiceTest {

    @Test
    void areAdjacent_returnsTrueForKnownAdjacentTerritories() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        Territory alaska = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        Territory alberta = new Territory(
                "Alberta",
                null,
                0,
                Continent.NORTH_AMERICA
        );

        assertTrue(service.areAdjacent(alaska, alberta));
    }

    @Test
    void areAdjacent_isBidirectionalForKnownNeighborPair() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        Territory alaska = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        Territory alberta = new Territory(
                "Alberta",
                null,
                0,
                Continent.NORTH_AMERICA
        );

        assertTrue(service.areAdjacent(alaska, alberta));
        assertTrue(service.areAdjacent(alberta, alaska));
    }

    @Test
    void areAdjacent_returnsFalseForNonAdjacentTerritories() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        Territory alaska = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        Territory brazil = new Territory(
                "Brazil",
                null,
                0,
                Continent.SOUTH_AMERICA
        );

        assertFalse(service.areAdjacent(alaska, brazil));
    }

    @Test
    void areAdjacent_returnsFalseIfComparingSameTerritory() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        Territory alaska = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );

        assertFalse(service.areAdjacent(alaska, alaska));
    }

    @Test
    void initializeTerritoryAdjacency_DuplicateTerritoryName_throwsException() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        Territory alaskaOne = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        Territory alaskaTwo = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );

        assertThrows(IllegalArgumentException.class,
                () -> service.initializeTerritoryAdjacency(List.of(
                        alaskaOne,
                        alaskaTwo
                )));
    }

    @Test
    void initializeTerritoryAdjacency_clearsPreviousMappings()
            throws Exception {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        List<Territory> allTerritories = service.createAllTerritories();
        service.initializeTerritoryAdjacency(allTerritories);

        Territory alaska = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        Territory alberta = new Territory(
                "Alberta",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        service.initializeTerritoryAdjacency(List.of(alaska, alberta));

        Field field = TerritoryAdjacencyService.class.getDeclaredField(
                "territoryByName"
        );
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Map<String, Territory> territoryByName =
                (java.util.Map<String, Territory>) field.get(service);

        assertEquals(2, territoryByName.size());
        assertTrue(territoryByName.containsKey("Alaska"));
        assertTrue(territoryByName.containsKey("Alberta"));
    }

    @Test
    void areConnectedThroughOwnedTerritories_skipsDuplicateQueuedTerritories() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        List<Territory> territories = service.createAllTerritories();
        service.initializeTerritoryAdjacency(territories);
        GameState gameState = new GameState();
        List<Territory> controlledTerritories = new ArrayList<>();
        Player player = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories
        );

        Territory source = service.findByName(
                territories,
                "Western United States"
        );
        Territory alberta = service.findByName(
                territories, "Alberta");
        Territory ontario = service.findByName(territories,
                "Ontario"
        );
        Territory destination = service.findByName(
                territories,
                "Quebec"
        );

        source.setOwner(player);
        alberta.setOwner(player);
        ontario.setOwner(player);
        destination.setOwner(player);
        controlledTerritories.add(source);
        controlledTerritories.add(alberta);
        controlledTerritories.add(ontario);
        controlledTerritories.add(destination);
        player.setControlledTerritories(controlledTerritories);

        assertTrue(service.areConnectedThroughOwnedTerritories(
                player,
                source,
                destination,
                gameState
        ));
    }

    @Test
    void connectedThroughOwnedTerritories_returnsFalseIfNoOwnedPathExists() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        List<Territory> territories = service.createAllTerritories();
        service.initializeTerritoryAdjacency(territories);
        GameState gameState = new GameState();
        List<Territory> controlledTerritories = new ArrayList<>();
        Player player = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories
        );

        Territory source = service.findByName(territories, "Alaska");
        Territory ownedNeighbor = service.findByName(territories, "Alberta");
        Territory destination = service.findByName(territories, "Brazil");

        source.setOwner(player);
        ownedNeighbor.setOwner(player);
        destination.setOwner(player);
        controlledTerritories.add(source);
        controlledTerritories.add(ownedNeighbor);
        controlledTerritories.add(destination);
        player.setControlledTerritories(controlledTerritories);

        assertFalse(service.areConnectedThroughOwnedTerritories(
                player,
                source,
                destination,
                gameState
        ));
    }

    @Test
    void connectedThroughOwnedTerritories_returnsFalseWhenSourceIsUnowned() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        GameState gameState = new GameState();
        List<Territory> controlledTerritories = new ArrayList<>();
        Player player = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories
        );
        List<Territory> otherControlledTerritories = new ArrayList<>();
        Player otherPlayer = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                otherControlledTerritories
        );

        Territory source = new Territory(
                "Alaska",
                otherPlayer,
                0,
                Continent.NORTH_AMERICA
        );
        Territory destination = new Territory(
                "Brazil",
                player,
                0,
                Continent.SOUTH_AMERICA
        );

        otherControlledTerritories.add(source);
        controlledTerritories.add(destination);
        player.setControlledTerritories(controlledTerritories);
        otherPlayer.setControlledTerritories(otherControlledTerritories);

        assertFalse(service.areConnectedThroughOwnedTerritories(
                player,
                source,
                destination,
                gameState
        ));
    }

    @Test
    void connectedThroughOwnedTerritories_returnsFalseIfDestinationIsUnowned() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        GameState gameState = new GameState();
        List<Territory> controlledTerritories = new ArrayList<>();
        Player player = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories
        );
        List<Territory> otherControlledTerritories = new ArrayList<>();
        Player otherPlayer = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                otherControlledTerritories
        );

        Territory source = new Territory(
                "Alaska",
                player,
                0,
                Continent.NORTH_AMERICA
        );
        Territory destination = new Territory(
                "Brazil",
                otherPlayer,
                0,
                Continent.SOUTH_AMERICA
        );

        controlledTerritories.add(source);
        player.setControlledTerritories(controlledTerritories);
        otherControlledTerritories.add(destination);
        otherPlayer.setControlledTerritories(otherControlledTerritories);

        assertFalse(service.areConnectedThroughOwnedTerritories(
                player,
                source,
                destination,
                gameState
        ));
    }

    @Test
    void getAdjacentTerritories_returnsInitializedNeighborsOnly() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        Territory alaska = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        Territory northwestTerritory = new Territory(
                "Northwest Territory",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        Territory alberta = new Territory(
                "Alberta",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        Territory kamchatka = new Territory(
                "Kamchatka",
                null,
                0,
                Continent.ASIA
        );

        service.initializeTerritoryAdjacency(List.of(
                alaska,
                northwestTerritory,
                alberta,
                kamchatka)
        );

        List<Territory> adjacent = service.getAdjacentTerritories(alaska);
        assertEquals(3, adjacent.size());
        assertTrue(adjacent.contains(northwestTerritory));
        assertTrue(adjacent.contains(alberta));
        assertTrue(adjacent.contains(kamchatka));
    }

    @Test
    void getAdjacentTerritories_doesNotContainDuplicateEntries() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        List<Territory> allTerritories = service.createAllTerritories();
        service.initializeTerritoryAdjacency(allTerritories);

        Territory ontario = service.findByName(allTerritories, "Ontario");
        List<Territory> adjacent = service.getAdjacentTerritories(ontario);
        Set<Territory> unique = new HashSet<>(adjacent);

        assertEquals(unique.size(), adjacent.size());
    }

    @Test
    void getAdjacentTerritories_hasAdjacencyDefinedForAllFortyTwoTerritories() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        List<Territory> allTerritories = service.createAllTerritories();
        service.initializeTerritoryAdjacency(allTerritories);

        assertEquals(GameConstants.TOTAL_TERRITORIES, allTerritories.size());
        for (Territory territory : allTerritories) {
            List<Territory> adjacent =
            service.getAdjacentTerritories(territory);
            List<String> expectedNames =
            TerritoryAdjacencyCatalog.ADJACENT_MAP.get(territory.getName());

            assertTrue(expectedNames != null && !expectedNames.isEmpty());
            assertEquals(expectedNames.size(), adjacent.size());
        }
    }

    @Test
    void createAllTerritories_assignsContinentFromTerritoryCatalog() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        List<Territory> allTerritories = service.createAllTerritories();

        assertEquals(
                Continent.NORTH_AMERICA,
                service.findByName(allTerritories, "Alaska").getContinent()
        );
        assertEquals(
                Continent.SOUTH_AMERICA,
                service.findByName(allTerritories, "Brazil").getContinent()
        );
        assertEquals(
                Continent.EUROPE,
                service.findByName(allTerritories, "Ukraine").getContinent()
        );
        assertEquals(
                Continent.AFRICA,
                service.findByName(allTerritories, "Egypt").getContinent()
        );
        assertEquals(
                Continent.ASIA,
                service.findByName(allTerritories, "India").getContinent()
        );
        assertEquals(
                Continent.AUSTRALIA,
                service.findByName(allTerritories, "Indonesia").getContinent()
        );
    }

    @Test
    void createAllTerritories_returnsAll42UniqueTerritories() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        List<Territory> allTerritories = service.createAllTerritories();
        Set<String> names = new HashSet<>();

        for (Territory territory : allTerritories) {
            names.add(territory.getName());
        }

        assertEquals(GameConstants.TOTAL_TERRITORIES, allTerritories.size());
        assertEquals(GameConstants.TOTAL_TERRITORIES, names.size());
    }

    @Test
    void findByName_returnsMatchingTerritory() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        List<Territory> allTerritories = service.createAllTerritories();

        Territory result = service.findByName(allTerritories, "Alaska");

        assertEquals("Alaska", result.getName());
        assertEquals(Continent.NORTH_AMERICA, result.getContinent());
    }

    @Test
    void findByName_withMissingName_throwsException() {
        TerritoryAdjacencyService service = new TerritoryAdjacencyService();
        List<Territory> allTerritories = service.createAllTerritories();

        assertThrows(IllegalArgumentException.class,
                () -> service.findByName(allTerritories, "Atlantis"));
    }

}

