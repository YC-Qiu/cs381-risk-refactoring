package service;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import domain.GameConstants;
import model.BattleResult;
import model.Continent;
import model.GameState;
import model.Player;
import model.SetupStage;
import model.Territory;

public class TerritoryAssignmentServiceTest {

    // TerritoryService tests
    @Test
    public void territoryService_privateConstructor_isCovered()
            throws Exception {
        Constructor<TerritoryService> constructor =
                TerritoryService.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        TerritoryService instance = constructor.newInstance();
        assertNotNull(instance);
    }

    @Test
    public void findTerritoryByName_returnsTerritory_whenExists() {
        GameState state = new GameState();
        Territory t = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        state.setTerritories(List.of(t));

        Territory found = TerritoryService.findTerritoryByName(state, "Alaska");
        assertSame(t, found);
    }

    @Test
    public void findTerritoryByName_throws_whenNotFound() {
        GameState state = new GameState();
        Territory t = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        state.setTerritories(List.of(t));

        assertThrows(
                IllegalArgumentException.class,
                () -> TerritoryService.findTerritoryByName(state, "Nowhere")
        );
    }

    @Test
    public void playerOwnsTerritory_trueWhenOwnerIdsMatch() {
        GameState state = new GameState();
        Player p = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                5,
                new ArrayList<>()
        );
        Territory t = new Territory(
                "Alaska",
                p,
                0,
                Continent.NORTH_AMERICA
        );
        state.setTerritories(List.of(t));

