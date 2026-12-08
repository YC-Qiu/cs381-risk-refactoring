package ui;

import org.junit.jupiter.api.Test;
import service.PlayerColor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerSelectionTest {

    @Test
    void addPlayerAcceptsValidNameAndUnusedColor() {
        PlayerSelection selection = new PlayerSelection();

        assertTrue(selection.addPlayer(" Alice ", PlayerColor.RED));
        assertEquals(List.of("Alice"), selection.getNames());
        assertEquals(List.of(PlayerColor.RED), selection.getColors());
        assertFalse(selection.isColorAvailable(PlayerColor.RED));
    }

    @Test
    void addPlayerRejectsBlankNameAndDuplicateColor() {
        PlayerSelection selection = new PlayerSelection();

        assertFalse(selection.addPlayer(" ", PlayerColor.BLUE));
        assertTrue(selection.addPlayer("Alice", PlayerColor.BLUE));
        assertFalse(selection.addPlayer("Bob", PlayerColor.BLUE));
        assertEquals(1, selection.getPlayerCount());
    }

    @Test
    void canStartGameRequiresAtLeastTwoPlayers() {
        PlayerSelection selection = new PlayerSelection();

        assertFalse(selection.canStartGame());
        selection.addPlayer("Alice", PlayerColor.RED);
        assertFalse(selection.canStartGame());
        selection.addPlayer("Bob", PlayerColor.BLUE);
        assertTrue(selection.canStartGame());
    }

    @Test
    void removePlayerReleasesSelectedColor() {
        PlayerSelection selection = new PlayerSelection();
        selection.addPlayer("Alice", PlayerColor.GREEN);

        selection.removePlayer(PlayerColor.GREEN);

        assertTrue(selection.isColorAvailable(PlayerColor.GREEN));
        assertEquals(0, selection.getPlayerCount());
    }

    @Test
    void selectedPlayersPreserveJoinOrder() {
        PlayerSelection selection = new PlayerSelection();

        selection.addPlayer("Alice", PlayerColor.YELLOW);
        selection.addPlayer("Bob", PlayerColor.BLACK);
        selection.addPlayer("Carol", PlayerColor.WHITE);

        assertEquals(List.of("Alice", "Bob", "Carol"), selection.getNames());
        assertEquals(
                List.of(
                        PlayerColor.YELLOW,
                        PlayerColor.BLACK,
                        PlayerColor.WHITE),
                selection.getColors()
        );
    }
}

