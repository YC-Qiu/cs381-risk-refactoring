
package ui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.GameState;
import service.LocaleService;
import model.SetupStage;
import service.GameSetupService;
import service.SetupSimulationService;
import service.TerritoryAssignmentService;

import java.net.URL;
import java.util.Random;
import controller.GameController;
import service.AttackService;
import service.DiceService;
import service.EliminationService;
import service.FortifyService;
import service.GameFlowService;
import service.GameLoopService;
import service.ReinforcementService;
import service.TerritoryAdjacencyService;
import service.WinnerService;

public class Main extends Application {

    public static final boolean PLAYER_COLOR_SELECTION_SIMULATION_FOR_TEST =
            false;
    public static final boolean PLAYER_TERRITORY_SELECTION_SIMULATION_FOR_TEST =
            false;
    public static final boolean
            PLAYER_INITIAL_ARMY_PLACEMENT_SIMULATION_FOR_TEST =
            false;
    public static final boolean
            PLAYER_REINFORCE_ARMY_PLACEMENT_SIMULATION_FOR_TEST =
            false;
    public static final boolean
            PLAYER_AUTO_SKIPPED_ATTACK_PHASE_FOR_TEST =
            false;
    public static final boolean
            PLAYER_AUTO_SKIPPED_FORTIFY_PHASE_FOR_TEST =
            false;

    private static final double BUTTON_WIDTH = 300;
    private static final double BUTTON_HEIGHT = 100;
    private static final String BUTTON_STYLESHEET =
            "/ui/styles/buttons.css";
    private final SetupSimulationService setupSimulationService =
            new SetupSimulationService();
    private final GameController controller = createGameController();

    static GameController createGameController() {
        ReinforcementService reinforcement = new ReinforcementService();
        return createGameController(
                new GameSetupService(new Random(), reinforcement),
                new TerritoryAssignmentService(), reinforcement);
    }

    static GameController createGameController(
            GameSetupService setup,
            TerritoryAssignmentService assignment,
            ReinforcementService reinforcement) {
        TerritoryAdjacencyService adjacency = new TerritoryAdjacencyService();
        GameFlowService flow = new GameFlowService(reinforcement);
        return new GameController(setup, assignment, reinforcement, flow,
                new AttackService(adjacency,
                        new DiceService(new Random())),
                new FortifyService(adjacency, flow),
                new GameLoopService(new WinnerService(),
                        new EliminationService()));
    }

    @Override
    public void start(Stage stage) {
        validatePhaseSimulationConfiguration(
                PLAYER_REINFORCE_ARMY_PLACEMENT_SIMULATION_FOR_TEST,
                PLAYER_AUTO_SKIPPED_ATTACK_PHASE_FOR_TEST,
                PLAYER_AUTO_SKIPPED_FORTIFY_PHASE_FOR_TEST
        );
        Scene scene = createMainMenuScene(stage);
        stage.setTitle("Risk");
        stage.setScene(scene);
        stage.setWidth(1280);
        stage.setHeight(720);
        stage.setMinWidth(1280);
        stage.setMinHeight(720);
        stage.show();
        refreshLayout(stage);
    }

