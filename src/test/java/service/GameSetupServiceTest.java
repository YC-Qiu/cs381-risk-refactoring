package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import model.Continent;
import model.GameState;
import model.GamePhase;
import model.Player;
import model.SetupStage;
import model.Territory;

public class GameSetupServiceTest {

    @Test
    void TC1_ValidateMinimumSizeGame() {
        GameSetupService service = new GameSetupService();
        int playerCount = 2;
        assertDoesNotThrow(() -> service.validatePlayerCount(playerCount));
    }

    @Test
    void TC2_ValidateBelowMinimumSizeGame() {
        GameSetupService service = new GameSetupService();
        int playerCount = 1;
        assertThrows(IllegalArgumentException.class,
                () -> service.validatePlayerCount(playerCount));
    }

    @Test
    void TC3_ValidateMaximumSizeGame() {
        GameSetupService service = new GameSetupService();
        int playerCount = 6;
        assertDoesNotThrow(() -> service.validatePlayerCount(playerCount));
    }

    @Test
    void TC4_ValidateAboveMaximumSizeGame() {
        GameSetupService service = new GameSetupService();
        int playerCount = 7;
        assertThrows(IllegalArgumentException.class,
                () -> service.validatePlayerCount(playerCount));
    }

    @Test
    void TC5_ValidateINT_MAX() {
        GameSetupService service = new GameSetupService();
        int playerCount = Integer.MAX_VALUE;
        assertThrows(IllegalArgumentException.class,
                () -> service.validatePlayerCount(playerCount));
    }

    @Test
    void TC6_ValidateINT_MIN() {
        GameSetupService service = new GameSetupService();
        int playerCount = Integer.MIN_VALUE;
        assertThrows(IllegalArgumentException.class,
                () -> service.validatePlayerCount(playerCount));
    }

    @Test
    void TC7_ValidateInRangeOfValidGame() {
        GameSetupService service = new GameSetupService();
        int playerCount = 4;
        assertDoesNotThrow(() -> service.validatePlayerCount(playerCount));
    }

