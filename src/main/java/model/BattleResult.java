package model;

import java.util.List;

public class BattleResult {

    private final int attackerLosses;
    private final int defenderLosses;
    private final List<Integer> attackerRolls;
    private final List<Integer> defenderRolls;

    public BattleResult(
            final int newAttackerLosses,
            final int newDefenderLosses
    ) {
        this(
                newAttackerLosses,
                newDefenderLosses,
                List.of(),
                List.of()
        );
    }

    public BattleResult(
            final int newAttackerLosses,
            final int newDefenderLosses,
            final List<Integer> newAttackerRolls,
            final List<Integer> newDefenderRolls
    ) {
        if (newAttackerLosses < 0 || newDefenderLosses < 0) {
            throw new IllegalArgumentException("Losses cannot be negative");
        }
        this.attackerLosses = newAttackerLosses;
        this.defenderLosses = newDefenderLosses;
        this.attackerRolls = List.copyOf(newAttackerRolls);
        this.defenderRolls = List.copyOf(newDefenderRolls);
    }

    public final int getAttackerLosses() {
        return attackerLosses;
    }

    public final int getDefenderLosses() {
        return defenderLosses;
    }

    public final List<Integer> getAttackerRolls() {
        return attackerRolls;
    }

    public final List<Integer> getDefenderRolls() {
        return defenderRolls;
    }
}

