package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import model.GamePhase;
import model.GameState;
import model.Player;

public class GameFlowServiceTest {

    private final GameFlowService service = new GameFlowService();

    @Test
    void completeReinforcementPhase_movesToAttack() {
        GameState gameState = createGameState(GamePhase.REINFORCEMENT);

        service.completeReinforcementPhase(gameState);

        assertEquals(GamePhase.ATTACK, gameState.getCurrentPhase());
    }

    @Test
    void completeReinforcementPhase_rejectsWrongPhase() {
        GameState gameState = createGameState(GamePhase.ATTACK);

        assertThrows(
                IllegalStateException.class,
                () -> service.completeReinforcementPhase(gameState)
        );
    }

    @Test
    void completeAttackPhase_movesToFortify() {
        GameState gameState = createGameState(GamePhase.ATTACK);

        service.completeAttackPhase(gameState);

        assertEquals(GamePhase.FORTIFY, gameState.getCurrentPhase());
    }

    @Test
    void completeFortifyPhase_endsTurnAndMovesToReinforcement() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        Player nextPlayer = gameState.getTurnOrder().get(1);

        service.completeFortifyPhase(gameState);

        assertSame(nextPlayer, gameState.getCurrentPlayer());
        assertEquals(
                GamePhase.REINFORCEMENT,
                gameState.getCurrentPhase()
        );
        assertEquals(3, nextPlayer.getRemainingArmiesToPlace());
    }

    @Test
    void completeFortifyPhase_rejectsWrongPhase() {
        GameState gameState = createGameState(GamePhase.ATTACK);

        assertThrows(
                IllegalStateException.class,
                () -> service.completeFortifyPhase(gameState)
        );
    }

    @Test
    void completeReinforcementPhase_doesNotAdvanceWhenArmiesRemain() {
        GameState gameState = createGameState(GamePhase.REINFORCEMENT);
        gameState.getCurrentPlayer().setRemainingArmiesToPlace(1);

        service.completeReinforcementPhase(gameState);

        assertEquals(GamePhase.REINFORCEMENT, gameState.getCurrentPhase());
    }

    @Test
    void endTurn_advancesToNextActivePlayer() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        Player nextPlayer = gameState.getTurnOrder().get(1);

        service.endTurn(gameState);

        assertSame(nextPlayer, gameState.getCurrentPlayer());
    }

    @Test
    void endTurn_wrapsToFirstActivePlayer() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        List<Player> turnOrder = gameState.getTurnOrder();
        gameState.setCurrentPlayer(turnOrder.get(turnOrder.size() - 1));

        service.endTurn(gameState);

        assertSame(turnOrder.get(0), gameState.getCurrentPlayer());
    }

    @Test
    void endTurn_skipsEliminatedPlayer() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        List<Player> turnOrder = gameState.getTurnOrder();
        gameState.setActivePlayers(Arrays.asList(
                turnOrder.get(0),
                turnOrder.get(2)
        ));

        service.endTurn(gameState);

        assertSame(turnOrder.get(2), gameState.getCurrentPlayer());
    }

    @Test
    void findNextActivePlayer_rejectsFinishedGame() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        gameState.finishGame(gameState.getCurrentPlayer());

        assertThrows(
                IllegalStateException.class,
                () -> service.findNextActivePlayer(gameState)
        );
    }

    @Test
    void findNextActivePlayer_rejectsEmptyTurnOrderAndActivePlayers() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        gameState.setTurnOrder(new ArrayList<>());
        gameState.setActivePlayers(new ArrayList<>());

        assertThrows(
                IllegalStateException.class,
                () -> service.findNextActivePlayer(gameState)
        );
    }

    @Test
    void findNextActivePlayer_rejectsEmptyTurnOrder() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        gameState.setTurnOrder(new ArrayList<>());

        assertThrows(
                IllegalStateException.class,
                () -> service.findNextActivePlayer(gameState)
        );
    }

    @Test
    void findNextActivePlayer_rejectsEmptyActivePlayers() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        gameState.setActivePlayers(new ArrayList<>());

        assertThrows(
                IllegalStateException.class,
                () -> service.findNextActivePlayer(gameState)
        );
    }

    @Test
    void findNextActivePlayer_rejectsCurrentPlayerMissingFromTurnOrder() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        Player outsider = createPlayer(99, "Outsider", PlayerColor.WHITE);
        gameState.setCurrentPlayer(outsider);

        assertThrows(
                IllegalStateException.class,
                () -> service.findNextActivePlayer(gameState)
        );
    }

    @Test
    void findNextActivePlayer_rejectsWhenNoActivePlayerIsInTurnOrder() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        Player outsider = createPlayer(99, "Outsider", PlayerColor.WHITE);
        gameState.setActivePlayers(List.of(outsider));

        assertThrows(
                IllegalStateException.class,
                () -> service.findNextActivePlayer(gameState)
        );
    }

    @Test
    void findNextActivePlayer_wrapsAllTheWayToCurrentPlayerWhenNeeded() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        Player currentPlayer = gameState.getCurrentPlayer();
        gameState.setActivePlayers(List.of(currentPlayer));

        assertSame(
                currentPlayer,
                service.findNextActivePlayer(gameState)
        );
    }

    @Test
    void requirePhase_rejectsWrongPhase() {
        GameState gameState = createGameState(GamePhase.ATTACK);

        assertThrows(
                IllegalStateException.class,
                () -> service.requirePhase(
                        gameState,
                        GamePhase.REINFORCEMENT
                )
        );
    }

    @Test
    void requirePhase_rejectsFinishedGameBeforePhaseCheck() {
        GameState gameState = createGameState(GamePhase.REINFORCEMENT);
        gameState.finishGame(gameState.getCurrentPlayer());

        assertThrows(
                IllegalStateException.class,
                () -> service.requirePhase(
                        gameState,
                        GamePhase.REINFORCEMENT
                )
        );
    }

    @Test
    void requireActiveGame_rejectsFinishedGame() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        gameState.finishGame(gameState.getCurrentPlayer());

        assertThrows(
                IllegalStateException.class,
                () -> service.requireActiveGame(gameState)
        );
    }

    @Test
    void invalidPhaseTransition_isRejected() {
        GameState gameState = createGameState(GamePhase.REINFORCEMENT);

        assertThrows(
                IllegalStateException.class,
                () -> service.completeAttackPhase(gameState)
        );
        assertEquals(
                GamePhase.REINFORCEMENT,
                gameState.getCurrentPhase()
        );
    }

    @Test
    void beginTurn_startsReinforcementProcessing() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        Player currentPlayer = gameState.getCurrentPlayer();

        service.beginTurn(gameState);

        assertEquals(
                GamePhase.REINFORCEMENT,
                gameState.getCurrentPhase()
        );
        assertEquals(3, currentPlayer.getRemainingArmiesToPlace());
    }

    @Test
    void beginTurn_startsReinforcementProcessingFromSetup() {
        GameState gameState = createGameState(GamePhase.SETUP);
        Player currentPlayer = gameState.getCurrentPlayer();

        service.beginTurn(gameState);

        assertEquals(
                GamePhase.REINFORCEMENT,
                gameState.getCurrentPhase()
        );
        assertEquals(3, currentPlayer.getRemainingArmiesToPlace());
    }

    @Test
    void beginTurn_rejectsAttackPhase() {
        GameState gameState = createGameState(GamePhase.ATTACK);

        assertThrows(
                IllegalStateException.class,
                () -> service.beginTurn(gameState)
        );
    }

    @Test
    void beginTurn_rejectsDisallowedPhaseEvenWhenGameIsActive() {
        GameState gameState = createGameState(GamePhase.ATTACK);

        assertThrows(
                IllegalStateException.class,
                () -> service.beginTurn(gameState)
        );
    }

    @Test
    void beginTurn_rejectsNullCurrentPlayer() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        gameState.setCurrentPlayer(null);

        assertThrows(
                IllegalStateException.class,
                () -> service.beginTurn(gameState)
        );
    }

    @Test
    void beginTurn_rejectsCurrentPlayerNotInActivePlayers() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        List<Player> turnOrder = gameState.getTurnOrder();
        gameState.setActivePlayers(Arrays.asList(
                turnOrder.get(1),
                turnOrder.get(2)
        ));

        assertThrows(
                IllegalStateException.class,
                () -> service.beginTurn(gameState)
        );
    }

    @Test
    void beginTurn_rejectsAttackPhaseBeforeReinforcementServiceRuns() {
        GameFlowService flowService = new GameFlowService(
                new ReinforcementService() {
                    @Override
                    public void startReinforcementPhase(
                            final GameState gameState
                    ) {
                        // no-op to isolate the phase guard in GameFlowService
                    }
                }
        );
        GameState gameState = createGameState(GamePhase.ATTACK);

        assertThrows(
                IllegalStateException.class,
                () -> flowService.beginTurn(gameState)
        );
    }

    @Test
    void beginTurn_rejectsCurrentPlayerMissingFromTurnOrder() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        Player outsider = createPlayer(99, "Outsider", PlayerColor.WHITE);
        gameState.setCurrentPlayer(outsider);

        assertThrows(
                IllegalStateException.class,
                () -> service.beginTurn(gameState)
        );
    }

    @Test
    void beginTurn_rejectsFinishedGameBeforePhaseCheck() {
        GameState gameState = createGameState(GamePhase.FORTIFY);
        gameState.finishGame(gameState.getCurrentPlayer());

        assertThrows(
                IllegalStateException.class,
                () -> service.beginTurn(gameState)
        );
    }

    @Test
    void requireActiveGame_rejectsEndgamePhase() {
        GameState gameState = createGameState(GamePhase.ENDGAME);

        assertThrows(
                IllegalStateException.class,
                () -> service.requireActiveGame(gameState)
        );
    }

    private GameState createGameState(final GamePhase phase) {
        Player playerOne = createPlayer(1, "One", PlayerColor.RED);
        Player playerTwo = createPlayer(2, "Two", PlayerColor.BLUE);
        Player playerThree = createPlayer(3, "Three", PlayerColor.GREEN);
        List<Player> players = Arrays.asList(
                playerOne,
                playerTwo,
                playerThree
        );
        GameState gameState = new GameState();
        gameState.setPlayers(players);
        gameState.setTurnOrder(players);
        gameState.setActivePlayers(players);
        gameState.setCurrentPlayer(playerOne);
        gameState.setCurrentPhase(phase == GamePhase.ENDGAME
                ? GamePhase.ATTACK : phase);
        if (phase == GamePhase.ENDGAME) {
            gameState.finishGame(gameState.getCurrentPlayer());
        }
        return gameState;
    }

    private Player createPlayer(
            final int id,
            final String name,
            final PlayerColor color
    ) {
        return new Player(id, name, color, 0, new ArrayList<>());
    }
}