    @Test
    void TC1_CreatePlayersBasic() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(List.of("P1", "P2", "P3"));
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN,
                PlayerColor.YELLOW)
        );
        assertDoesNotThrow(() -> service.createPlayers(names, colors));
        List<Player> players = service.getPlayers();
        assertEquals(3, players.size());
        assertEquals("P1", players.get(0).getName());
        assertEquals("P2", players.get(1).getName());
        assertEquals("P3", players.get(2).getName());
        assertEquals(PlayerColor.BLUE, players.get(0).getColor());
        assertEquals(PlayerColor.GREEN, players.get(1).getColor());
        assertEquals(PlayerColor.YELLOW, players.get(2).getColor());
    }

    @Test
    void TC10_CreatePlayersReplacesExistingPlayersOnSecondCall() {
        GameSetupService service = new GameSetupService();
        service.createPlayers(
                List.of("Old1", "Old2", "Old3"),
                List.of(
                        PlayerColor.BLUE,
                        PlayerColor.GREEN,
                        PlayerColor.YELLOW
                )
        );

        service.createPlayers(
                List.of("New1", "New2"),
                List.of(PlayerColor.BLACK, PlayerColor.WHITE)
        );

        List<Player> players = service.getPlayers();
        assertEquals(2, players.size());
        assertEquals("New1", players.get(0).getName());
        assertEquals("New2", players.get(1).getName());
        assertEquals(PlayerColor.BLACK, players.get(0).getColor());
        assertEquals(PlayerColor.WHITE, players.get(1).getColor());
    }

    @Test
    void TC2_CreatePlayersUnequalListLengthSmallerNames() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(List.of("P1", "P2"));
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN,
                PlayerColor.YELLOW)
        );
        assertThrows(IllegalArgumentException.class,
                () -> service.createPlayers(names, colors));
    }

    @Test
    void TC3_CreatePlayersUnequalListLengthSmallerColors() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(List.of("P1", "P2", "P3"));
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN)
        );
        assertThrows(IllegalArgumentException.class,
                () -> service.createPlayers(names, colors));
    }

    @Test
    void TC4_CreatePlayersBothListsEmpty() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(List.of());
        List<PlayerColor> colors = new ArrayList<>(List.of());
        assertThrows(IllegalArgumentException.class,
                () -> service.createPlayers(names, colors));
    }

    @Test
    void TC5_CreatePlayersBothListsOversized() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(List.of(
                "P1",
                "P2",
                "P3",
                "P4",
                "P5",
                "P6",
                "P7")
        );
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN,
                PlayerColor.YELLOW,
                PlayerColor.BLACK,
                PlayerColor.GREEN,
                PlayerColor.RED,
                PlayerColor.GREEN
        ));
        assertThrows(IllegalArgumentException.class,
                () -> service.createPlayers(names, colors));
    }

    @Test
    void TC6_CreatePlayersBasicRepeatNames() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(List.of("P1", "P1", "P3"));
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN,
                PlayerColor.YELLOW)
        );
        assertThrows(IllegalArgumentException.class,
                () -> service.createPlayers(names, colors));
    }

    @Test
    void TC7_CreatePlayersBasicRepeatColors() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(List.of("P1", "P2", "P3"));
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.BLUE,
                PlayerColor.YELLOW)
        );
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.createPlayers(names, colors)
        );
        assertEquals(
                "Not all colors are unique. "
                        + "Expected 2 unique colors, but received 3.",
                exception.getMessage()
        );
    }

    @Test
    void TC8_CreatePlayersBasicMaxLen() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(List.of(
                "John",
                "Mike",
                "Tom",
                "rus",
                "321",
                "SAM!"
        ));
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN,
                PlayerColor.YELLOW,
                PlayerColor.RED,
                PlayerColor.BLACK,
                PlayerColor.WHITE
        ));
        assertDoesNotThrow(() -> service.createPlayers(names, colors));
        List<Player> players = service.getPlayers();
        assertEquals(6, players.size());
        assertEquals("John", players.get(0).getName());
        assertEquals("Mike", players.get(1).getName());
        assertEquals("Tom", players.get(2).getName());
        assertEquals("rus", players.get(3).getName());
        assertEquals("321", players.get(4).getName());
        assertEquals("SAM!", players.get(5).getName());
        assertEquals(PlayerColor.BLUE, players.get(0).getColor());
        assertEquals(PlayerColor.GREEN, players.get(1).getColor());
        assertEquals(PlayerColor.YELLOW, players.get(2).getColor());
        assertEquals(PlayerColor.RED, players.get(3).getColor());
        assertEquals(PlayerColor.BLACK, players.get(4).getColor());
        assertEquals(PlayerColor.WHITE, players.get(5).getColor());
    }

    @Test
    void TC9_CreatePlayersBasicMinLen() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(List.of("John", "Mike"));
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN));
        assertDoesNotThrow(() -> service.createPlayers(names, colors));
        List<Player> players = service.getPlayers();
        assertEquals(2, players.size());
        assertEquals("John", players.get(0).getName());
        assertEquals("Mike", players.get(1).getName());
        assertEquals(PlayerColor.BLUE, players.get(0).getColor());
        assertEquals(PlayerColor.GREEN, players.get(1).getColor());
    }

    @Test
    void TC1_ValidateUniqueColorsNoRepeats() {
        GameSetupService service = new GameSetupService();
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN)
        );
        assertDoesNotThrow(() -> service.validateUniqueColors(colors));
    }

    @Test
    void TC2_ValidateUniqueColorsRepeats() {
        GameSetupService service = new GameSetupService();
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.BLUE)
        );
        assertThrows(IllegalArgumentException.class,
                () -> service.validateUniqueColors(colors));
    }

    @Test
    void TC3_ValidateUniqueColorsEmpty() {
        GameSetupService service = new GameSetupService();
        List<PlayerColor> colors = new ArrayList<>(List.of());
        assertDoesNotThrow(() -> service.validateUniqueColors(colors));
    }

    @Test
    void TC4_ValidateUniqueColorsManyRepeats() {
        GameSetupService service = new GameSetupService();
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN,
                PlayerColor.YELLOW,
                PlayerColor.BLACK,
                PlayerColor.GREEN,
                PlayerColor.RED,
                PlayerColor.GREEN
        ));
        assertThrows(IllegalArgumentException.class,
                () -> service.validateUniqueColors(colors));
    }

    @Test
    void TC1_shouldInitializeTurnOrderAfterSetup() {
        GameSetupService service = new GameSetupService();
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN)
        );
        List<String> names = new ArrayList<>(List.of("John", "Mike"));
        GameState gameState = service.setupOrchestration(names, colors);
        assertDoesNotThrow(() -> gameState.getTurnOrder());
    }

    @Test
    void TC2_shouldSetCurrentPlayerToFirstPlayerInTurnOrder() {
        GameSetupService service = new GameSetupService();
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN)
        );
        List<String> names = new ArrayList<>(List.of("John", "Mike"));
        GameState gameState = service.setupOrchestration(names, colors);
        assertDoesNotThrow(() -> gameState.getCurrentPlayer());
        assertInstanceOf(Player.class, gameState.getCurrentPlayer());
    }

    @Test
    void TC3_shouldStartTerritorySelectionDuringSetup() {
        GameSetupService service = new GameSetupService();
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN)
        );
        List<String> names = new ArrayList<>(List.of("John", "Mike"));
        GameState gameState = service.setupOrchestration(names, colors);
        assertEquals(
                SetupStage.TERRITORY_SELECTION,
                gameState.getSetupStage()
        );
    }

    @Test
    void TC4_shouldReturnFullyInitializedGameState() {
        GameSetupService service = new GameSetupService();
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN)
        );
        List<String> names = new ArrayList<>(List.of("John", "Mike"));
        GameState gameState = service.setupOrchestration(names, colors);
        assertEquals(42, gameState.getTerritories().size());
        assertEquals(2, gameState.getPlayers().size());
        assertEquals(
                PlayerColor.BLUE,
                gameState.getPlayers().get(0).getColor()
        );
        assertEquals(
                PlayerColor.GREEN,
                gameState.getPlayers().get(1).getColor()
        );
        assertEquals("John", gameState.getPlayers().get(0).getName());
        assertEquals("Mike", gameState.getPlayers().get(1).getName());
        for (Territory territory : gameState.getTerritories()) {
            assertNull(territory.getOwner());
            assertEquals(0, territory.getArmyCount());
        }
    }

    @Test
    void TC1_Create_Game_Function_Requirements() {
        GameSetupService service = new GameSetupService();
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN)
        );
        List<String> names = new ArrayList<>(List.of("John", "Mike"));
        GameState gameState = service.createNewGame(names, colors);
        assertEquals(42, gameState.getTerritories().size());
        assertEquals(2, gameState.getPlayers().size());
        assertEquals(
                PlayerColor.BLUE,
                gameState.getPlayers().get(0).getColor()
        );
        assertEquals(
                PlayerColor.GREEN,
                gameState.getPlayers().get(1).getColor()
        );
        assertEquals("John", gameState.getPlayers().get(0).getName());
        assertEquals("Mike", gameState.getPlayers().get(1).getName());
    }

    @Test
    void calculateInitialArmyTotal_returns40ForTwoPlayers() {
        GameSetupService service = new GameSetupService();
        assertEquals(40, service.calculateInitialArmyTotal(2));
    }

    @Test
    void calculateInitialArmyTotal_returns35ForThreePlayers() {
        GameSetupService service = new GameSetupService();
        assertEquals(35, service.calculateInitialArmyTotal(3));
    }

    @Test
    void calculateInitialArmyTotal_returns30ForFourPlayers() {
        GameSetupService service = new GameSetupService();
        assertEquals(30, service.calculateInitialArmyTotal(4));
    }

    @Test
    void calculateInitialArmyTotal_returns25ForFivePlayers() {
        GameSetupService service = new GameSetupService();
        assertEquals(25, service.calculateInitialArmyTotal(5));
    }

    @Test
    void calculateInitialArmyTotal_returns20ForSixPlayers() {
        GameSetupService service = new GameSetupService();
        assertEquals(20, service.calculateInitialArmyTotal(6));
    }

    @Test
    void calculateInitialArmyTotal_rejectsPlayerCountBelowTwo() {
        GameSetupService service = new GameSetupService();
        assertThrows(IllegalArgumentException.class,
                () -> service.calculateInitialArmyTotal(1));
    }

    @Test
    void calculateInitialArmyTotal_rejectsPlayerCountAboveSix() {
        GameSetupService service = new GameSetupService();
        assertThrows(IllegalArgumentException.class,
                () -> service.calculateInitialArmyTotal(7));
    }

    @Test
    void initializeRemainingSetupArmies_subtractsOwnedTerritories() {
        GameSetupService service = new GameSetupService();
        Player firstPlayer = new Player(
                0, "P1", PlayerColor.BLUE, 0, new ArrayList<>());
        Player secondPlayer = new Player(
                1, "P2", PlayerColor.GREEN, 0, new ArrayList<>());
        firstPlayer.setControlledTerritories(
                new ArrayList<>(List.of(
                        new Territory(), new Territory(), new Territory())));
        secondPlayer.setControlledTerritories(
                new ArrayList<>(List.of(
                        new Territory(), new Territory())));
        GameState gameState = new GameState();
        gameState.setPlayers(List.of(firstPlayer, secondPlayer));

        service.initializeRemainingSetupArmies(gameState);

        assertEquals(37, firstPlayer.getRemainingArmiesToPlace());
        assertEquals(38, secondPlayer.getRemainingArmiesToPlace());
    }

    @Test
    void initializeRemainingSetupArmies_neverSetsNegativeArmyCount() {
        GameSetupService service = new GameSetupService();
        Player firstPlayer = new Player(
                0, "P1", PlayerColor.BLUE, 0, new ArrayList<>());
        Player secondPlayer = new Player(
                1, "P2", PlayerColor.GREEN, 0, new ArrayList<>());
        List<Territory> controlledTerritories = new ArrayList<>();
        for (int i = 0; i < 41; i++) {
            controlledTerritories.add(new Territory());
        }
        firstPlayer.setControlledTerritories(controlledTerritories);
        GameState gameState = new GameState();
        gameState.setPlayers(List.of(firstPlayer, secondPlayer));

        service.initializeRemainingSetupArmies(gameState);

        assertEquals(0, firstPlayer.getRemainingArmiesToPlace());
    }

    @Test
    void createNewGame_leavesSetupArmiesUntilTerritoryDraftCompletes() {
        GameSetupService service = new GameSetupService();
        List<String> names = List.of("P1", "P2", "P3");
        List<PlayerColor> colors = List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN,
                PlayerColor.YELLOW
        );

        GameState gameState = service.createNewGame(names, colors);

        for (Player player : gameState.getPlayers()) {
            assertEquals(0, player.getRemainingArmiesToPlace());
            assertEquals(0, player.getControlledTerritoryCount());
        }
    }

    @Test
    void initializeTurnOrder_containsEveryPlayerExactlyOnce() {
        GameSetupService service = new GameSetupService(new Random(1234));
        service.createPlayers(
                List.of("P1", "P2", "P3", "P4"),
                List.of(
                        PlayerColor.BLUE,
                        PlayerColor.GREEN,
                        PlayerColor.YELLOW,
                        PlayerColor.RED
                )
        );
        GameState gameState = new GameState();
        gameState.setPlayers(service.getPlayers());

        service.initializeTurnOrder(gameState);

        assertEquals(gameState.getPlayers().size(),
                gameState.getTurnOrder().size());
        assertEquals(gameState.getPlayers().size(),
                new HashSet<>(gameState.getTurnOrder()).size());
        assertEquals(new HashSet<>(gameState.getPlayers()),
                new HashSet<>(gameState.getTurnOrder()));
    }

    @Test
    void initializeTurnOrder_usesInjectedRandomOrder() {
        int seed = 9876;
        GameSetupService service = new GameSetupService(new Random(seed));
        service.createPlayers(
                List.of("P1", "P2", "P3", "P4"),
                List.of(
                        PlayerColor.BLUE,
                        PlayerColor.GREEN,
                        PlayerColor.YELLOW,
                        PlayerColor.RED
                )
        );
        GameState gameState = new GameState();
        gameState.setPlayers(service.getPlayers());
        List<Player> expectedOrder =
                new ArrayList<>(gameState.getPlayers());
        Collections.shuffle(expectedOrder, new Random(seed));

        service.initializeTurnOrder(gameState);

        assertEquals(expectedOrder, gameState.getTurnOrder());
    }

    @Test
    void initializeTurnOrder_keepsExistingTurnOrder() {
        GameSetupService service = new GameSetupService(new Random(1));
        GameState gameState = new GameState();
        Player first = new Player(0, "P1", PlayerColor.BLUE, 0,
                new ArrayList<>());
        Player second = new Player(1, "P2", PlayerColor.GREEN, 0,
                new ArrayList<>());
        Player third = new Player(2, "P3", PlayerColor.YELLOW, 0,
                new ArrayList<>());
        gameState.setPlayers(List.of(first, second, third));
        List<Player> existingTurnOrder = List.of(first, second, third);
        gameState.setTurnOrder(existingTurnOrder);

        service.initializeTurnOrder(gameState);

        assertEquals(existingTurnOrder, gameState.getTurnOrder());
    }

    @Test
    void initializeTerritoryDraft_createsFortyTwoUnownedTerritories() {
        GameSetupService service = new GameSetupService(new Random(1));
        GameState gameState = service.createNewGame(
                List.of("P1", "P2"),
                List.of(PlayerColor.BLUE, PlayerColor.GREEN)
        );

        assertEquals(42, gameState.getTerritories().size());
        for (Territory territory : gameState.getTerritories()) {
            assertNull(territory.getOwner());
            assertEquals(0, territory.getArmyCount());
        }
    }

    @Test
    void initializeTerritoryDraft_rejectsMissingTurnOrder() {
        GameSetupService service = new GameSetupService(new Random(1));
        GameState gameState = new GameState();

        assertThrows(IllegalStateException.class,
                () -> service.initializeTerritoryDraft(gameState));
    }

    @Test
    void initializeTerritoryDraft_selectsFirstPlayerInTurnOrder() {
        GameSetupService service = new GameSetupService(new Random(2));
        GameState gameState = service.createNewGame(
                List.of("P1", "P2", "P3"),
                List.of(
                        PlayerColor.BLUE,
                        PlayerColor.GREEN,
                        PlayerColor.YELLOW
                )
        );

        assertSame(
                gameState.getTurnOrder().get(0),
                gameState.getCurrentPlayer()
        );
    }

    @Test
    void initializeTerritoryDraft_setsTerritorySelectionStage() {
        GameSetupService service = new GameSetupService(new Random(3));
        GameState gameState = service.createNewGame(
                List.of("P1", "P2"),
                List.of(PlayerColor.BLUE, PlayerColor.GREEN)
        );

        assertEquals(
                SetupStage.TERRITORY_SELECTION,
                gameState.getSetupStage()
        );
    }

    @Test
    void canPlaceInitialArmies_returnsTrueForValidPlacement() {
        GameSetupService service = new GameSetupService(new Random(5));
        GameState gameState = new GameState();
        Player player = new Player(
                0,
                "P1",
                PlayerColor.BLUE,
                3,
                new ArrayList<>()
        );
        Territory territory = new Territory(
                "Alaska",
                player,
                0,
                Continent.NORTH_AMERICA
        );
        gameState.setPlayers(List.of(player));
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.SETUP);
        gameState.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);
        gameState.setTerritories(List.of(territory));

        assertTrue(service.canPlaceInitialArmies(gameState, player,
                territory, 2));
    }

    @Test
    void canPlaceInitialArmies_rejectsWrongPhase() {
        GameSetupService service = new GameSetupService(new Random(6));
        GameState gameState = new GameState();
        Player player = new Player(
                0,
                "P1",
                PlayerColor.BLUE,
                3,
                new ArrayList<>()
        );
        Territory territory = new Territory(
                "Alaska",
                player,
                0,
                Continent.NORTH_AMERICA
        );
        gameState.setPlayers(List.of(player));
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.ATTACK);
        gameState.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);
        gameState.setTerritories(List.of(territory));

        assertFalse(service.canPlaceInitialArmies(gameState, player,
                territory, 2));
    }

    @Test
    void canPlaceInitialArmies_rejectsWrongSetupStage() {
        GameSetupService service = new GameSetupService(new Random(7));
        GameState gameState = new GameState();
        Player player = new Player(
                0,
                "P1",
                PlayerColor.BLUE,
                3,
                new ArrayList<>()
        );
        Territory territory = new Territory(
                "Alaska",
                player,
                0,
                Continent.NORTH_AMERICA
        );
        gameState.setPlayers(List.of(player));
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.SETUP);
        gameState.setSetupStage(SetupStage.TERRITORY_SELECTION);
        gameState.setTerritories(List.of(territory));

        assertFalse(service.canPlaceInitialArmies(gameState, player,
                territory, 2));
    }

    @Test
    void canPlaceInitialArmies_rejectsTerritoryMissingFromGameState() {
        GameSetupService service = new GameSetupService(new Random(8));
        GameState gameState = new GameState();
        Player player = new Player(
                0,
                "P1",
                PlayerColor.BLUE,
                3,
                new ArrayList<>()
        );
        Territory territory = new Territory(
                "Alaska",
                player,
                0,
                Continent.NORTH_AMERICA
        );
        gameState.setPlayers(List.of(player));
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.SETUP);
        gameState.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);
        gameState.setTerritories(new ArrayList<>());

        assertFalse(service.canPlaceInitialArmies(gameState, player,
                territory, 2));
    }

    @Test
    void TC1_UniqueNameTooLong() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(
                List.of("Player01LongName", "P2", "P3"));
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN,
                PlayerColor.YELLOW)
        );
        assertThrows(IllegalArgumentException.class,
                () -> service.createPlayers(names, colors));
    }

    @Test
    void TC2_UniqueNameMaxLen() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(
                List.of("Player01MaxName", "P2", "P3"));
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN,
                PlayerColor.YELLOW)
        );
        assertDoesNotThrow(() -> service.createPlayers(names, colors));
        List<Player> players = service.getPlayers();
        assertEquals(3, players.size());
        assertEquals("Player01MaxName", players.get(0).getName());
        assertEquals("P2", players.get(1).getName());
        assertEquals("P3", players.get(2).getName());
        assertEquals(PlayerColor.BLUE, players.get(0).getColor());
        assertEquals(PlayerColor.GREEN, players.get(1).getColor());
        assertEquals(PlayerColor.YELLOW, players.get(2).getColor());
    }

    @Test
    void TC1_multipleOtherwiseValidRepeatedNames() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(List.of("Repeat", "Repeat", "P3"));
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN,
                PlayerColor.YELLOW)
        );
        assertThrows(IllegalArgumentException.class,
                () -> service.createPlayers(names, colors));
    }

    @Test
    void TC2_multipleOtherwiseValidNoRepeatedNames() {
        GameSetupService service = new GameSetupService();
        List<String> names = new ArrayList<>(
                List.of("Unique1", "Different2", "And3"));
        List<PlayerColor> colors = new ArrayList<>(List.of(
                PlayerColor.BLUE,
                PlayerColor.GREEN,
                PlayerColor.YELLOW)
        );
        assertDoesNotThrow(() -> service.createPlayers(names, colors));
        List<Player> players = service.getPlayers();
        assertEquals(3, players.size());
        assertEquals("Unique1", players.get(0).getName());
        assertEquals("Different2", players.get(1).getName());
        assertEquals("And3", players.get(2).getName());
        assertEquals(PlayerColor.BLUE, players.get(0).getColor());
        assertEquals(PlayerColor.GREEN, players.get(1).getColor());
        assertEquals(PlayerColor.YELLOW, players.get(2).getColor());
    }

    @Test
    void initializeTerritoryDraft_setsGamePhaseToSetup() {
        GameSetupService service = new GameSetupService(new Random(4));
        GameState gameState = new GameState();
        Player first = new Player(0, "P1", PlayerColor.BLUE, 0,
                new ArrayList<>());
        Player second = new Player(1, "P2", PlayerColor.GREEN, 0,
                new ArrayList<>());
        gameState.setPlayers(List.of(first, second));
        gameState.setTurnOrder(List.of(first, second));
        gameState.setCurrentPhase(GamePhase.ATTACK);

        service.initializeTerritoryDraft(gameState);

        assertEquals(GamePhase.SETUP, gameState.getCurrentPhase());
        assertEquals(
                SetupStage.TERRITORY_SELECTION,
                gameState.getSetupStage()
        );
    }

    @Test
    void completeSetup_rejectsWhenNoActivePlayerIsInTurnOrder() {
        GameSetupService service = new GameSetupService();
        GameState gameState = new GameState();
        Player player = new Player(
                0,
                "P1",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );
        gameState.setPlayers(List.of(player));
        gameState.setTurnOrder(List.of(player));
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.SETUP);
        gameState.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);

        assertThrows(IllegalStateException.class,
                () -> service.completeSetup(gameState),
                "Setup requires an active player in the turn order");
    }

    @Test
    void completeSetup_rejectsWrongGamePhase() {
        GameSetupService service = new GameSetupService();
        GameState gameState = new GameState();
        Player player = new Player(
                0,
                "P1",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );
        gameState.setPlayers(List.of(player));
        gameState.setActivePlayers(List.of(player));
        gameState.setTurnOrder(List.of(player));
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.ATTACK);
        gameState.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);

        assertThrows(IllegalStateException.class,
                () -> service.completeSetup(gameState));
    }

    @Test
    void completeSetup_rejectsWrongSetupStage() {
        GameSetupService service = new GameSetupService();
        GameState gameState = new GameState();
        Player player = new Player(
                0,
                "P1",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );
        gameState.setPlayers(List.of(player));
        gameState.setActivePlayers(List.of(player));
        gameState.setTurnOrder(List.of(player));
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.SETUP);
        gameState.setSetupStage(SetupStage.TERRITORY_SELECTION);

        assertThrows(IllegalStateException.class,
                () -> service.completeSetup(gameState));
    }

    @Test
    void completeSetup_completesWhenSetupIsReady() {
        GameSetupService service = new GameSetupService();
        GameState gameState = new GameState();
        Player player = new Player(
                0,
                "P1",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );
        player.setRemainingArmiesToPlace(0);
        gameState.setPlayers(List.of(player));
        gameState.setActivePlayers(List.of(player));
        gameState.setTurnOrder(List.of(player));
        gameState.setCurrentPlayer(player);
        gameState.setCurrentPhase(GamePhase.SETUP);
        gameState.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);

        service.completeSetup(gameState);

        assertEquals(GamePhase.REINFORCEMENT, gameState.getCurrentPhase());
        assertEquals(SetupStage.COMPLETE, gameState.getSetupStage());
        assertSame(player, gameState.getCurrentPlayer());
    }

    @Test
    void findNextSetupPlayer_rejectsCurrentPlayerMissingFromTurnOrder() {
        GameSetupService service = new GameSetupService();
        GameState gameState = new GameState();
        Player first = new Player(0, "P1", PlayerColor.BLUE, 0,
                new ArrayList<>());
        Player second = new Player(1, "P2", PlayerColor.GREEN, 0,
                new ArrayList<>());
        Player outsider = new Player(2, "P3", PlayerColor.YELLOW, 0,
                new ArrayList<>());
        gameState.setTurnOrder(List.of(first, second));
        gameState.setCurrentPlayer(outsider);

        assertThrows(IllegalStateException.class,
                () -> service.findNextSetupPlayer(gameState),
                "Current player must be in the setup turn order");
    }

    @Test
    void findNextSetupPlayer_wrapsBackToCurrentPlayerWhenOnlyOneHasArmies() {
        GameSetupService service = new GameSetupService();
        GameState gameState = new GameState();
        Player first = new Player(0, "P1", PlayerColor.BLUE, 1,
                new ArrayList<>());
        Player second = new Player(1, "P2", PlayerColor.GREEN, 0,
                new ArrayList<>());
        Player third = new Player(2, "P3", PlayerColor.YELLOW, 0,
                new ArrayList<>());
        gameState.setTurnOrder(List.of(first, second, third));
        gameState.setCurrentPlayer(first);

        assertSame(first, service.findNextSetupPlayer(gameState));
    }

}

