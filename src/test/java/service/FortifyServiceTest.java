package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.GamePhase;
import model.GameState;
import model.Player;
import model.Territory;

public final class FortifyServiceTest {

    private TerritoryAdjacencyService adjacencyService;
    private FortifyService fortifyService;
    private GameState gameState;
    private List<Territory> territories;
    private Player playerOne;
    private Player playerTwo;
    private Player playerThree;

    @BeforeEach
    void setUp() {
        adjacencyService = new TerritoryAdjacencyService();
        territories = adjacencyService.createAllTerritories();
        adjacencyService.initializeTerritoryAdjacency(territories);
        fortifyService = new FortifyService(adjacencyService);

        playerOne = createPlayer(1, "One", PlayerColor.RED);
        playerTwo = createPlayer(2, "Two", PlayerColor.BLUE);
        playerThree = createPlayer(3, "Three", PlayerColor.GREEN);
        List<Player> players = Arrays.asList(
                playerOne,
                playerTwo,
                playerThree
        );

        gameState = new GameState();
        gameState.setPlayers(players);
        gameState.setTurnOrder(players);
        gameState.setActivePlayers(players);
        gameState.setCurrentPlayer(playerOne);
        gameState.setCurrentPhase(GamePhase.FORTIFY);
        gameState.setTerritories(territories);
    }

    @Test
    void defaultConstructor_instantiatesSuccessfully() {
        FortifyService defaultFortifyService = new FortifyService();

        assertTrue(defaultFortifyService != null);
    }

    @Test
    void canFortify_acceptsConnectedOwnedPath() {
        Territory source = own("Western United States", playerOne, 5);
        own("Ontario", playerOne, 1);
        Territory destination = own("Quebec", playerOne, 1);

        assertTrue(fortifyService.canFortify(
                gameState,
                playerOne,
                source,
                destination,
                2
        ));
    }

    @Test
    void canFortify_rejectsDisconnectedOwnedTerritories() {
        Territory source = own("Alaska", playerOne, 5);
        Territory destination = own("Brazil", playerOne, 1);

        assertFalse(fortifyService.canFortify(
                gameState,
                playerOne,
                source,
                destination,
                2
        ));
    }

    @Test
    void canFortify_rejectsPathBlockedByEnemy() {
        Territory source = own("Venezuela", playerOne, 5);
        own("Peru", playerTwo, 1);
        Territory destination = own("Argentina", playerOne, 1);

        assertFalse(fortifyService.canFortify(
                gameState,
                playerOne,
                source,
                destination,
                2
        ));
    }

    @Test
    void canFortify_rejectsEnemySource() {
        Territory source = own("Western United States", playerTwo, 5);
        Territory destination = own(
                "Eastern United States",
                playerOne,
                1
        );

        assertFalse(fortifyService.canFortify(
                gameState,
                playerOne,
                source,
                destination,
                2
        ));
    }

    @Test
    void canFortify_rejectsEnemyDestination() {
        Territory source = own("Western United States", playerOne, 5);
        Territory destination = own(
                "Eastern United States",
                playerTwo,
                1
        );

        assertFalse(fortifyService.canFortify(
                gameState,
                playerOne,
                source,
                destination,
                2
        ));
    }

    @Test
    void canFortify_rejectsZeroArmies() {
        Territory source = own("Western United States", playerOne, 5);
        Territory destination = own(
                "Eastern United States",
                playerOne,
                1
        );

        assertFalse(fortifyService.canFortify(
                gameState,
                playerOne,
                source,
                destination,
                0
        ));
    }

    @Test
    void canFortify_rejectsNegativeArmies() {
        Territory source = own("Western United States", playerOne, 5);
        Territory destination = own(
                "Eastern United States",
                playerOne,
                1
        );

        assertFalse(fortifyService.canFortify(
                gameState,
                playerOne,
                source,
                destination,
                -1
        ));
    }

    @Test
    void canFortify_rejectsMoveLeavingSourceEmpty() {
        Territory source = own("Western United States", playerOne, 2);
        Territory destination = own(
                "Eastern United States",
                playerOne,
                1
        );

        assertFalse(fortifyService.canFortify(
                gameState,
                playerOne,
                source,
                destination,
                2
        ));
    }

