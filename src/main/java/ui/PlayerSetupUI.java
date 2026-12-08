package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.GameState;
import service.GameSetupService;
import controller.GameController;
import service.LocaleService;
import service.PlayerColor;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class PlayerSetupUI {

    private static final double COLOR_BUTTON_SIZE = 92;
    private static final double POPUP_WIDTH = 600;
    private static final double POPUP_HEIGHT = 448;
    private static final String BUTTON_STYLESHEET =
            "/ui/styles/buttons.css";
    private final GameController controller;

    public PlayerSetupUI() {
        this(Main.createGameController());
    }

    public PlayerSetupUI(GameController injectedController) {
        controller = java.util.Objects.requireNonNull(injectedController);
    }

    PlayerSetupUI(GameSetupService setup) {
        this(Main.createGameController(setup,
                new service.TerritoryAssignmentService(),
                new service.ReinforcementService()));
    }

    public Scene createScene(Stage stage,
                             Supplier<Scene> backSceneSupplier,
                             Consumer<GameState> startGameAction) {
        PlayerSelection selection = new PlayerSelection();
        Map<PlayerColor, Button> colorButtons =
                new EnumMap<>(PlayerColor.class);
        Map<PlayerColor, Label> playerLabels = new EnumMap<>(PlayerColor.class);

        Label title = new Label(
                LocaleService.getString("PlayerSetupUI.ChoosePlayers")
        );
        title.setStyle("-fx-font-size: 36px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: white;");

        Label instructions =
                new Label(
                        LocaleService.getString("PlayerSetupUI.Instructions"));
        instructions.setStyle("-fx-font-size: 15px;"
                + " -fx-text-fill: rgba(255,255,255,0.82);");

        GridPane colorGrid = new GridPane();
        colorGrid.setAlignment(Pos.CENTER);
        colorGrid.setHgap(28);
        colorGrid.setVgap(20);

        PlayerColor[] colors = PlayerColor.values();
        for (int index = 0; index < colors.length; index++) {
            PlayerColor color = colors[index];
            Button colorButton = createColorButton(color);
            Label playerLabel = new Label(displayName(color));
            playerLabel.setAlignment(Pos.CENTER);
            playerLabel.setMinWidth(130);
            playerLabel.setStyle("-fx-font-size: 13px;"
                    + " -fx-font-weight: bold;"
                    + " -fx-text-fill: white;");

            VBox colorOption = new VBox(8, colorButton, playerLabel);
            colorOption.setAlignment(Pos.CENTER);
            colorGrid.add(colorOption, index % 3, index / 3);

            colorButtons.put(color, colorButton);
            playerLabels.put(color, playerLabel);
        }

        Label playerCountLabel = new Label();
        playerCountLabel.setStyle("-fx-font-size: 14px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: white;");

        Button backButton = new Button(
                LocaleService.getString("PlayerSetupUI.Back")
        );
        backButton.setStyle(secondaryButtonStyle());
        backButton.setOnAction(event ->
                stage.setScene(backSceneSupplier.get()));

        Button startButton = new Button(
                LocaleService.getString("PlayerSetupUI.StartNext")
        );
        startButton.setStyle(primaryButtonStyle());
        startButton.setDisable(true);

        Runnable refreshSelection = () -> {
            playerCountLabel.setText(selection.getPlayerCount() + " / "
                    + GameSetupService.MAX_PLAYERS
                    + LocaleService.getString("PlayerSetupUI.PlayersSelected"));
            startButton.setDisable(!selection.canStartGame());
        };

        colorButtons.forEach((color, button) -> button.setOnAction(event ->
                showNamePopup(stage, color, name -> {
                    if (selection.addPlayer(name, color)) {
                        button.setDisable(true);
                        button.setOpacity(0.55);
                        playerLabels.get(color).setText(name.trim());
                        refreshSelection.run();
                    }
                })));

        startButton.setOnAction(event -> {
            try {
                GameState gameState = controller.createNewGame(
                        selection.getNames(),
                        selection.getColors());
                startGameAction.accept(gameState);
            } catch (IllegalArgumentException exception) {
                showErrorPopup(stage, exception.getMessage());
            }
        });

        HBox navigation = new HBox(18, backButton, startButton);
        navigation.setAlignment(Pos.CENTER);

        VBox card = new VBox(
                18,
                title,
                instructions,
                colorGrid,
                playerCountLabel,
                navigation);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28, 48, 30, 48));
        card.setMaxWidth(620);
        card.setStyle("-fx-background-color: rgba(8, 18, 32, 0.88);"
                + " -fx-background-radius: 26;"
                + " -fx-border-color: rgba(255,255,255,0.25);"
                + " -fx-border-radius: 26;"
                + " -fx-border-width: 1;");

        refreshSelection.run();
        return new Scene(createBackground(card), 1280, 720);
    }

    private Button createColorButton(PlayerColor color) {
        Button button = new Button();
        button.setAccessibleText(
                LocaleService.getString("PlayerSetupUI.Choose")
                + displayName(color));
        button.setMinSize(COLOR_BUTTON_SIZE, COLOR_BUTTON_SIZE);
        button.setPrefSize(COLOR_BUTTON_SIZE, COLOR_BUTTON_SIZE);
        button.setMaxSize(COLOR_BUTTON_SIZE, COLOR_BUTTON_SIZE);
        button.setStyle("-fx-background-color: " + colorHex(color) + ";"
                + " -fx-background-radius: 18;"
                + " -fx-border-radius: 18;"
                + " -fx-border-color: rgba(255,255,255,0.85);"
                + " -fx-border-width: 3;"
                + " -fx-cursor: hand;");
        return button;
    }

    private void showNamePopup(Stage ownerStage,
                               PlayerColor color,
                               Consumer<String> submitAction) {
        Stage popup = createPopupStage(ownerStage);

        Label title = new Label(
                LocaleService.getString("PlayerSetupUI.JoinAs")
                + displayName(color));
        title.setStyle("-fx-font-size: 28px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: white;");

        Label prompt = new Label(
                LocaleService.getString("PlayerSetupUI.EnterName"));
        prompt.setStyle("-fx-font-size: 14px;"
                + " -fx-text-fill: rgba(255,255,255,0.88);");

        TextField nameField = new TextField();
        nameField.setPromptText(
                LocaleService.getString("PlayerSetupUI.PlayerName"));
        nameField.setMaxWidth(320);
        nameField.setStyle("-fx-font-size: 15px; -fx-padding: 10 14;");

        Button cancelButton = new Button(
                LocaleService.getString("PlayerSetupUI.Cancel"));
        configurePopupButton(cancelButton);
        cancelButton.setOnAction(event -> popup.close());

        Button joinButton = new Button(
                LocaleService.getString("PlayerSetupUI.Join"));
        configurePopupButton(joinButton);
        joinButton.setDisable(true);

        Runnable submit = () -> {
            String name = nameField.getText();
            if (!name.trim().isEmpty()) {
                submitAction.accept(name);
                popup.close();
            }
        };
        joinButton.setOnAction(event -> submit.run());
        nameField.setOnAction(event -> submit.run());
        nameField.textProperty().addListener((observable, oldValue, newValue) ->
                joinButton.setDisable(
                        newValue.trim().isEmpty()));

        HBox buttons = new HBox(14, cancelButton, joinButton);
        buttons.setAlignment(Pos.CENTER);

        VBox content = new VBox(18, title, prompt, nameField, buttons);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(30));
        popup.setScene(createPopupScene(content));
        popup.setOnShown(event -> nameField.requestFocus());
        popup.showAndWait();
    }

    private void showErrorPopup(Stage ownerStage, String message) {
        Stage popup = createPopupStage(ownerStage);

        Label title = new Label(
                LocaleService.getString("PlayerSetupUI.UnableToStart"));
        title.setStyle("-fx-font-size: 28px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: white;");

        Label content = new Label(message);
        content.setWrapText(true);
        content.setMaxWidth(360);
        content.setStyle("-fx-font-size: 14px;"
                + " -fx-text-fill: rgba(255,255,255,0.88);");

        Button okButton = new Button(
                LocaleService.getString("PlayerSetupUI.OK"));
        configurePopupButton(okButton);
        okButton.setOnAction(event -> popup.close());

        VBox contentBox = new VBox(18, title, content, okButton);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(30));
        popup.setScene(createPopupScene(contentBox));
        popup.showAndWait();
    }

    private Stage createPopupStage(Stage ownerStage) {
        Stage popup = new Stage(StageStyle.TRANSPARENT);
        popup.initOwner(ownerStage);
        popup.initModality(Modality.WINDOW_MODAL);
        popup.setResizable(false);
        return popup;
    }

    private Scene createPopupScene(VBox content) {
        StackPane root = new StackPane();
        root.setPrefSize(POPUP_WIDTH, POPUP_HEIGHT);

        URL backgroundUrl = getClass().getResource("/ui/images/pop-up-bg.png");

        ImageView background = new ImageView(
                new Image(backgroundUrl.toExternalForm()));
        background.setFitWidth(POPUP_WIDTH);
        background.setFitHeight(POPUP_HEIGHT);
        background.setMouseTransparent(true);
        root.getChildren().add(background);

        StackPane popupFrame = new StackPane();
        popupFrame.getStyleClass().add("image-popup-frame");
        popupFrame.setMouseTransparent(true);
        root.getChildren().add(popupFrame);

        root.getChildren().add(content);
        Scene scene = new Scene(root, POPUP_WIDTH, POPUP_HEIGHT);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(
                getClass().getResource(BUTTON_STYLESHEET).toExternalForm());
        return scene;
    }

    private void configurePopupButton(Button button) {
        button.getStyleClass().add("image-popup-button");
        button.setMinSize(180, 60);
        button.setPrefSize(180, 60);
        button.setEffect(new ColorAdjust(-0.04, 0.14, -0.03, 0.08));
    }

    private StackPane createBackground(VBox card) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient("
                + "to bottom right, #09111f, #173553 45%, #06101d);");

        URL backgroundUrl =
                getClass().getResource("/ui/images/main-menu-bg.png");

        ImageView background = new ImageView(
                new Image(backgroundUrl.toExternalForm()));
        background.setPreserveRatio(false);
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());
        background.setManaged(false);
        background.setMouseTransparent(true);
        background.setOpacity(0.42);
        root.getChildren().add(background);


        root.getChildren().add(card);
        return root;
    }

    private String displayName(PlayerColor color) {
        String name = color.name().toLowerCase();
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private String colorHex(PlayerColor color) {
        switch (color) {
            case BLUE:
                return "#2389da";
            case RED:
                return "#e53935";
            case YELLOW:
                return "#f6cf45";
            case GREEN:
                return "#43a047";
            case BLACK:
                return "#1d2430";
            case WHITE:
                return "#f5f7fa";
            default:
                throw new IllegalArgumentException(
                        "Unsupported player color: " + color);
        }
    }

    private String primaryButtonStyle() {
        return "-fx-background-color: #f2c94c;"
                + " -fx-text-fill: #0b1020;"
                + " -fx-font-size: 14px;"
                + " -fx-font-weight: bold;"
                + " -fx-background-radius: 14;"
                + " -fx-padding: 10 22;";
    }

    private String secondaryButtonStyle() {
        return "-fx-background-color: rgba(255,255,255,0.12);"
                + " -fx-text-fill: white;"
                + " -fx-font-size: 14px;"
                + " -fx-font-weight: bold;"
                + " -fx-background-radius: 14;"
                + " -fx-border-radius: 14;"
                + " -fx-border-color: rgba(255,255,255,0.35);"
                + " -fx-padding: 10 22;";
    }
}