        assertTrue(TerritoryService.playerOwnsTerritory(p, state, "Alaska"));
    }

    @Test
    public void playerOwnsTerritory_falseWhenOwnerNull() {
        GameState state = new GameState();
        // Player p = new Player(1, "Alice", PlayerColor.RED,
        //         5, new ArrayList<>());
        Territory t = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        state.setTerritories(List.of(t));

        assertFalse(
                TerritoryService.playerOwnsTerritory(null, state, "Alaska")
        );
    }

    @Test
    public void playerOwnsTerritory_falseWhenDifferentPlayer() {
        GameState state = new GameState();
        Player owner = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                3,
                new ArrayList<>()
        );
        Player p = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                5,
                new ArrayList<>()
        );
        Territory t = new Territory(
                "Alaska",
                owner,
                0,
                Continent.NORTH_AMERICA
        );
        state.setTerritories(List.of(t));

        assertFalse(TerritoryService.playerOwnsTerritory(p, state, "Alaska"));
    }

    // TerritoryAssignmentService - assignArmyToTerritory tests
    @Test
    public void assignArmyToTerritory_successfullyAddsArmiesAndDeductsPlayer() {
        GameState state = new GameState();
        Player player = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                5,
                new ArrayList<>()
        );
        Territory t = new Territory(
                "Alaska",
                player,
                2,
                Continent.NORTH_AMERICA
        );
        state.setTerritories(List.of(t));

        TerritoryAssignmentService.assignArmyToTerritory(
                state,
                player,
                "Alaska",
                3
        );

        assertEquals(5, t.getArmyCount());
        assertEquals(2, player.getRemainingArmiesToPlace());
    }

    @Test
    public void assignArmyToTerritory_allowsExactArmyBoundary() {
        GameState state = new GameState();
        Player player = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                3,
                new ArrayList<>()
        );
        Territory t = new Territory(
                "Alaska",
                player,
                0,
                Continent.NORTH_AMERICA
        );
        state.setTerritories(List.of(t));

        TerritoryAssignmentService.assignArmyToTerritory(
                state,
                player,
                "Alaska",
                3
        );

        assertEquals(3, t.getArmyCount());
        assertEquals(0, player.getRemainingArmiesToPlace());
    }

    @Test
    public void assignArmyToTerritory_throwsWhenNotEnoughArmies() {
        GameState state = new GameState();
        Player player = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                2,
                new ArrayList<>()
        );
        Territory t = new Territory(
                "Alaska",
                player,
                0,
                Continent.NORTH_AMERICA
        );
        state.setTerritories(List.of(t));

        assertThrows(IllegalArgumentException.class,
                () -> TerritoryAssignmentService.assignArmyToTerritory(
                        state,
                        player,
                        "Alaska",
                        3
                )
        );
    }

    @Test
    public void assignArmyToTerritory_throwsWhenPlayerDoesNotOwn() {
        GameState state = new GameState();
        Player owner = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                5,
                new ArrayList<>()
        );
        Player player = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                5,
                new ArrayList<>()
        );
        Territory t = new Territory(
                "Alaska",
                owner,
                0,
                Continent.NORTH_AMERICA
        );
        state.setTerritories(List.of(t));

        assertThrows(IllegalArgumentException.class,
                () -> TerritoryAssignmentService.assignArmyToTerritory(
                        state,
                        player,
                        "Alaska",
                        1
                )
        );
    }

    // TerritoryAssignmentService - assignTerritoryToPlayer tests
    @Test
    public void assignTerritoryToPlayer_setsOwnerCorrectly() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        Player player = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                5,
                new ArrayList<>()
        );
        Territory territory = new Territory(
                "Alaska",
                null,
                0,
                Continent.NORTH_AMERICA
        );

        service.assignTerritoryToPlayer(territory, player);

        assertSame(player, territory.getOwner());
    }

    // assignTerritories() tests
    @Test
    public void assignTerritories_distributes42TerritoriesToPlayers() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        Player p1 = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                20,
                new ArrayList<>()
        );
        Player p2 = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                20,
                new ArrayList<>()
        );
        Player p3 = new Player(
                3,
                "Charlie",
                PlayerColor.GREEN,
                20,
                new ArrayList<>()
        );
        Player p4 = new Player(
                4,
                "David",
                PlayerColor.YELLOW,
                20,
                new ArrayList<>()
        );
        state.setPlayers(List.of(p1, p2, p3, p4));

        service.assignTerritories(state);

        // Verify 42 territories are assigned
        assertEquals(
                GameConstants.TOTAL_TERRITORIES,
                state.getTerritories().size()
        );

        // Verify all territories have exactly 1 army
        for (Territory t : state.getTerritories()) {
            assertEquals(
                    1,
                    t.getArmyCount(),
                    "Territory " + t.getName() + " should have 1 army"
            );
        }
    }

    @Test
    public void assignTerritories_noDuplicateTerritories() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        Player p1 = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                20,
                new ArrayList<>()
        );
        Player p2 = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                20,
                new ArrayList<>()
        );
        state.setPlayers(List.of(p1, p2));

        service.assignTerritories(state);

        // Verify no duplicate territory names
        Set<String> territoryNames = new HashSet<>();
        for (Territory t : state.getTerritories()) {
            assertFalse(
                    territoryNames.contains(t.getName()),
                    "Territory " + t.getName() + " is assigned multiple times"
            );
            territoryNames.add(t.getName());
        }
        assertEquals(
                GameConstants.TOTAL_TERRITORIES,
                territoryNames.size(),
                "Should have exactly the expected number of unique territories"
        );
    }

    @Test
    public void assignTerritories_noPlayerHasSameTerritory() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        Player p1 = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                20,
                new ArrayList<>()
        );
        Player p2 = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                20,
                new ArrayList<>()
        );
        Player p3 = new Player(
                3,
                "Charlie",
                PlayerColor.GREEN,
                20,
                new ArrayList<>()
        );
        Player p4 = new Player(
                4,
                "David",
                PlayerColor.YELLOW,
                20,
                new ArrayList<>()
        );
        state.setPlayers(List.of(p1, p2, p3, p4));

        service.assignTerritories(state);

        // Globally check that no territory is owned by multiple players
        Set<String> allAssignedTerritories = new HashSet<>();
        for (Player p : state.getPlayers()) {
            for (Territory t : p.getControlledTerritories()) {
                assertFalse(allAssignedTerritories.contains(t.getName()),
                        "Territory " + t.getName()
                                + " is controlled by multiple players");
                allAssignedTerritories.add(t.getName());

                // Also verify the territory's owner matches the player
                assertEquals(
                        p.getId(),
                        t.getOwner().getId(),
                        "Territory " + t.getName()
                                + " owner doesn't match "
                                + "player's controlled list"
                );
            }
        }
        assertEquals(
                GameConstants.TOTAL_TERRITORIES,
                allAssignedTerritories.size(),
                "All territories should be assigned"
        );
    }

    @Test
    public void assignTerritories_correctDistributionFor2Players() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        Player p1 = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                20,
                new ArrayList<>()
        );
        Player p2 = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                20,
                new ArrayList<>()
        );
        state.setPlayers(List.of(p1, p2));

        service.assignTerritories(state);

        // 42 territories / 2 players = 21 each
        assertEquals(
                21,
                p1.getControlledTerritoryCount(),
                "Player 1 should have 21 territories"
        );
        assertEquals(
                21,
                p2.getControlledTerritoryCount(),
                "Player 2 should have 21 territories"
        );
    }

    @Test
    public void assignTerritories_correctDistributionFor3Players() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        Player p1 = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                20,
                new ArrayList<>()
        );
        Player p2 = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                20,
                new ArrayList<>()
        );
        Player p3 = new Player(
                3,
                "Charlie",
                PlayerColor.GREEN,
                20,
                new ArrayList<>()
        );
        state.setPlayers(List.of(p1, p2, p3));

        service.assignTerritories(state);

        // 42 territories / 3 players = 14 each
        assertEquals(
                14,
                p1.getControlledTerritoryCount(),
                "Player 1 should have 14 territories"
        );
        assertEquals(
                14,
                p2.getControlledTerritoryCount(),
                "Player 2 should have 14 territories"
        );
        assertEquals(
                14,
                p3.getControlledTerritoryCount(),
                "Player 3 should have 14 territories"
        );
    }

    @Test
    public void assignTerritories_correctDistributionFor4Players() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        Player p1 = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                20,
                new ArrayList<>()
        );
        Player p2 = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                20,
                new ArrayList<>()
        );
        Player p3 = new Player(
                3,
                "Charlie",
                PlayerColor.GREEN,
                20,
                new ArrayList<>()
        );
        Player p4 = new Player(
                4,
                "David",
                PlayerColor.YELLOW,
                20,
                new ArrayList<>()
        );
        state.setPlayers(List.of(p1, p2, p3, p4));

        service.assignTerritories(state);

        // 42 territories / 4 players = 10 with remainder 2
        // So players 1 and 2 should have 11, players 3 and 4 should have 10
        assertEquals(
                11,
                p1.getControlledTerritoryCount(),
                "Player 1 should have 11 territories"
        );
        assertEquals(
                11,
                p2.getControlledTerritoryCount(),
                "Player 2 should have 11 territories"
        );
        assertEquals(
                10,
                p3.getControlledTerritoryCount(),
                "Player 3 should have 10 territories"
        );
        assertEquals(
                10,
                p4.getControlledTerritoryCount(),
                "Player 4 should have 10 territories"
        );
    }

    @Test
    public void assignTerritories_correctDistributionFor5Players() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        Player p1 = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                20,
                new ArrayList<>()
        );
        Player p2 = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                20,
                new ArrayList<>()
        );
        Player p3 = new Player(
                3,
                "Charlie",
                PlayerColor.GREEN,
                20,
                new ArrayList<>()
        );
        Player p4 = new Player(
                4,
                "David",
                PlayerColor.YELLOW,
                20,
                new ArrayList<>()
        );
        Player p5 = new Player(
                5,
                "Eve",
                PlayerColor.BLACK,
                20,
                new ArrayList<>()
        );
        state.setPlayers(List.of(p1, p2, p3, p4, p5));

        service.assignTerritories(state);

        // 42 territories / 5 players = 8 remainder 2
        // Round-robin: players 1 and 2 get 9, players 3, 4, 5 get 8
        assertEquals(
                9,
                p1.getControlledTerritoryCount(),
                "Player 1 should have 9 territories"
        );
        assertEquals(
                9,
                p2.getControlledTerritoryCount(),
                "Player 2 should have 9 territories"
        );
        assertEquals(
                8,
                p3.getControlledTerritoryCount(),
                "Player 3 should have 8 territories"
        );
        assertEquals(
                8,
                p4.getControlledTerritoryCount(),
                "Player 4 should have 8 territories"
        );
        assertEquals(
                8,
                p5.getControlledTerritoryCount(),
                "Player 5 should have 8 territories"
        );
    }

    @Test
    public void assignTerritories_correctDistributionFor6Players() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        Player p1 = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                20,
                new ArrayList<>()
        );
        Player p2 = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                20,
                new ArrayList<>()
        );
        Player p3 = new Player(
                3,
                "Charlie",
                PlayerColor.GREEN,
                20,
                new ArrayList<>()
        );
        Player p4 = new Player(
                4,
                "David",
                PlayerColor.YELLOW,
                20,
                new ArrayList<>()
        );
        Player p5 = new Player(
                5,
                "Eve",
                PlayerColor.BLACK,
                20,
                new ArrayList<>()
        );
        Player p6 = new Player(
                6,
                "Frank",
                PlayerColor.WHITE,
                20,
                new ArrayList<>()
        );
        state.setPlayers(List.of(p1, p2, p3, p4, p5, p6));

        service.assignTerritories(state);

        // 42 territories / 6 players = 7 each
        assertEquals(
                7,
                p1.getControlledTerritoryCount(),
                "Player 1 should have 7 territories"
        );
        assertEquals(
                7,
                p2.getControlledTerritoryCount(),
                "Player 2 should have 7 territories"
        );
        assertEquals(
                7,
                p3.getControlledTerritoryCount(),
                "Player 3 should have 7 territories"
        );
        assertEquals(
                7,
                p4.getControlledTerritoryCount(),
                "Player 4 should have 7 territories"
        );
        assertEquals(
                7,
                p5.getControlledTerritoryCount(),
                "Player 5 should have 7 territories"
        );
        assertEquals(
                7,
                p6.getControlledTerritoryCount(),
                "Player 6 should have 7 territories"
        );
    }

    @Test
    public void assignTerritories_throwsWhenNoPlayers() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();
        state.setPlayers(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignTerritories(state)
        );
    }

    @Test
    public void assignTerritories_eachTerritoryHasOwnerSet() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        Player p1 = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                20,
                new ArrayList<>()
        );
        Player p2 = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                20,
                new ArrayList<>()
        );
        state.setPlayers(List.of(p1, p2));

        service.assignTerritories(state);

        // Verify each territory has an owner
        for (Territory t : state.getTerritories()) {
            assertNotNull(
                    t.getOwner(),
                    "Territory " + t.getName() + " should have an owner"
            );
            assertTrue(t.getOwner().getId() == 1 || t.getOwner().getId() == 2,
                    "Territory " + t.getName()
                            + " owner should be one of the players");
        }
    }

    @Test
    public void claimTerritory_allowsCurrentPlayerToChooseUnownedTerritory() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        Player player = state.getCurrentPlayer();
        Territory territory = state.getTerritories().get(10);

        assertTrue(service.canClaimTerritory(state, player, territory));
        service.claimTerritory(state, player, territory);

        assertSame(player, territory.getOwner());
    }

    @Test
    public void canClaimTerritory_falseWhenNotInTerritorySelectionStage() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        Player player = state.getCurrentPlayer();
        Territory territory = state.getTerritories().get(0);
        state.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);

        assertFalse(service.canClaimTerritory(state, player, territory));
    }

    @Test
    public void canClaimTerritory_falseWhenTerritoryNotInGameState() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        Player player = state.getCurrentPlayer();
        Territory territory = new Territory(
                "Fake Territory",
                null,
                0,
                Continent.NORTH_AMERICA
        );

        assertFalse(service.canClaimTerritory(state, player, territory));
    }

    @Test
    public void claimTerritory_rejectsNonCurrentPlayer() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        Player nonCurrentPlayer = state.getTurnOrder().get(1);
        Territory territory = state.getTerritories().get(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.claimTerritory(
                        state,
                        nonCurrentPlayer,
                        territory
                )
        );
    }

    @Test
    public void claimTerritory_rejectsAlreadyOwnedTerritory() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        Territory territory = state.getTerritories().get(0);
        service.claimTerritory(
                state,
                state.getCurrentPlayer(),
                territory
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.claimTerritory(
                        state,
                        state.getCurrentPlayer(),
                        territory
                )
        );
    }

    @Test
    public void claimTerritory_setsTerritoryOwner() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        Player player = state.getCurrentPlayer();
        Territory territory = state.getTerritories().get(0);

        service.claimTerritory(state, player, territory);

        assertSame(player, territory.getOwner());
    }

    @Test
    public void claimTerritory_placesOneArmy() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        Territory territory = state.getTerritories().get(0);

        service.claimTerritory(
                state,
                state.getCurrentPlayer(),
                territory
        );

        assertEquals(1, territory.getArmyCount());
    }

    @Test
    public void claimTerritory_addsTerritoryToPlayersControlledTerritories() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        Player player = state.getCurrentPlayer();
        Territory territory = state.getTerritories().get(0);

        service.claimTerritory(state, player, territory);

        assertTrue(player.getControlledTerritories().contains(territory));
    }

    @Test
    public void claimTerritory_advancesToNextDraftPlayer() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        List<Player> originalTurnOrder = state.getTurnOrder();
        Player expectedNextPlayer = state.getTurnOrder().get(1);

        service.claimTerritory(
                state,
                state.getCurrentPlayer(),
                state.getTerritories().get(0)
        );

        assertSame(expectedNextPlayer, state.getCurrentPlayer());
        assertEquals(originalTurnOrder, state.getTurnOrder());
    }

    @Test
    public void claimTerritory_wrapsToFirstDraftPlayer() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        List<Player> turnOrder = state.getTurnOrder();
        state.setCurrentPlayer(turnOrder.get(turnOrder.size() - 1));

        service.claimTerritory(
                state,
                state.getCurrentPlayer(),
                state.getTerritories().get(0)
        );

        assertSame(turnOrder.get(0), state.getCurrentPlayer());
    }

    @Test
    public void findNextDraftPlayer_returnsSecondPlayerWhenCurrentIsFirst() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();

        assertSame(
                state.getTurnOrder().get(1),
                service.findNextDraftPlayer(state)
        );
    }

    @Test
    public void findNextDraftPlayer_throwsWhenCurrentPlayerNotInTurnOrder() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        state.setCurrentPlayer(
                new Player(
                        999,
                        "Outsider",
                        PlayerColor.RED,
                        0,
                        new ArrayList<>()
                )
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.findNextDraftPlayer(state)
        );
    }

    @Test
    public void isTerritoryDraftComplete_falseWhileTerritoryIsUnowned() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();

        assertFalse(service.isTerritoryDraftComplete(state));
    }

    @Test
    public void isTerritoryDraftComplete_falseWhenTerritoryCountIsWrong() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        state.setTerritories(new ArrayList<>(state.getTerritories().subList(
                0,
                41
        )));

        assertFalse(service.isTerritoryDraftComplete(state));
    }

    @Test
    public void isTerritoryDraftComplete_trueWhenAllTerritoriesAreOwned() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        claimAllTerritories(service, state);

        assertTrue(service.isTerritoryDraftComplete(state));
    }

    @Test
    public void completeTerritoryDraft_rejectsIncompleteDraft() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();

        assertThrows(
                IllegalStateException.class,
                () -> service.completeTerritoryDraft(state)
        );
    }

    @Test
    public void completeTerritoryDraft_rejectsWrongSetupStage() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        claimAllTerritories(service, state);
        state.setSetupStage(SetupStage.INITIAL_ARMY_PLACEMENT);

        assertThrows(
                IllegalStateException.class,
                () -> service.completeTerritoryDraft(state)
        );
    }

    @Test
    void completeTerritoryDraft_initializesRemainingArmiesForEveryPlayer() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        claimAllTerritories(service, state);

        service.completeTerritoryDraft(state);

        GameSetupService setupService = new GameSetupService();
        int startingArmyTotal =
                setupService.calculateInitialArmyTotal(
                        state.getPlayers().size()
                );
        for (Player player : state.getPlayers()) {
            assertEquals(
                    startingArmyTotal
                            - player.getControlledTerritoryCount(),
                    player.getRemainingArmiesToPlace()
            );
        }
    }

    @Test
    public void completeTerritoryDraft_startsInitialArmyPlacement() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        claimAllTerritories(service, state);

        service.completeTerritoryDraft(state);

        assertEquals(
                SetupStage.INITIAL_ARMY_PLACEMENT,
                state.getSetupStage()
        );
    }

    @Test
    public void completeTerritoryDraft_distributesTerritoryCountsWithinOne() {
        TerritoryAssignmentService service = createAssignmentService();
        GameState state = createDraftGameState();
        claimAllTerritories(service, state);

        service.completeTerritoryDraft(state);

        int minimumCount = Integer.MAX_VALUE;
        int maximumCount = Integer.MIN_VALUE;
        for (Player player : state.getPlayers()) {
            int territoryCount = player.getControlledTerritoryCount();
            minimumCount = Math.min(minimumCount, territoryCount);
            maximumCount = Math.max(maximumCount, territoryCount);
        }
        assertTrue(maximumCount - minimumCount <= 1);
    }

    // TerritoryService - applyBattleResult tests
    @Test
    public void shouldUpdateBothTerritoriesAfterBattleRound() {
        Territory from = new Territory(
                "Alaska",
                null,
                20,
                Continent.NORTH_AMERICA
        );
        Territory to = new Territory(
                "Greenland",
                null,
                15,
                Continent.NORTH_AMERICA
        );
        BattleResult result = new BattleResult(5, 4);

        TerritoryService.applyBattleResult(from, to, result);

        assertEquals(
                15,
                from.getArmyCount(),
                "Attacker should have 5 fewer armies"
        );
        assertEquals(
                11,
                to.getArmyCount(),
                "Defender should have 4 fewer armies"
        );
    }

    // TerritoryService - conquerTerritory tests
    @Test
    public void conquerTerritory_changesOwnership() {
        GameState state = new GameState();
        Player attacker = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                0,
                new ArrayList<>()
        );
        Player defender = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );

        Territory from = new Territory(
                "Alaska",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory to = new Territory(
                "Greenland",
                defender,
                0,
                Continent.NORTH_AMERICA
        );

        state.setTerritories(List.of(from, to));
        attacker.addControlledTerritory(from);
        defender.addControlledTerritory(to);

        TerritoryService.conquerTerritory(attacker, from, to, 3);

        assertSame(attacker, to.getOwner());
    }

    @Test
    public void conquerTerritory_movesArmies() {
        GameState state = new GameState();
        Player attacker = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                0,
                new ArrayList<>()
        );
        Player defender = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );

        Territory from = new Territory(
                "Alaska",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory to = new Territory(
                "Greenland",
                defender,
                0,
                Continent.NORTH_AMERICA
        );

        state.setTerritories(List.of(from, to));
        attacker.addControlledTerritory(from);
        defender.addControlledTerritory(to);

        TerritoryService.conquerTerritory(attacker, from, to, 3);

        assertEquals(2, from.getArmyCount());
        assertEquals(3, to.getArmyCount());
    }

    @Test
    public void conquerTerritory_attackingTerritoryKeepsAtLeastOneArmy() {
        GameState state = new GameState();
        Player attacker = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                0,
                new ArrayList<>()
        );
        Player defender = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );

        Territory from = new Territory(
                "Alaska",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory to = new Territory(
                "Greenland",
                defender,
                0,
                Continent.NORTH_AMERICA
        );

        state.setTerritories(List.of(from, to));
        attacker.addControlledTerritory(from);
        defender.addControlledTerritory(to);

        TerritoryService.conquerTerritory(attacker, from, to, 4);

        assertEquals(
                1,
                from.getArmyCount(),
                "Attacking territory must keep at least 1 army"
        );
    }

    @Test
    public void conquerTerritory_updateAttackerControlledTerritories() {
        GameState state = new GameState();
        Player attacker = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                0,
                new ArrayList<>()
        );
        Player defender = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );

        Territory from = new Territory(
                "Alaska",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory to = new Territory(
                "Greenland",
                defender,
                0,
                Continent.NORTH_AMERICA
        );

        state.setTerritories(List.of(from, to));
        attacker.addControlledTerritory(from);
        defender.addControlledTerritory(to);

        TerritoryService.conquerTerritory(attacker, from, to, 2);

        assertTrue(attacker.getControlledTerritories().contains(to));
    }

    @Test
    public void conquerTerritory_removeFromDefenderControlledTerritories() {
        GameState state = new GameState();
        Player attacker = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                0,
                new ArrayList<>()
        );
        Player defender = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );

        Territory from = new Territory(
                "Alaska",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory to = new Territory(
                "Greenland",
                defender,
                0,
                Continent.NORTH_AMERICA
        );

        state.setTerritories(List.of(from, to));
        attacker.addControlledTerritory(from);
        defender.addControlledTerritory(to);

        TerritoryService.conquerTerritory(attacker, from, to, 2);

        assertFalse(defender.getControlledTerritories().contains(to));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 5})
        public final void conquerTerritory_throwsWithInvalidArmiesToMove(
                final int armiesToMove
        ) {
        GameState state = new GameState();
        Player attacker = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                0,
                new ArrayList<>()
        );
        Player defender = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );

        Territory from = new Territory(
                "Alaska",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory to = new Territory(
                "Greenland",
                defender,
                0,
                Continent.NORTH_AMERICA
        );

        state.setTerritories(List.of(from, to));
        attacker.addControlledTerritory(from);
        defender.addControlledTerritory(to);

        assertThrows(IllegalArgumentException.class,
                () -> TerritoryService.conquerTerritory(
                        attacker,
                        from,
                        to,
                        armiesToMove
                )
        );
    }

    @Test
    public void conquerTerritory_throwsWhenAttackerDoesNotOwnFromTerritory() {
        GameState state = new GameState();
        Player attacker = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                0,
                new ArrayList<>()
        );
        Player owner = new Player(
                3,
                "Charlie",
                PlayerColor.GREEN,
                0,
                new ArrayList<>()
        );
        Player defender = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );

        Territory from = new Territory(
                "Alaska",
                owner,
                5,
                Continent.NORTH_AMERICA
        );
        Territory to = new Territory(
                "Greenland",
                defender,
                0,
                Continent.NORTH_AMERICA
        );

        state.setTerritories(List.of(from, to));
        owner.addControlledTerritory(from);
        defender.addControlledTerritory(to);

        assertThrows(IllegalArgumentException.class,
                () -> TerritoryService.conquerTerritory(
                        attacker,
                        from,
                        to,
                        2
                )
        );
    }

    @Test
    public void conquerTerritory_conquerUnoccupiedTerritory() {
        GameState state = new GameState();
        Player attacker = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                0,
                new ArrayList<>()
        );

        Territory from = new Territory(
                "Alaska",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory to = new Territory(
                "Greenland",
                null,
                0,
                Continent.NORTH_AMERICA
        );

        state.setTerritories(List.of(from, to));
        attacker.addControlledTerritory(from);

        TerritoryService.conquerTerritory(attacker, from, to, 2);

        assertSame(attacker, to.getOwner());
        assertEquals(2, to.getArmyCount());
        assertEquals(3, from.getArmyCount());
    }

    @Test
    public void conquerTerritory_rejectsTerritoryWithDefendingArmies() {
        Player attacker = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                0,
                new ArrayList<>()
        );
        Player defender = new Player(
                2,
                "Bob",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );
        Territory from = new Territory(
                "Alaska",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory to = new Territory(
                "Greenland",
                defender,
                1,
                Continent.NORTH_AMERICA
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> TerritoryService.conquerTerritory(
                        attacker,
                        from,
                        to,
                        2
                )
        );
        assertSame(defender, to.getOwner());
        assertEquals(1, to.getArmyCount());
    }

    @Test
    public void placeInitialOneArmy_emptyState() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        state.setTerritories(List.of());

        service.placeInitialOneArmyPerTerritory(state);

        assertEquals(0, state.getTerritories().size());
    }

    @Test
    public void placeInitialOneArmy_singleTerritory() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        Player player = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                5,
                new ArrayList<>()
        );
        Territory territory = new Territory(
                "Alaska",
                player,
                0,
                Continent.NORTH_AMERICA
        );
        state.setTerritories(List.of(territory));

        service.placeInitialOneArmyPerTerritory(state);

        assertEquals(1, state.getTerritories().size());
        assertEquals(1, territory.getArmyCount());
    }

    @Test
    public void placeInitialOneArmy_multipleTerritories() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();

        Player player = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                5,
                new ArrayList<>()
        );
        Territory territory1 = new Territory(
                "Alaska",
                player,
                0,
                Continent.NORTH_AMERICA
        );
        Territory territory2 = new Territory(
                "Northwest Territory",
                player,
                0,
                Continent.NORTH_AMERICA
        );
        state.setTerritories(List.of(territory1, territory2));

        service.placeInitialOneArmyPerTerritory(state);

        assertEquals(2, state.getTerritories().size());
        assertEquals(1, territory1.getArmyCount());
        assertEquals(1, territory2.getArmyCount());
    }

    @Test
    public void placeInitialOneArmy_maxTerritories() {
        TerritoryAssignmentService service = new TerritoryAssignmentService();
        GameState state = new GameState();
        Player player = new Player(
                1,
                "Alice",
                PlayerColor.RED,
                5,
                new ArrayList<>()
        );
        List<Territory> territories = new ArrayList<>();

        for (int i = 1; i <= GameConstants.TOTAL_TERRITORIES; i++) {
            territories.add(new Territory(
                    "Territory " + i,
                    player,
                    0,
                    Continent.NORTH_AMERICA
            ));
        }

        state.setTerritories(territories);

        service.placeInitialOneArmyPerTerritory(state);

        assertEquals(
                GameConstants.TOTAL_TERRITORIES,
                state.getTerritories().size()
        );
        for (Territory territory : state.getTerritories()) {
            assertEquals(1, territory.getArmyCount());
        }
    }

    private TerritoryAssignmentService createAssignmentService() {
        return new TerritoryAssignmentService();
    }

    private GameState createDraftGameState() {
        GameSetupService setupService =
                new GameSetupService(new Random(1234));
        return setupService.createNewGame(
                List.of("Alice", "Bob", "Charlie"),
                List.of(
                        PlayerColor.RED,
                        PlayerColor.BLUE,
                        PlayerColor.GREEN
                )
        );
    }

    private void claimAllTerritories(
            final TerritoryAssignmentService service,
            final GameState state
    ) {
        for (Territory territory : state.getTerritories()) {
            service.claimTerritory(
                    state,
                    state.getCurrentPlayer(),
                    territory
            );
        }
    }
}

