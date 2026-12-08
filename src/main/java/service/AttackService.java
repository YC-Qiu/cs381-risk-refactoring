package service;

import model.BattleResult;
import model.GamePhase;
import model.GameState;
import model.PendingConquest;
import model.Player;
import model.Territory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class AttackService {

    private static final Integer MIN_NUM_TO_ATTACK = 2;
    private static final Integer MAX_NUM_ATTACK = 3;
    private static final Integer MAX_NUM_DEFEND = 2;
    private final TerritoryAdjacencyService adjacencyService;
    private final DiceRoller diceService;

    public AttackService() {
        this(
                new TerritoryAdjacencyService(),
                new DiceService(new Random())
        );
    }

    public AttackService(
            final TerritoryAdjacencyService inAdjacencyService,
            final DiceRoller inDiceService
    ) {
        this.adjacencyService = inAdjacencyService;
        this.diceService = inDiceService;
    }
    public final boolean canAttack(
            final Player attacker,
            final Territory from,
            final Territory to) {
        return attackingTerritoryOwnerIsAttacker(from, attacker)
                && defendingTerritoryOwnerIsNotAttacker(to, attacker)
                && attackingAndDefendingTerritoriesAreAdjacent(to, from)
                && attackerTerritoryHasArmiesToAttack(from);
    }

    public final List<Territory> findAttackableTargets(
            final GameState gameState
    ) {
        validateAttackPhase(gameState);
        Player attacker = requireCurrentPlayer(gameState);
        List<Territory> attackableTargets = new ArrayList<>();

        for (Territory target : gameState.getTerritories()) {
            if (target.getOwner() == null || target.getOwner() == attacker) {
                continue;
            }
            if (!findValidAttackingTerritories(
                    gameState, target).isEmpty()) {
                attackableTargets.add(target);
            }
        }
        return List.copyOf(attackableTargets);
    }

    public final List<Territory> findValidAttackingTerritories(
            final GameState gameState,
            final Territory defendingTerritory
    ) {
        validateAttackPhase(gameState);
        Player attacker = requireCurrentPlayer(gameState);
        List<Territory> attackingTerritories = new ArrayList<>();

        for (Territory territory : gameState.getTerritories()) {
            if (canAttack(attacker, territory, defendingTerritory)) {
                attackingTerritories.add(territory);
            }
        }
        return List.copyOf(attackingTerritories);
    }

    public final int maximumAttackerDice(final Territory territory) {
        if (!attackerTerritoryHasArmiesToAttack(territory)) {
            throw new IllegalArgumentException(
                    "An attacking territory must have more than one army"
            );
        }
        return Math.min(MAX_NUM_ATTACK, territory.getArmyCount() - 1);
    }

    public final int maximumDefenderDice(final Territory territory) {
        if (territory.getArmyCount() < 1) {
            throw new IllegalArgumentException(
                    "A defending territory must have at least one army"
            );
        }
        return Math.min(MAX_NUM_DEFEND, territory.getArmyCount());
    }

    private boolean attackingTerritoryOwnerIsAttacker(
            final Territory from,
            final Player attacker) {
        return from.getOwner() == attacker;
    }

    private boolean defendingTerritoryOwnerIsNotAttacker(
            final Territory to,
            final Player attacker) {
        return to.getOwner() != attacker;
    }

    private boolean attackingAndDefendingTerritoriesAreAdjacent(
            final Territory to,
            final Territory from) {
        return adjacencyService.areAdjacent(from, to);
    }

    private boolean attackerTerritoryHasArmiesToAttack(
            final Territory from) {
        return from.getArmyCount() >= MIN_NUM_TO_ATTACK;
    }

    public final BattleResult resolveBattleRound(
            final Player attacker,
            final Territory from,
            final Territory to,
            final int attackerDice,
            final int defenderDice) {
        validateCanAttack(attacker, from, to);
        validateAttackerDiceOnArmiesAvailable(attackerDice, from);
        validateAttackerDiceOnMaxArmies(attackerDice);
        validateDefenderDiceOnArmiesAvailable(defenderDice, to);
        validateDefenderDiceOnMaxArmies(defenderDice);
        List<Integer> attackerRolls = new ArrayList<>(
                sortDescending(diceService.multiRollDice(attackerDice))
        );
        List<Integer> defenderRolls = new ArrayList<>(
                sortDescending(diceService.multiRollDice(defenderDice))
        );
        int attackerLosses = 0;
        int defenderLosses = 0;
        for (int i = 0; i < Math.min(attackerDice, defenderDice); i++) {
            if (attackerRolls.get(i) > defenderRolls.get(i)) {
                defenderLosses += 1;
            } else {
                attackerLosses += 1;
            }
        }
        BattleResult battleResult = new BattleResult(
                attackerLosses,
                defenderLosses,
                attackerRolls,
                defenderRolls
        );
        return battleResult;
    }

    public final BattleResult executeAttackRound(
            final GameState gameState,
            final Territory attackingTerritory,
            final Territory defendingTerritory,
            final int attackerDice,
            final int defenderDice
    ) {
        validateAttackPhase(gameState);
        if (gameState.isConquestMoveRequired()) {
            throw new IllegalStateException(
                    "The required conquest move must be completed first"
            );
        }

        Player attacker = requireCurrentPlayer(gameState);
        if (!gameState.getTerritories().contains(attackingTerritory)
                || !gameState.getTerritories().contains(defendingTerritory)
                || defendingTerritory.getOwner() == null) {
            throw new IllegalArgumentException(
                    "Both territories must be on the board");
        }

        BattleResult result = resolveBattleRound(
                attacker,
                attackingTerritory,
                defendingTerritory,
                attackerDice,
                defenderDice
        );
        TerritoryService.applyBattleResult(
                attackingTerritory,
                defendingTerritory,
                result
        );
        if (requiresConquestMove(defendingTerritory)) {
            gameState.setPendingConquest(new PendingConquest(
                    attackingTerritory,
                    defendingTerritory,
                    attackerDice,
                    attackingTerritory.getArmyCount() - 1
            ));
        }
        return result;
    }

    public final boolean canCompleteConquest(
            final GameState gameState,
            final int armiesToMove
    ) {
        if (gameState == null
                || gameState.getGameFinished()
                || gameState.getCurrentPhase() != GamePhase.ATTACK
                || gameState.getPendingConquest() == null) {
            return false;
        }
        PendingConquest pendingConquest = gameState.getPendingConquest();
        return gameState.getCurrentPlayer()
                == pendingConquest.getSource().getOwner()
                && pendingConquest.getDestination().getArmyCount() == 0
                && armiesToMove
                >= pendingConquest.getMinimumArmiesToMove()
                && armiesToMove
                <= pendingConquest.getMaximumArmiesToMove();
    }

    public final void completeConquest(
            final GameState gameState,
            final int armiesToMove
    ) {
        validateAttackPhase(gameState);
        PendingConquest pendingConquest = gameState.getPendingConquest();
        if (pendingConquest == null) {
            throw new IllegalStateException(
                    "There is no pending conquest to complete"
            );
        }
        if (!canCompleteConquest(gameState, armiesToMove)) {
            throw new IllegalArgumentException(
                    "Armies to move must be between "
                            + pendingConquest.getMinimumArmiesToMove()
                            + " and "
                            + pendingConquest.getMaximumArmiesToMove()
            );
        }

        TerritoryService.conquerTerritory(
                requireCurrentPlayer(gameState),
                pendingConquest.getSource(),
                pendingConquest.getDestination(),
                armiesToMove
        );
        gameState.clearPendingConquest();
    }

    public final boolean requiresConquestMove(
            final Territory defendingTerritory
    ) {
        return defendingTerritory.getArmyCount() == 0;
    }

    private void validateAttackPhase(final GameState gameState) {
        if (gameState == null) {
            throw new NullPointerException("gameState");
        }
        if (gameState.getGameFinished()
                || gameState.getCurrentPhase() == GamePhase.ENDGAME) {
            throw new IllegalStateException("The game has already ended");
        }
        if (gameState.getCurrentPhase() != GamePhase.ATTACK) {
            throw new IllegalStateException(
                    "Attacks are only allowed during the ATTACK phase"
            );
        }
    }

    private Player requireCurrentPlayer(final GameState gameState) {
        Player attacker = gameState.getCurrentPlayer();
        if (attacker == null) {
            throw new IllegalStateException(
                    "An active game must have a current player"
            );
        }
        return attacker;
    }

    private void validateCanAttack(
            final Player attacker,
            final Territory from,
            final Territory to) {
        if (!canAttack(attacker, from, to)) {
            throw new IllegalArgumentException(
                    "Cannot proceed with the attack! canAttack returned False."
            );
        }
    }

    private void validateAttackerDiceOnArmiesAvailable(
            final int attackerDice,
            final Territory from) {
        if (attackerDice > from.getArmyCount() - 1) {
            throw new IllegalArgumentException(
                    "The attacker has attempted to roll more dice: "
                    + attackerDice
                    + "than permitted based on territory holdings: "
                    + from.getArmyCount()
            );
        }
    }

    private void validateAttackerDiceOnMaxArmies(
            final int attackerDice) {
        if (attackerDice < 1 || attackerDice > MAX_NUM_ATTACK) {
            throw new IllegalArgumentException(
                    "The attacker may role at most " + MAX_NUM_ATTACK
                            + " dice. " + attackerDice
                            + " dice requested."
            );
        }
    }

    private void validateDefenderDiceOnArmiesAvailable(
            final int defenderDice,
            final Territory to) {
        if (defenderDice > to.getArmyCount()) {
            throw new IllegalArgumentException(
                    "The defender has attempted to roll more dice: "
                    + defenderDice
                    + "than permitted based on territory holdings: "
                    + to.getArmyCount()
            );
        }
    }

    private void validateDefenderDiceOnMaxArmies(
            final int defenderDice) {
        if (defenderDice < 1 || defenderDice > MAX_NUM_DEFEND) {
            throw new IllegalArgumentException(
                    "The defender may role at most " + MAX_NUM_DEFEND
                            + " dice. " + defenderDice
                            + " dice requested.");
        }
    }

    public final List<Integer> sortDescending(
            final List<Integer> listOfRolls
    ) {
        List<Integer> descendingResult = new ArrayList<>(listOfRolls);
        descendingResult.sort(Collections.reverseOrder());
        return descendingResult;
    }

}

