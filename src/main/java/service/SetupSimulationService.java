package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import model.GamePhase;
import model.GameState;
import model.Player;
import model.SetupStage;
import model.Territory;

public final class SetupSimulationService {

    private final Random random;
    private final TerritoryAssignmentService territoryAssignmentService;
    private final GameSetupService gameSetupService;
    private final ReinforcementService reinforcementService;
    private final GameFlowService gameFlowService;

    public SetupSimulationService() {
        this(new Random());
    }

    public SetupSimulationService(final Random injectedRandom) {
        random = Objects.requireNonNull(injectedRandom, "random");
        territoryAssignmentService = new TerritoryAssignmentService();
        gameSetupService = new GameSetupService(random);
        reinforcementService = new ReinforcementService();
        gameFlowService = new GameFlowService(reinforcementService);
    }

    public GameState createDefaultTwoPlayerGame() {
        return gameSetupService.setupOrchestration(
                List.of("Ada", "Bob"),
                List.of(PlayerColor.BLACK, PlayerColor.WHITE)
        );
    }

    public void simulateTerritorySelection(final GameState gameState) {
        if (gameState.getSetupStage() != SetupStage.TERRITORY_SELECTION) {
            throw new IllegalStateException(
                    "Territory simulation requires territory selection"
            );
        }

        List<Territory> randomTerritories =
                new ArrayList<>(gameState.getTerritories());
        Collections.shuffle(randomTerritories, random);
        for (Territory territory : randomTerritories) {
            territoryAssignmentService.claimTerritory(
                    gameState,
                    gameState.getCurrentPlayer(),
                    territory
            );
        }
        territoryAssignmentService.completeTerritoryDraft(gameState);
    }

    public void simulateInitialArmyPlacement(final GameState gameState) {
        if (gameState.getSetupStage()
                != SetupStage.INITIAL_ARMY_PLACEMENT) {
            throw new IllegalStateException(
                    "Army simulation requires initial army placement"
            );
        }

        int armiesToPlace = gameState.getPlayers().stream()
                .mapToInt(Player::getRemainingArmiesToPlace)
                .sum();
        for (int placedArmies = 0;
             placedArmies < armiesToPlace;
             placedArmies++) {
            Player currentPlayer = gameState.getCurrentPlayer();
            List<Territory> controlledTerritories =
                    currentPlayer.getControlledTerritories();
            if (controlledTerritories.isEmpty()) {
                throw new IllegalStateException(
                        "Setup player must control at least one territory"
                );
            }
            Territory territory = controlledTerritories.get(
                    random.nextInt(controlledTerritories.size())
            );
            gameSetupService.placeInitialArmies(
                    gameState, currentPlayer, territory, 1);
        }
        gameSetupService.completeSetup(gameState);
    }

    public void simulateReinforcementPlacement(final GameState gameState) {
        if (gameState.getCurrentPhase() != GamePhase.REINFORCEMENT) {
            throw new IllegalStateException(
                    "Reinforcement simulation requires reinforcement phase"
            );
        }

        Player currentPlayer = gameState.getCurrentPlayer();
        List<Territory> controlledTerritories =
                currentPlayer.getControlledTerritories();
        if (controlledTerritories.isEmpty()) {
            throw new IllegalStateException(
                    "Current player must control at least one territory"
            );
        }

        int armiesToPlace = currentPlayer.getRemainingArmiesToPlace();
        for (int placedArmies = 0;
             placedArmies < armiesToPlace;
             placedArmies++) {
            Territory territory = controlledTerritories.get(
                    random.nextInt(controlledTerritories.size())
            );
            reinforcementService.placeReinforcements(
                    currentPlayer,
                    territory,
                    1,
                    gameState
            );
        }
        gameFlowService.completeReinforcementPhase(gameState);
    }
}

