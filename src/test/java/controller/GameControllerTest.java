package controller;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import model.BattleResult;
import model.GamePhase;
import model.GameState;
import model.Player;
import model.SetupStage;
import model.Territory;
import org.junit.jupiter.api.Test;
import service.AttackService;
import service.DiceRoller;
import service.EliminationService;
import service.FortifyService;
import service.GameFlowService;
import service.GameLoopService;
import service.GameSetupService;
import service.PlayerColor;
import service.ReinforcementService;
import service.TerritoryAdjacencyService;
import service.TerritoryAssignmentService;
import service.WinnerService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Exercises the application boundary without starting JavaFX. */
public class GameControllerTest {
    private GameController controller(final DiceRoller dice) {
        ReinforcementService reinforcement = new ReinforcementService();
        GameFlowService flow = new GameFlowService(reinforcement);
        TerritoryAdjacencyService adjacency = new TerritoryAdjacencyService();
        return new GameController(new GameSetupService(new Random(0),
                reinforcement), new TerritoryAssignmentService(),
                reinforcement, flow,
                new AttackService(adjacency, dice),
                new FortifyService(adjacency, flow),
                new GameLoopService(new WinnerService(),
                        new EliminationService()));
    }

    private GameState start(final GameController controller) {
        return controller.createNewGame(List.of("A", "B"),
                List.of(PlayerColor.RED, PlayerColor.BLUE));
    }

    private GameState battle(final GameController controller) {
        GameState state = start(controller);
        Player attacker = state.getCurrentPlayer();
        Player defender = state.getTurnOrder().get(1);
        Territory from = controller.findTerritoryByName(state,
                "Western United States");
        Territory to = controller.findTerritoryByName(state,
                "Eastern United States");
        from.setOwner(attacker);
        from.setArmyCount(6);
        to.setOwner(defender);
        to.setArmyCount(1);
        attacker.addControlledTerritory(from);
        defender.addControlledTerritory(to);
        state.setCurrentPhase(GamePhase.ATTACK);
        return state;
    }

    @Test
    void uc01ValidatesPlayersAndCreatesTheBoard() {
        GameController c = controller(new ScriptedDice());
        assertThrows(IllegalArgumentException.class,
                () -> c.createNewGame(List.of("A", "B"),
                        List.of(PlayerColor.RED, PlayerColor.RED)));
        GameState state = start(c);
        assertEquals(42, state.getTerritories().size());
        assertEquals(2, state.getTurnOrder().size());
        assertSame(state.getTurnOrder().get(0), state.getCurrentPlayer());
        assertEquals(SetupStage.TERRITORY_SELECTION, state.getSetupStage());
    }

    @Test
    void uc02Through04CompleteSetupAndReinforcement() {
        GameController c = controller(new ScriptedDice());
        GameState state = start(c);
        for (Territory t : state.getTerritories()) {
            c.claimTerritory(state, state.getCurrentPlayer(), t);
        }
        assertEquals(SetupStage.INITIAL_ARMY_PLACEMENT,
                state.getSetupStage());
        int placements = 0;
        while (state.getCurrentPhase() == GamePhase.SETUP) {
            Player current = state.getCurrentPlayer();
            c.placeInitialArmies(state, current,
                    current.getControlledTerritories().get(0), 1);
            assertTrue(++placements <= 80);
        }
        assertEquals(38, placements);
        assertEquals(SetupStage.COMPLETE, state.getSetupStage());
        assertSame(state.getTurnOrder().get(0), state.getCurrentPlayer());
        Player current = state.getCurrentPlayer();
        assertEquals(7, current.getRemainingArmiesToPlace());
        Territory owned = current.getControlledTerritories().get(0);
        int before = owned.getArmyCount();
        c.placeReinforcements(current, owned, 7, state);
        assertEquals(before + 7, owned.getArmyCount());
        assertEquals(0, current.getRemainingArmiesToPlace());
        assertEquals(GamePhase.ATTACK, state.getCurrentPhase());
    }

    @Test
    void repeatedClaimLeavesOwnershipArmyCountAndTurnUnchanged() {
        GameController c = controller(new ScriptedDice());
        GameState state = start(c);
        Territory t = state.getTerritories().get(0);
        Player owner = state.getCurrentPlayer();
        c.claimTerritory(state, owner, t);
        Player next = state.getCurrentPlayer();
        assertThrows(IllegalArgumentException.class,
                () -> c.claimTerritory(state, next, t));
        assertSame(owner, t.getOwner());
        assertEquals(1, t.getArmyCount());
        assertSame(next, state.getCurrentPlayer());
    }

