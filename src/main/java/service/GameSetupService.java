package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

import model.GamePhase;
import model.GameState;
import model.Player;
import model.SetupStage;
import model.Territory;

public class GameSetupService {

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 6;
    private static final int MAX_NAME_LENGTH = 15;
    private static final int STARTING_ARMY_BASE = 50;
    private static final int ARMIES_REMOVED_PER_ADDITIONAL_PLAYER = 5;
    private List<Player> players = new ArrayList<>();
    private final Random random;
    private final ReinforcementService reinforcementService;

    public GameSetupService() {
        this(new Random(), new ReinforcementService());
    }

    public GameSetupService(final Random injectedRandom) {
        this(injectedRandom, new ReinforcementService());
    }

    public GameSetupService(
            final Random injectedRandom,
            final ReinforcementService injectedReinforcementService
    ) {
        this.random = Objects.requireNonNull(injectedRandom, "random");
        this.reinforcementService = Objects.requireNonNull(
                injectedReinforcementService,
                "reinforcementService"
        );
    }

    public final void validatePlayerCount(final int playerCount) {
        if (playerCount < MIN_PLAYERS || playerCount > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "Player count must be between " + MIN_PLAYERS
                    + " and " + MAX_PLAYERS
                    + ", but got: " + playerCount
            );
        }
    }

    public final void validateUniqueColors(final List<PlayerColor> colors) {
        Set<PlayerColor> uniqueColors = new HashSet<>(colors);
        if (uniqueColors.size() != colors.size()) {
            throw new IllegalArgumentException(
                    "Not all colors are unique. Expected " + uniqueColors.size()
                    + " unique colors, but received "
                    + colors.size() + ".");
        }
    }

    public final void validateUniqueNames(final List<String> names) {
        Set<String> uniqueNames = new HashSet<>(names);
        if (uniqueNames.size() != names.size()) {
            throw new IllegalArgumentException(
                    "Not all names are unique. Unable to validate uniqueness."
            );
        }
    }

    public final void validateNameProperties(final List<String> names) {
        for (String name : names) {
            if (name.length() > MAX_NAME_LENGTH) {
                throw new IllegalArgumentException(
                        "Max name length exceeded."
                        + " Unable to validate properties."
                );
            }
        }
    }

    public final List<Player> getPlayers() {
        return List.copyOf(players);
    }

    public final void createPlayers(
            final List<String> names,
            final List<PlayerColor> colors
    ) {
        if (names.size() != colors.size()) {
            throw new IllegalArgumentException(
                    "Size of name list (" + names.size()
                    + ") and color list (" + colors.size()
                    + ") differ.");
        }
        int numberOfPlayers = names.size();
        validatePlayerCount(numberOfPlayers);
        validateUniqueColors(colors);
        validateNameProperties(names);
        validateUniqueNames(names);
        players.clear();
        for (int i = 0; i < numberOfPlayers; i++) {
            players.add(new Player(i,
                    names.get(i),
                    colors.get(i),
                    0, new ArrayList<>()));
        }
    }

    public final void initializeTurnOrder(final GameState gameState) {
        if (!gameState.getTurnOrder().isEmpty()) {
            return;
        }
        List<Player> playersTurnOrder =
                new ArrayList<>(gameState.getPlayers());
        Collections.shuffle(playersTurnOrder, random);
        gameState.setTurnOrder(playersTurnOrder);
    }

    public final void initializeTerritoryDraft(final GameState gameState) {
        if (gameState.getTurnOrder().isEmpty()) {
            throw new IllegalStateException(
                    "Turn order must be initialized before territory draft"
            );
        }

        TerritoryAdjacencyService adjacencyService =
                new TerritoryAdjacencyService();
        List<Territory> territories =
                adjacencyService.createAllTerritories();

        gameState.setTerritories(territories);
        gameState.setCurrentPlayer(gameState.getTurnOrder().get(0));
        gameState.setCurrentPhase(GamePhase.SETUP);
        gameState.setSetupStage(SetupStage.TERRITORY_SELECTION);
    }

    public final int calculateInitialArmyTotal(final int playerCount) {
        validatePlayerCount(playerCount);
        return STARTING_ARMY_BASE
                - playerCount * ARMIES_REMOVED_PER_ADDITIONAL_PLAYER;
    }

    public final void initializeRemainingSetupArmies(
            final GameState gameState
    ) {
        List<Player> gamePlayers = gameState.getPlayers();
        int startingArmyTotal =
                calculateInitialArmyTotal(gamePlayers.size());
        for (Player player : gamePlayers) {
            int remainingArmies = startingArmyTotal
                    - player.getControlledTerritoryCount();
            player.setRemainingArmiesToPlace(Math.max(0, remainingArmies));
        }
    }

    public final boolean canPlaceInitialArmies(
            final GameState gameState,
            final Player player,
            final Territory territory,
            final int armies
    ) {
        return gameState.getCurrentPhase() == GamePhase.SETUP
                && gameState.getSetupStage()
                == SetupStage.INITIAL_ARMY_PLACEMENT
                && gameState.getCurrentPlayer() == player
                && gameState.getTerritories().contains(territory)
                && territory.getOwner() == player
                && armies > 0
                && armies <= player.getRemainingArmiesToPlace();
    }

    public final void placeInitialArmies(
            final GameState gameState,
            final Player player,
            final Territory territory,
            final int armies
    ) {
        if (!canPlaceInitialArmies(
                gameState, player, territory, armies)) {
            throw new IllegalArgumentException(
                    "Initial armies cannot be placed on this territory"
            );
        }

        territory.setArmyCount(territory.getArmyCount() + armies);
        player.setRemainingArmiesToPlace(
                player.getRemainingArmiesToPlace() - armies
        );

        if (!isInitialArmyPlacementComplete(gameState)) {
            gameState.setCurrentPlayer(findNextSetupPlayer(gameState));
        }
    }

    public final boolean isInitialArmyPlacementComplete(
            final GameState gameState
    ) {
        return gameState.getPlayers().stream().allMatch(
                player -> player.getRemainingArmiesToPlace() == 0
        );
    }

    public final Player findNextSetupPlayer(final GameState gameState) {
        List<Player> playersTurnOrder = gameState.getTurnOrder();
        int currentPlayerIndex =
                playersTurnOrder.indexOf(gameState.getCurrentPlayer());
        if (currentPlayerIndex < 0) {
            throw new IllegalStateException(
                    "Current player must be in the setup turn order"
            );
        }

        for (int offset = 1; offset <= playersTurnOrder.size(); offset++) {
            int nextPlayerIndex =
                    (currentPlayerIndex + offset) % playersTurnOrder.size();
            Player nextPlayer = playersTurnOrder.get(nextPlayerIndex);
            if (nextPlayer.getRemainingArmiesToPlace() > 0) {
                return nextPlayer;
            }
        }
        throw new IllegalStateException(
                "No setup player has armies remaining"
        );
    }

    public final void completeSetup(final GameState gameState) {
        if (gameState.getCurrentPhase() != GamePhase.SETUP
                || gameState.getSetupStage()
                != SetupStage.INITIAL_ARMY_PLACEMENT
                || !isInitialArmyPlacementComplete(gameState)) {
            throw new IllegalStateException(
                    "Setup cannot complete while armies remain to be placed"
            );
        }

        Player firstActivePlayer = gameState.getTurnOrder().stream()
                .filter(gameState.getActivePlayers()::contains)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Setup requires an active player in the turn order"
                ));
        int armies = reinforcementService.calculateTotalReinforcements(
                firstActivePlayer, gameState);
        gameState.beginReinforcement(firstActivePlayer, armies);
    }

    public final GameState createNewGame(
            final List<String> names,
            final List<PlayerColor> colors
    ) {
        GameState gameState = new GameState();
        createPlayers(names, colors);
        gameState.setPlayers(getPlayers());
        gameState.setActivePlayers(getPlayers());
        initializeTurnOrder(gameState);
        initializeTerritoryDraft(gameState);

        return gameState;
    }

    public final GameState setupOrchestration(
            final List<String> preNames,
            final List<PlayerColor> colors
    ) {
        return createNewGame(preNames, colors);
    }
}

