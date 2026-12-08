package ui;

import service.GameSetupService;
import service.PlayerColor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PlayerSelection {

    private final Map<PlayerColor, String> playersByColor =
            new LinkedHashMap<>();

    public boolean addPlayer(String name, PlayerColor color) {
        if (name == null 
            || name.trim().isEmpty() 
            || color == null
            || playersByColor.containsKey(color)
            || playersByColor.size() >= GameSetupService.MAX_PLAYERS) {
            return false;
        }

        playersByColor.put(color, name.trim());
        return true;
    }

    public void removePlayer(PlayerColor color) {
        playersByColor.remove(color);
    }

    public boolean isColorAvailable(PlayerColor color) {
        return color != null && !playersByColor.containsKey(color);
    }

    public boolean canStartGame() {
        return playersByColor.size() >= GameSetupService.MIN_PLAYERS;
    }

    public int getPlayerCount() {
        return playersByColor.size();
    }

    public List<String> getNames() {
        return List.copyOf(playersByColor.values());
    }

    public List<PlayerColor> getColors() {
        return List.copyOf(playersByColor.keySet());
    }
}