    private Scene createMainMenuScene(Stage stage) {

        Button startGameButton = new Button(
                LocaleService.getString("GameMain.StartGame"));
        startGameButton.setPrefSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        startGameButton.setMinSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        startGameButton.getStyleClass().add("image-menu-button");
        startGameButton.setOnAction(event -> {
            if (PLAYER_COLOR_SELECTION_SIMULATION_FOR_TEST) {
                startGame(
                        stage,
                        setupSimulationService.createDefaultTwoPlayerGame()
                );
            } else {
                stage.setScene(createPlayerSetupScene(stage));
            }
        });

        Button creditsButton = new Button(
                LocaleService.getString("GameMain.Credits")
        );
        creditsButton.setPrefSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        creditsButton.setMinSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        creditsButton.getStyleClass().add("image-menu-button");
        creditsButton.setOnAction(event -> showCredits(stage));

        MenuButton languageButton = new MenuButton(LocaleService.getLanguage());
        languageButton.setStyle("-fx-background-color: rgba(255,255,255,0.12);"
            + " -fx-text-base-color: white;"
            + " -fx-text-fill: rgba(255, 255, 255, 0.12);"
            + " -fx-font-size: 12px;"
            + " -fx-font-weight: bold;"
            + " -fx-background-radius: 14;"
            + " -fx-border-radius: 14;"
            + " -fx-border-color: rgba(255,255,255,0.2);"
            + " -fx-padding: 8 14;");

        MenuItem englishItem = new MenuItem("English");
        MenuItem russianItem = new MenuItem("Русский");
        englishItem.setStyle("-fx-text-fill: #0b1020;");
        russianItem.setStyle("-fx-text-fill: #0b1020;");
        englishItem.setOnAction(event -> {
            languageButton.setText("English");
            LocaleService.setLocale("English");
            stage.setScene(createMainMenuScene(stage));
        });
        russianItem.setOnAction(event -> {
            languageButton.setText("Русский");
            LocaleService.setLocale("Русский");
            stage.setScene(createMainMenuScene(stage));
        });
        languageButton.getItems().addAll(englishItem, russianItem);

        VBox card = new VBox(16, startGameButton, creditsButton);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(360);
        card.setPadding(new Insets(128, 32, 32, 32));
        // Keep the layout container transparent.
        card.setStyle("-fx-background-color: transparent;"
            + " -fx-background-radius: 24;"
            + " -fx-border-color: transparent;"
            + " -fx-border-radius: 24;"
            + " -fx-border-width: 1;");

        StackPane root = createRoot(card, "/ui/images/main-menu-bg.png");
        StackPane.setAlignment(languageButton, Pos.TOP_RIGHT);
        StackPane.setMargin(languageButton, new Insets(24, 24, 0, 0));
        root.getChildren().add(languageButton);
        Scene scene = new Scene(root, 1280, 720);
        scene.getStylesheets().add(
                getClass().getResource(BUTTON_STYLESHEET).toExternalForm());
        return scene;
    }

    private Scene createGameScene(Stage stage, GameState gameState) {
        return new GameMainUI(
                controller, setupSimulationService
        ).createScene(
                stage,
                () -> createMainMenuScene(stage),
                gameState,
                PLAYER_INITIAL_ARMY_PLACEMENT_SIMULATION_FOR_TEST
        );
    }

    private Scene createPlayerSetupScene(Stage stage) {
        return new PlayerSetupUI(controller).createScene(
                stage,
                () -> createMainMenuScene(stage),
                gameState -> startGame(stage, gameState)
        );
    }

    private void startGame(
            Stage stage,
            GameState gameState
    ) {
        if (PLAYER_TERRITORY_SELECTION_SIMULATION_FOR_TEST) {
            setupSimulationService.simulateTerritorySelection(gameState);
        }
        if (PLAYER_INITIAL_ARMY_PLACEMENT_SIMULATION_FOR_TEST
                && gameState.getSetupStage()
                == SetupStage.INITIAL_ARMY_PLACEMENT) {
            setupSimulationService.simulateInitialArmyPlacement(gameState);
        }
        stage.setScene(createGameScene(stage, gameState));
    }

    private StackPane createRoot(VBox card, String backgroundResourcePath) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient("
                + "to bottom right, #09111f, #173553 45%, #06101d);");

        URL backgroundUrl = getClass().getResource(backgroundResourcePath);

        ImageView backgroundView = new ImageView(
                new Image(backgroundUrl.toExternalForm()));
        backgroundView.setPreserveRatio(false);
        backgroundView.fitWidthProperty().bind(root.widthProperty());
        backgroundView.fitHeightProperty().bind(root.heightProperty());
        backgroundView.setManaged(false);
        backgroundView.setMouseTransparent(true);
        root.getChildren().add(backgroundView);

        StackPane.setAlignment(card, Pos.CENTER);
        root.getChildren().add(card);
        return root;
    }

    private void showCredits(Stage stage) {
        new GameMainUI().ShowNotifPopUp(
                stage,
                LocaleService.getString("GameMain.Credits"),
                LocaleService.getString("GameMain.CreditsExtended"),
                () -> { }
        );
    }

    private void refreshLayout(Stage stage) {
        Platform.runLater(() -> {
            Scene currentScene = stage.getScene();
            currentScene.getRoot().applyCss();
            currentScene.getRoot().layout();
            stage.sizeToScene();
        });
    }

    static void validatePhaseSimulationConfiguration(
            final boolean simulateReinforcement,
            final boolean skipAttack,
            final boolean skipFortify
    ) {
        if (simulateReinforcement && skipAttack && skipFortify) {
            throw new IllegalStateException(
                    "Reinforcement, attack, and fortify automation "
                            + "cannot all be enabled"
            );
        }
    }

}

