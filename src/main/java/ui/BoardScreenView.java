package ui;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import model.Continent;
import model.GamePhase;
import model.Player;
import service.LocaleService;
import service.PlayerColor;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class BoardScreenView {

    private static final int GAMEPLAY_MESSAGE_CAPACITY = 5;
    private final Map<GamePhase, Label> phaseLabels =
            new EnumMap<>(GamePhase.class);
    private final Map<Continent, Label> continentLabels =
            new EnumMap<>(Continent.class);
    private final Map<Player, Label> playerLabels = new HashMap<>();
    private final GameplayMessageLog gameplayMessages =
            new GameplayMessageLog(GAMEPLAY_MESSAGE_CAPACITY);
    private final VBox messageList = new VBox(8);
    private final Label transitionBanner = createTransitionBanner();
    private FadeTransition bannerFade;

    VBox createPhaseFlow(final Button endPhaseButton) {
        Label title = createSidePanelTitle(
                LocaleService.getString("BoardScreen.TurnPhase")
        );
        VBox phaseItems = new VBox(10);
        addPhaseItem(
                phaseItems,
                GamePhase.REINFORCEMENT,
                LocaleService.getString("BoardScreen.OneReinforcement")
        );
        addPhaseItem(phaseItems, GamePhase.ATTACK,
                LocaleService.getString("BoardScreen.phaseAddAttack"));
        addPhaseItem(phaseItems, GamePhase.FORTIFY,
                LocaleService.getString("BoardScreen.phaseAddFortify"));

        GridPane continentTable = createContinentBonusTable();
        VBox panel = new VBox(
                14,
                title,
                phaseItems,
                endPhaseButton,
                continentTable
        );
        panel.setPadding(new Insets(16, 10, 12, 12));
        panel.setPrefWidth(190);
        panel.setMinWidth(190);
        panel.setMaxWidth(190);
        panel.setStyle("-fx-background-color: #201609;"
                + " -fx-border-color: transparent #5b3517 transparent"
                + " transparent;"
                + " -fx-border-width: 0 2 0 0;");
        return panel;
    }

    VBox createMessagePanel() {
        Label title = createSidePanelTitle(
                LocaleService.getString("BoardScreen.PanelTitleMsg")
        );
        VBox panel = new VBox(9, title, messageList);
        panel.setPadding(new Insets(14, 9, 10, 9));
        panel.setPrefWidth(205);
        panel.setMinWidth(205);
        panel.setMaxWidth(205);
        panel.setStyle("-fx-background-color: #201609;"
                + " -fx-border-color: transparent transparent transparent"
                + " #5b3517;"
                + " -fx-border-width: 0 0 0 2;");
        return panel;
    }

    Label getTransitionBanner() {
        return transitionBanner;
    }

    HBox createPlayerRoster(final List<Player> players) {
        Label title = new Label(
                LocaleService.getString("BoardScreen.Players")
        );
        title.setStyle("-fx-text-fill: #f2c94c;"
                + " -fx-font-size: 12px;"
                + " -fx-font-weight: bold;");
        HBox roster = new HBox(8, title);
        roster.setAlignment(Pos.CENTER);
        roster.setMaxWidth(Double.MAX_VALUE);
        for (Player player : players) {
            Label playerLabel = new Label(player.getName());
            playerLabel.setAlignment(Pos.CENTER);
            playerLabel.setMinWidth(72);
            playerLabels.put(player, playerLabel);
            roster.getChildren().add(playerLabel);
        }
        return roster;
    }

    HBox createSelectionBar(final Label selectionLabel) {
        HBox selectionBar = new HBox(selectionLabel);
        selectionBar.setAlignment(Pos.CENTER);
        selectionBar.setPadding(new Insets(8, 12, 10, 12));
        selectionBar.setStyle("-fx-background-color: #171006;");
        return selectionBar;
    }

    void resizeNavigationButton(
            final Button button,
            final double width
    ) {
        button.setMinSize(width, 42);
        button.setPrefSize(width, 42);
        button.setMaxSize(width, 42);
    }

    void refreshPhase(final GamePhase currentPhase) {
        phaseLabels.forEach((phase, label) -> {
            boolean active = phase == currentPhase;
            label.setStyle(active
                    ? "-fx-background-color: #f2c94c;"
                            + " -fx-background-radius: 8;"
                            + " -fx-text-fill: #211507;"
                            + " -fx-font-size: 16px;"
                            + " -fx-font-weight: bold;"
                            + " -fx-padding: 12 10;"
                    : "-fx-background-color: rgba(91, 53, 23, 0.42);"
                            + " -fx-background-radius: 8;"
                            + " -fx-text-fill: rgba(245, 222, 172, 0.58);"
                            + " -fx-font-size: 12px;"
                            + " -fx-padding: 9 10;");
        });
    }

    void refreshPlayers(final Player currentPlayer) {
        playerLabels.forEach((player, label) -> label.setStyle(
                playerLabelStyle(player, player == currentPlayer)
        ));
    }

    void refreshContinentBonuses(final List<Continent> contributors) {
        continentLabels.forEach((continent, label) -> {
            boolean active = contributors.contains(continent);
            label.setStyle(continentBonusCellStyle(active));
        });
    }

    void publishMessage(final String message) {
        gameplayMessages.add(message);
        messageList.getChildren().clear();
        for (String retainedMessage : gameplayMessages.getMessages()) {
            Label messageLabel = new Label(retainedMessage);
            messageLabel.setWrapText(true);
            messageLabel.setMaxWidth(Double.MAX_VALUE);
            messageLabel.setStyle(
                    "-fx-background-color: rgba(91, 53, 23, 0.48);"
                            + " -fx-background-radius: 7;"
                            + " -fx-text-fill: #f5deac;"
                            + " -fx-font-size: 10px;"
                            + " -fx-padding: 6;"
            );
            messageList.getChildren().add(messageLabel);
        }
    }

    void showPlayerTransition(final Player currentPlayer) {
        if (bannerFade != null) {
            bannerFade.stop();
        }
        transitionBanner.setText(currentPlayer.getName()
                + LocaleService.getString("BoardScreen.PlayersTurn"));
        transitionBanner.setOpacity(0);
        transitionBanner.setVisible(true);
        FadeTransition fade = new FadeTransition(
                Duration.seconds(1),
                transitionBanner
        );
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setCycleCount(2);
        fade.setAutoReverse(true);
        fade.setOnFinished(
                event -> transitionBanner.setVisible(false)
        );
        bannerFade = fade;
        fade.playFromStart();
    }

    private GridPane createContinentBonusTable() {
        GridPane table = new GridPane();
        table.setMaxSize(
                javafx.scene.layout.Region.USE_PREF_SIZE,
                javafx.scene.layout.Region.USE_PREF_SIZE
        );
        table.setMouseTransparent(true);
        table.setStyle("-fx-background-color: rgba(245, 222, 172, 0.94);"
                + " -fx-border-color: #5b3517;"
                + " -fx-border-width: 2;"
                + " -fx-background-radius: 6;"
                + " -fx-border-radius: 6;"
                + " -fx-padding: 6;");

        Label title = createContinentBonusCell(
                LocaleService.getString("BoardScreen.ContinentBonus"),
                true,
                128
        );
        GridPane.setColumnSpan(title, 2);
        table.add(title, 0, 0);

        Continent[] continents = {
            Continent.ASIA,
            Continent.EUROPE,
            Continent.NORTH_AMERICA,
            Continent.SOUTH_AMERICA,
            Continent.AUSTRALIA,
            Continent.AFRICA
        };
        String[] names = {
            LocaleService.getString("BoardScreen.Asia"),
            LocaleService.getString("BoardScreen.Europe"),
            LocaleService.getString("BoardScreen.NorthAmerica"),
            LocaleService.getString("BoardScreen.SouthAmerica"),
            LocaleService.getString("BoardScreen.Australia"),
            LocaleService.getString("BoardScreen.Africa")
        };
        String[] bonuses = {"7", "5", "5", "2", "2", "3"};
        for (int index = 0; index < continents.length; index++) {
            Label continentLabel = createContinentBonusCell(
                    names[index],
                    false,
                    92
            );
            continentLabels.put(continents[index], continentLabel);
            table.add(continentLabel, 0, index + 1);
            table.add(
                    createContinentBonusCell(
                            bonuses[index],
                            false,
                            36
                    ),
                    1,
                    index + 1
            );
        }
        return table;
    }

    private Label createContinentBonusCell(
            final String text,
            final boolean heading,
            final double width
    ) {
        Label cell = new Label(text);
        cell.setMinWidth(width);
        cell.setPrefWidth(width);
        cell.setMaxWidth(width);
        cell.setAlignment(Pos.CENTER);
        cell.setStyle("-fx-text-fill: #2b1809;"
                + " -fx-font-size: " + (heading ? "9px;" : "10px;")
                + " -fx-font-weight: "
                + (heading ? "bold;" : "normal;")
                + " -fx-padding: 3 7;"
                + " -fx-border-color: transparent transparent #8a6238"
                + " transparent;"
                + " -fx-border-width: 0 0 1 0;");
        return cell;
    }

    private void addPhaseItem(
            final VBox phaseItems,
            final GamePhase phase,
            final String text
    ) {
        Label phaseLabel = new Label(text);
        phaseLabel.setMaxWidth(Double.MAX_VALUE);
        phaseLabel.setAlignment(Pos.CENTER_LEFT);
        phaseLabels.put(phase, phaseLabel);
        phaseItems.getChildren().add(phaseLabel);
    }

    private Label createSidePanelTitle(final String text) {
        Label title = new Label(text);
        title.setMaxWidth(Double.MAX_VALUE);
        title.setAlignment(Pos.CENTER);
        title.setStyle("-fx-text-fill: #f2c94c;"
                + " -fx-font-size: 13px;"
                + " -fx-font-weight: bold;"
                + " -fx-padding: 0 0 6 0;");
        return title;
    }

    private Label createTransitionBanner() {
        Label banner = new Label();
        banner.setVisible(false);
        banner.setManaged(false);
        banner.setMouseTransparent(true);
        banner.setStyle("-fx-background-color: rgba(242, 201, 76, 0.96);"
                + " -fx-background-radius: 16;"
                + " -fx-text-fill: #211507;"
                + " -fx-font-size: 18px;"
                + " -fx-font-weight: bold;"
                + " -fx-padding: 10 28;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55),"
                + " 12, 0.25, 0, 3);");
        return banner;
    }

    private String continentBonusCellStyle(final boolean active) {
        return "-fx-text-fill: " + (active ? "#211507;" : "#2b1809;")
                + " -fx-background-color: "
                + (active ? "#f2c94c;" : "transparent;")
                + " -fx-font-size: 10px;"
                + " -fx-font-weight: " + (active ? "bold;" : "normal;")
                + " -fx-padding: 3 7;"
                + " -fx-border-color: transparent transparent #8a6238"
                + " transparent;"
                + " -fx-border-width: 0 0 1 0;";
    }

    private String playerLabelStyle(
            final Player player,
            final boolean active
    ) {
        return "-fx-background-color: " + playerColor(player.getColor()) + ";"
                + " -fx-background-radius: 8;"
                + " -fx-border-radius: 8;"
                + " -fx-border-color: "
                + (active ? "#f2c94c;" : "rgba(255,255,255,0.35);")
                + " -fx-border-width: " + (active ? "3;" : "1;")
                + " -fx-text-fill: " + playerTextColor(player.getColor()) + ";"
                + " -fx-font-size: " + (active ? "14px;" : "12px;")
                + " -fx-font-weight: bold;"
                + " -fx-padding: " + (active ? "7 12;" : "5 10;")
                + " -fx-opacity: " + (active ? "1;" : "0.58;");
    }

    private String playerColor(final PlayerColor color) {
        switch (color) {
            case BLUE:
                return "#2f80ed";
            case RED:
                return "#d32f2f";
            case YELLOW:
                return "#f6cf45";
            case GREEN:
                return "#27ae60";
            case BLACK:
                return "#2d3436";
            case WHITE:
                return "#f5f5f5";
            default:
                throw new IllegalStateException(
                        "Unsupported player color: " + color
                );
        }
    }

    private String playerTextColor(final PlayerColor color) {
        return color == PlayerColor.YELLOW || color == PlayerColor.WHITE
                ? "#211507"
                : "white";
    }
}