    @Test
    void uc05ScriptedDiceResolveConquestAndElimination() {
        ScriptedDice dice = new ScriptedDice(
                List.of(6, 5, 4), List.of(1));
        GameController c = controller(dice);
        GameState state = battle(c);
        Territory from = c.findTerritoryByName(state, "Western United States");
        Territory to = c.findTerritoryByName(state, "Eastern United States");
        Player defender = to.getOwner();
        assertThrows(IllegalStateException.class,
                () -> c.completeConquest(state, 3));
        assertEquals(6, from.getArmyCount());
        assertEquals(1, to.getArmyCount());
        BattleResult result = c.executeAttackRound(state, from, to, 3, 1);
        assertNotNull(result);
        assertEquals(6, from.getArmyCount());
        assertEquals(0, to.getArmyCount());
        assertTrue(state.isConquestMoveRequired());
        to.setOwner(null);
        assertThrows(IllegalStateException.class,
                () -> c.completeConquest(state, 3));
        assertEquals(6, from.getArmyCount());
        assertEquals(0, to.getArmyCount());
        assertTrue(state.isConquestMoveRequired());
        to.setOwner(defender);
        assertThrows(IllegalStateException.class, () -> c.endPhase(state));
        assertEquals(GamePhase.ATTACK, state.getCurrentPhase());
        assertThrows(IllegalArgumentException.class,
                () -> c.completeConquest(state, 2));
        assertSame(defender, to.getOwner());
        c.completeConquest(state, 3);
        assertSame(state.getCurrentPlayer(), to.getOwner());
        assertEquals(3, from.getArmyCount());
        assertEquals(3, to.getArmyCount());
        assertFalse(state.isConquestMoveRequired());
        assertFalse(state.getActivePlayers().contains(defender));
        assertTrue(dice.exhausted());
    }

    @Test
    void uc06FortifyThenEndTurnAllocatesNextPlayersArmies() {
        GameController c = controller(new ScriptedDice());
        GameState state = battle(c);
        Territory from = c.findTerritoryByName(state, "Western United States");
        Territory to = c.findTerritoryByName(state, "Eastern United States");
        to.getOwner().removeControlledTerritory(to);
        to.setOwner(state.getCurrentPlayer());
        state.getCurrentPlayer().addControlledTerritory(to);
        Player next = state.getTurnOrder().get(1);
        c.endPhase(state);
        c.fortify(state, state.getCurrentPlayer(), from, to, 2);
        assertEquals(4, from.getArmyCount());
        assertEquals(3, to.getArmyCount());
        c.endPhase(state);
        assertSame(next, state.getCurrentPlayer());
        assertEquals(GamePhase.REINFORCEMENT, state.getCurrentPhase());
        assertEquals(3, next.getRemainingArmiesToPlace());
    }

    @Test
    void invalidFortificationDoesNotMoveArmies() {
        GameController c = controller(new ScriptedDice());
        GameState state = battle(c);
        Territory from = c.findTerritoryByName(state, "Western United States");
        Territory to = c.findTerritoryByName(state, "Eastern United States");
        c.endPhase(state);
        assertThrows(IllegalArgumentException.class,
                () -> c.fortify(state, state.getCurrentPlayer(), from, to, 6));
        assertEquals(6, from.getArmyCount());
        assertEquals(1, to.getArmyCount());
        assertEquals(GamePhase.FORTIFY, state.getCurrentPhase());
    }

    @Test
    void illegalEndTurnDoesNotChangePlayerOrAllocation() {
        GameController c = controller(new ScriptedDice());
        GameState state = battle(c);
        Player current = state.getCurrentPlayer();
        Player next = state.getTurnOrder().get(1);
        int armies = next.getRemainingArmiesToPlace();
        assertThrows(IllegalStateException.class,
                () -> c.skipFortification(state));
        assertSame(current, state.getCurrentPlayer());
        assertEquals(GamePhase.ATTACK, state.getCurrentPhase());
        assertEquals(armies, next.getRemainingArmiesToPlace());
    }

    @Test
    void failedReinforcementCalculationLeavesTurnUnchanged() {
        GameController c = controller(new ScriptedDice());
        GameState state = battle(c);
        state.setCurrentPhase(GamePhase.FORTIFY);
        Player current = state.getCurrentPlayer();
        Player next = state.getTurnOrder().get(1);
        ReinforcementService failing = new ReinforcementService() {
            @Override
            public int calculateTotalReinforcements(
                    final Player player, final GameState gameState) {
                throw new IllegalStateException("Calculation unavailable");
            }
        };
        assertThrows(IllegalStateException.class,
                () -> new GameFlowService(failing).endTurn(state));
        assertSame(current, state.getCurrentPlayer());
        assertEquals(GamePhase.FORTIFY, state.getCurrentPhase());
        assertEquals(0, next.getRemainingArmiesToPlace());
    }

