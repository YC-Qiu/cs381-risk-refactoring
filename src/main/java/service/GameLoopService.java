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
         boolean foundNextPlayer = false;
         int nextIndex =  (index + INCREMENTOR) % turnOrder.size();
         while (!foundNextPlayer) {
             Player possiblePlayer = turnOrder.get(nextIndex);
             if (possiblePlayer.getControlledTerritories().isEmpty()) {
                 nextIndex = (nextIndex + INCREMENTOR) % turnOrder.size();
             } else {
                 foundNextPlayer = true;
             }
         }
         return turnOrder.get(nextIndex);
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
        if (hasPlayerWon(gameState)) {
            return;
        }
        Player currentPlayer = gameState.getCurrentPlayer();
        int currentIndex = gameState.getTurnOrder().indexOf(currentPlayer);
        Player nextPlayer = determineNextPlayer(gameState, currentIndex);
        gameState.setCurrentPlayer(nextPlayer);
        gameState.setCurrentPhase(GamePhase.REINFORCEMENT);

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
