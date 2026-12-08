package service;

import java.util.List;

/** Supplies independent six-sided rolls; callers determine comparison order. */
@FunctionalInterface
public interface DiceRoller {
    /**
     * Returns the requested positive number of values, each between 1 and 6.
     */
    List<Integer> multiRollDice(int numberOfRolls);
}
