package controller;

import java.util.List;
import java.util.Objects;
import model.BattleResult;
import model.Continent;
import model.GamePhase;
import model.GameState;
import model.PendingConquest;
import model.Player;
import model.Territory;
import service.AttackService;
import service.FortifyService;
import service.GameFlowService;
import service.GameLoopService;
import service.GameSetupService;
import service.PlayerColor;
import service.ReinforcementService;
import service.TerritoryAssignmentService;
import service.TerritoryService;

/**
 * Application boundary for the local game. Services own rule validation;
 * views supply input and render the resulting state or validation exception.
 */
public final class GameController {
    private final GameSetupService gameSetupService;
    private final TerritoryAssignmentService territoryAssignmentService;
    private final ReinforcementService reinforcementService;
    private final GameFlowService gameFlowService;
    private final AttackService attackService;
    private final FortifyService fortifyService;
    private final GameLoopService gameLoopService;

    public GameController(
            final GameSetupService setup,
            final TerritoryAssignmentService assignment,
            final ReinforcementService reinforcement,
            final GameFlowService flow,
            final AttackService attack,
            final FortifyService fortify,
            final GameLoopService loop) {
        gameSetupService = Objects.requireNonNull(setup);
        territoryAssignmentService = Objects.requireNonNull(assignment);
        reinforcementService = Objects.requireNonNull(reinforcement);
        gameFlowService = Objects.requireNonNull(flow);
        attackService = Objects.requireNonNull(attack);
        fortifyService = Objects.requireNonNull(fortify);
        gameLoopService = Objects.requireNonNull(loop);
    }

    public GameState createNewGame(
            final List<String> names, final List<PlayerColor> colors) {
        return gameSetupService.createNewGame(names, colors);
    }

    public void claimTerritory(
            final GameState gameState, final Player player,
            final Territory territory) {
        gameFlowService.requirePhase(gameState, GamePhase.SETUP);
        territoryAssignmentService.claimTerritory(gameState, player, territory);
        if (territoryAssignmentService.isTerritoryDraftComplete(gameState)) {
            territoryAssignmentService.completeTerritoryDraft(gameState);
        }
    }

    public void placeInitialArmies(
            final GameState gameState, final Player player,
            final Territory territory, final int armies) {
        gameFlowService.requirePhase(gameState, GamePhase.SETUP);
        gameSetupService.placeInitialArmies(
                gameState, player, territory, armies);
        if (gameSetupService.isInitialArmyPlacementComplete(gameState)) {
            gameSetupService.completeSetup(gameState);
        }
    }

    public void placeReinforcements(
            final Player player, final Territory territory,
            final int armies, final GameState gameState) {
        gameFlowService.requirePhase(gameState, GamePhase.REINFORCEMENT);
        reinforcementService.placeReinforcements(
                player, territory, armies, gameState);
        if (reinforcementService.canCompleteReinforcementPhase(gameState)) {
            gameFlowService.completeReinforcementPhase(gameState);
        }
    }

    public void completeConquest(
            final GameState gameState, final int armies) {
        PendingConquest pending = gameState.getPendingConquest();
        if (pending == null) {
            throw new IllegalStateException("No conquest move is pending");
        }
        Player defender = pending.getDestination().getOwner();
        if (defender == null) {
            throw new IllegalStateException("Conquered territory has no owner");
        }
        attackService.completeConquest(gameState, armies);
        gameLoopService.resolvePostConquestState(defender, gameState);
    }

    public void prepareFortification(final GameState gameState) {
        fortifyService.prepareBoard(gameState);
    }

    public Territory findTerritoryByName(
            final GameState gameState, final String name) {
        return TerritoryService.findTerritoryByName(gameState, name);
    }

    public void endPhase(final GameState gameState) {
        gameFlowService.requireActiveGame(gameState);
        if (gameState.getCurrentPhase() == GamePhase.REINFORCEMENT) {
            if (!reinforcementService
                    .canCompleteReinforcementPhase(gameState)) {
                throw new IllegalStateException(
                    "Place all reinforcements first");
            }
            gameFlowService.completeReinforcementPhase(gameState);
        } else if (gameState.getCurrentPhase() == GamePhase.ATTACK) {
            gameFlowService.completeAttackPhase(gameState);
        } else if (gameState.getCurrentPhase() == GamePhase.FORTIFY) {
            gameFlowService.completeFortifyPhase(gameState);
        } else {
            throw new IllegalStateException(
                    "Complete setup before ending a phase");
        }
    }

    public List<Territory> findAttackableTargets(
            final GameState gameState) {
        return attackService.findAttackableTargets(
                gameState);
    }

    public List<Territory> findValidAttackingTerritories(
            final GameState gameState,
            final Territory target) {
        return attackService.findValidAttackingTerritories(
                gameState, target);
    }

    public int maximumAttackerDice(
            final Territory territory) {
        return attackService.maximumAttackerDice(
                territory);
    }

    public int maximumDefenderDice(
            final Territory territory) {
        return attackService.maximumDefenderDice(
                territory);
    }

    public boolean canAttack(
            final Player player,
            final Territory from,
            final Territory to) {
        return attackService.canAttack(
                player, from, to);
    }

    public BattleResult executeAttackRound(
            final GameState gameState,
            final Territory from,
            final Territory to,
            final int attackerDice,
            final int defenderDice) {
        return attackService.executeAttackRound(
                gameState, from, to, attackerDice, defenderDice);
    }

    public boolean canFortify(
            final GameState gameState,
            final Player player,
            final Territory from,
            final Territory to,
            final int armies) {
        return fortifyService.canFortify(
                gameState, player, from, to, armies);
    }

    public void fortify(
            final GameState gameState,
            final Player player,
            final Territory from,
            final Territory to,
            final int armies) {
        fortifyService.fortify(
                gameState, player, from, to, armies);
    }

    public void skipFortification(
            final GameState gameState) {
        fortifyService.skipFortification(
                gameState);
    }

    public void completeAttackPhase(
            final GameState gameState) {
        gameFlowService.completeAttackPhase(
                gameState);
    }

    public void completeReinforcementPhase(
            final GameState gameState) {
        gameFlowService.completeReinforcementPhase(
                gameState);
    }

    public boolean controlsContinent(
            final Player player,
            final Continent continent,
            final GameState gameState) {
        return reinforcementService.controlsContinent(
                player, continent, gameState);
    }
}

