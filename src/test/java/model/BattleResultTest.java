package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

public class BattleResultTest {

    @Test
    void constructor_setsLossCounts() {
        BattleResult result = new BattleResult(2, 1);

        assertEquals(2, result.getAttackerLosses());
        assertEquals(1, result.getDefenderLosses());
    }
    @Test
    void getAttackerLosses_returnsConstructorValue() {
        BattleResult result = new BattleResult(3, 1);

        assertEquals(3, result.getAttackerLosses());
    }
    @Test
    void getDefenderLosses_returnsConstructorValue() {
        BattleResult result = new BattleResult(1, 2);

        assertEquals(2, result.getDefenderLosses());
    }

    @Test
    void constructor_setsDiceRolls() {
        BattleResult result = new BattleResult(
                1,
                1,
                List.of(6, 4, 2),
                List.of(5, 3)
        );

        assertEquals(List.of(6, 4, 2), result.getAttackerRolls());
        assertEquals(List.of(5, 3), result.getDefenderRolls());
    }

    @Test
    void constructor_copiesDiceRolls() {
        List<Integer> attackerRolls = new java.util.ArrayList<>(
                List.of(6, 4)
        );
        BattleResult result = new BattleResult(
                0,
                1,
                attackerRolls,
                List.of(5)
        );

        attackerRolls.clear();

        assertEquals(List.of(6, 4), result.getAttackerRolls());
        assertThrows(
                UnsupportedOperationException.class,
                () -> result.getAttackerRolls().add(1)
        );
    }

    @Test
    void constructor_rejectsNegativeAttackerLosses() {
        assertThrows(IllegalArgumentException.class,
                () -> new BattleResult(-1, 0));
    }

    @Test
    void constructor_rejectsNegativeDefenderLosses() {
        assertThrows(IllegalArgumentException.class,
                () -> new BattleResult(0, -1));
    }
}