    @Test
    void canFortify_rejectsSameSourceAndDestinationTerritory() {
        Territory territory = own("Western United States", playerOne, 5);

        assertFalse(fortifyService.canFortify(
                gameState,
                playerOne,
                territory,
                territory,
                2
        ));
    }

    @Test
    void canFortify_rejectsWrongPhase() {
        Territory source = own("Western United States", playerOne, 5);
        Territory destination = own("Eastern United States", playerOne, 1);
        gameState.setCurrentPhase(GamePhase.ATTACK);

        assertFalse(fortifyService.canFortify(
                gameState,
                playerOne,
                source,
                destination,
                2
        ));
    }

    @Test
    void fortify_rejectsWrongPhase() {
        Territory source = own("Western United States", playerOne, 5);
        Territory destination = own(
                "Eastern United States",
                playerOne,
                1
        );
        gameState.setCurrentPhase(GamePhase.ATTACK);

        assertThrows(
                IllegalStateException.class,
                () -> fortifyService.fortify(
                        gameState,
                        playerOne,
                        source,
                        destination,
                        2
                )
        );
        assertEquals(5, source.getArmyCount());
        assertEquals(1, destination.getArmyCount());
    }

    @Test
    void fortify_rejectsNonCurrentPlayer() {
        Territory source = own("Western United States", playerTwo, 5);
        Territory destination = own(
                "Eastern United States",
                playerTwo,
                1
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> fortifyService.fortify(
                        gameState,
                        playerTwo,
                        source,
                        destination,
                        2
                )
        );
        assertEquals(5, source.getArmyCount());
        assertEquals(1, destination.getArmyCount());
    }

    @Test
    void fortify_movesArmiesAfterValidation() {
        Territory source = own("Western United States", playerOne, 5);
        Territory destination = own(
                "Eastern United States",
                playerOne,
                1
        );

        fortifyService.fortify(
                gameState,
                playerOne,
                source,
                destination,
                2
        );

        assertEquals(3, source.getArmyCount());
        assertEquals(3, destination.getArmyCount());
        assertSame(playerOne, gameState.getCurrentPlayer());
        assertEquals(GamePhase.FORTIFY, gameState.getCurrentPhase());
    }

    @Test
    void fortify_allowsMultipleMovesBeforePhaseCompletion() {
        Territory source = own("Western United States", playerOne, 5);
        Territory destination = own(
                "Eastern United States",
                playerOne,
                1
        );

        fortifyService.fortify(
                gameState,
                playerOne,
                source,
                destination,
                2
        );

        fortifyService.fortify(
                gameState,
                playerOne,
                destination,
                source,
                1
        );

        assertEquals(4, source.getArmyCount());
        assertEquals(2, destination.getArmyCount());
        assertSame(playerOne, gameState.getCurrentPlayer());
        assertEquals(GamePhase.FORTIFY, gameState.getCurrentPhase());
    }

    @Test
    void skipFortification_endsTurnWithoutMovingArmies() {
        Territory source = own("Western United States", playerOne, 5);
        Territory destination = own(
                "Eastern United States",
                playerOne,
                1
        );

        fortifyService.skipFortification(gameState);

        assertEquals(5, source.getArmyCount());
        assertEquals(1, destination.getArmyCount());
        assertSame(playerTwo, gameState.getCurrentPlayer());
        assertEquals(GamePhase.REINFORCEMENT, gameState.getCurrentPhase());
    }

    @Test
    void skipFortification_skipsEliminatedPlayer() {
        gameState.setActivePlayers(Arrays.asList(playerOne, playerThree));

        fortifyService.skipFortification(gameState);

        assertSame(playerThree, gameState.getCurrentPlayer());
        assertEquals(GamePhase.REINFORCEMENT, gameState.getCurrentPhase());
    }

    private Player createPlayer(
            final int id,
            final String name,
            final PlayerColor color
    ) {
        return new Player(id, name, color, 0, new ArrayList<>());
    }

    private Territory own(
            final String territoryName,
            final Player owner,
            final int armyCount
    ) {
        Territory territory = adjacencyService.findByName(
                territories,
                territoryName
        );
        territory.setOwner(owner);
        territory.setArmyCount(armyCount);
        owner.addControlledTerritory(territory);
        return territory;
    }
}

