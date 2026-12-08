package service;
import model.GameState;
import model.Player;
import model.GamePhase;
import java.util.List;

public class GameLoopService {

    private static final int ONEPLAYERLEFT = 1;
    private static final int INCREMENTOR = 1;
    private final WinnerService winnerService;
    private final EliminationService eliminationService;


    public GameLoopService(
            final WinnerService winnerServiceInput,
            final EliminationService eliminationServiceInput
    ) {
        this.winnerService = winnerServiceInput;
        this.eliminationService = eliminationServiceInput;
    }

    private Player determineNextPlayer(
            final GameState gameState,
            final int index) {
        List<Player> turnOrder = gameState.getTurnOrder();
        if (index < 0) {
            throw new IllegalStateException(
                    "Current player is not in turn order");
        }
        for (int offset = 1; offset <= turnOrder.size(); offset++) {
            Player candidate = turnOrder.get(
                    (index + offset) % turnOrder.size());
            if (gameState.getActivePlayers().contains(candidate)
                    && !candidate.getControlledTerritories().isEmpty()) {
                return candidate;
            }
        }
        throw new IllegalStateException("No player has territories");
    }

    /**
     * Determines if a player has won the game
     */
    private boolean hasPlayerWon(
            final GameState gameState) {

        return winnerService.evaluateWinner(gameState);
    }

    /**
     * Ends turn for a player, moves to next player
     * Prior to move determines the following:
     * - if a player has one the game
     */
    public final void resolveEndOfTurn(final GameState gameState) {
        new GameFlowService().requirePhase(gameState, GamePhase.FORTIFY);
        if (hasPlayerWon(gameState)) {
            return;
        }
        Player currentPlayer = gameState.getCurrentPlayer();
        int currentIndex = gameState.getTurnOrder().indexOf(currentPlayer);
        Player nextPlayer = determineNextPlayer(gameState, currentIndex);
        int armies = new ReinforcementService()
                .calculateTotalReinforcements(nextPlayer, gameState);
        gameState.beginReinforcement(nextPlayer, armies);

    }


    /**
     * determines the state of game postConquest
     * - has a player been eliminated
     * - has a player won the game
     */
    public final void resolvePostConquestState(
            final Player player,
            final GameState gameState) {
        boolean result =
                eliminationService.eliminatePlayerIfNecessary(
                        player, gameState);
        boolean result2 = hasPlayerWon(gameState);
    }
}