    @Test
    void unfinishedReinforcementCannotAdvance() {
        GameController c = controller(new ScriptedDice());
        GameState state = battle(c);
        state.setCurrentPhase(GamePhase.REINFORCEMENT);
        state.getCurrentPlayer().setRemainingArmiesToPlace(2);
        assertThrows(IllegalStateException.class, () -> c.endPhase(state));
        assertEquals(GamePhase.REINFORCEMENT, state.getCurrentPhase());
        assertEquals(2, state.getCurrentPlayer().getRemainingArmiesToPlace());
    }

    @Test
    void zeroDiceAreRejectedBeforeRollingOrChangingTheBoard() {
        ScriptedDice dice = new ScriptedDice();
        GameController c = controller(dice);
        GameState state = battle(c);
        Territory from = c.findTerritoryByName(state, "Western United States");
        Territory to = c.findTerritoryByName(state, "Eastern United States");
        assertThrows(IllegalArgumentException.class,
                () -> c.executeAttackRound(state, from, to, 0, 1));
        assertThrows(IllegalArgumentException.class,
                () -> c.executeAttackRound(state, from, to, 1, 0));
        assertEquals(6, from.getArmyCount());
        assertEquals(1, to.getArmyCount());
        assertFalse(state.isConquestMoveRequired());
    }

    @Test
    void finalConquestEndsGameWithConsistentWinnerState() {
        GameController c = controller(new ScriptedDice(
                List.of(6, 5, 4), List.of(1)));
        GameState state = battle(c);
        Player attacker = state.getCurrentPlayer();
        Territory to = c.findTerritoryByName(state, "Eastern United States");
        Territory from = c.findTerritoryByName(state, "Western United States");
        for (Territory t : state.getTerritories()) {
            if (t != to && t.getOwner() == null) {
                t.setOwner(attacker);
                t.setArmyCount(1);
                attacker.addControlledTerritory(t);
            }
        }
        c.executeAttackRound(state, from, to, 3, 1);
        c.completeConquest(state, 3);
        assertEquals(42, attacker.getControlledTerritoryCount());
        assertSame(attacker, state.getWinner());
        assertTrue(state.getGameFinished());
        assertEquals(GamePhase.ENDGAME, state.getCurrentPhase());
        assertFalse(state.isConquestMoveRequired());
        assertThrows(IllegalStateException.class, () -> c.endPhase(state));
    }

    @Test
    void invalidWinnerLeavesStateUnchanged() {
        GameController c = controller(new ScriptedDice());
        GameState state = start(c);
        Player outsider = new Player(9, "Other", PlayerColor.WHITE,
                0, new ArrayList<>());
        assertThrows(IllegalArgumentException.class,
                () -> state.finishGame(outsider));
        assertThrows(IllegalArgumentException.class,
                () -> state.finishGame(null));
        assertFalse(state.getGameFinished());
        assertEquals(GamePhase.SETUP, state.getCurrentPhase());
        assertEquals(null, state.getWinner());
    }

    @Test
    void finishedGameCannotReopenOrChangeItsWinner() {
        GameController c = controller(new ScriptedDice());
        GameState state = start(c);
        Player winner = state.getCurrentPlayer();
        Player other = state.getTurnOrder().get(1);
        state.finishGame(winner);
        state.finishGame(winner);
        assertThrows(IllegalStateException.class,
                () -> state.finishGame(other));
        assertThrows(IllegalStateException.class,
                () -> state.setCurrentPhase(GamePhase.ATTACK));
        assertThrows(IllegalStateException.class,
                () -> state.setCurrentPlayer(other));
        assertSame(winner, state.getWinner());
        assertEquals(GamePhase.ENDGAME, state.getCurrentPhase());
    }

    @Test
    void invalidTurnAllocationDoesNotPartiallyApply() {
        GameController c = controller(new ScriptedDice());
        GameState state = start(c);
        Player current = state.getCurrentPlayer();
        Player next = state.getTurnOrder().get(1);
        assertThrows(IllegalArgumentException.class,
                () -> state.beginReinforcement(next, -1));
        assertSame(current, state.getCurrentPlayer());
        assertEquals(GamePhase.SETUP, state.getCurrentPhase());
        assertEquals(0, next.getRemainingArmiesToPlace());
    }

    private static final class ScriptedDice implements DiceRoller {
        private final Queue<List<Integer>> rolls = new ArrayDeque<>();

        @SafeVarargs
        private ScriptedDice(final List<Integer>... batches) {
            rolls.addAll(Arrays.asList(batches));
        }

        @Override
        public List<Integer> multiRollDice(final int numberOfRolls) {
            List<Integer> next = rolls.remove();
            assertEquals(numberOfRolls, next.size());
            return next;
        }

        private boolean exhausted() {
            return rolls.isEmpty();
        }
    }
}
