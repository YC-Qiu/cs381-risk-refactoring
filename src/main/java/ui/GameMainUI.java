package ui;

import controller.GameController;

import javafx.beans.binding.NumberBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.BattleResult;
import model.Continent;
import model.GamePhase;
import model.GameState;
import model.PendingConquest;
import model.Player;
import service.LocaleService;
import model.SetupStage;
import model.Territory;
import service.GameSetupService;
import service.PlayerColor;
import service.ReinforcementService;
import service.SetupSimulationService;
import service.TerritoryAssignmentService;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class GameMainUI {

    private static final boolean UI_TEXT_ADJUSTMENT_MODE = false;
    private static final double BATTLE_POP_UP_HEIGHT = 560;
    private static final double TERRITORY_BUTTON_SIZE = 24;
    private static final double TERRITORY_LABEL_WIDTH = 63;
    private static final int INITIAL_ARMIES_PER_CLICK = 1;
    private static final int FORTIFY_ARMIES_PER_TRANSFER = 1;
    private final GameController controller;
    private final SetupSimulationService setupSimulationService;

    public GameMainUI() {
        this(Main.createGameController(), new SetupSimulationService());
    }

    public GameMainUI(GameController injectedController,
                      SetupSimulationService simulation) {
        controller = java.util.Objects.requireNonNull(injectedController);
        setupSimulationService = java.util.Objects.requireNonNull(simulation);
    }

    GameMainUI(GameSetupService setup,
               TerritoryAssignmentService assignment,
               SetupSimulationService simulation) {
        this(setup, assignment, simulation, new ReinforcementService());
    }

    GameMainUI(GameSetupService setup,
               TerritoryAssignmentService assignment,
               SetupSimulationService simulation,
               ReinforcementService reinforcement) {
        this(Main.createGameController(setup, assignment, reinforcement),
                simulation);
    }

    public Scene createScene(Stage stage,
                             Supplier<Scene> backSceneSupplier,
                             GameState gameState) {
        return createScene(stage, backSceneSupplier, gameState, false);
    }

    public Scene createScene(
            Stage stage,
            Supplier<Scene> backSceneSupplier,
            GameState gameState,
            boolean simulateInitialArmyPlacement
    ) {
        if (shouldShowWinnerScreen(gameState)) {
            return createWinnerScene(
                    stage,
                    backSceneSupplier,
                    gameState
            );
        }
        prepareFortification(gameState);
        applyConfiguredPhaseAutomation(gameState);

        Button backButton = new Button(
                LocaleService.getString("GameMainUI.BacktoMenu"));
        GamePopupView.configureOverlayButton(backButton);
        backButton.setOnAction(event -> ShowPopUp(
                stage,
                LocaleService.getString("GameMainUI.ReturnMainMenu"),
                LocaleService.getString("GameMainUI.ProgressLost")
                        + LocaleService.getString("GameMainUI.AreYouSureRet"),
                LocaleService.getString("GameMainUI.ReturnMenu"),
                LocaleService.getString("GameMainUI.KeepPlaying"),
                () -> stage.setScene(backSceneSupplier.get()),
                () -> { }
        ));

        Button helpButton = new Button(
                LocaleService.getString("GameMainUI.Help"));
        GamePopupView.configureOverlayButton(helpButton);
        helpButton.setOnAction(event -> ShowNotifPopUp(
            stage,
                LocaleService.getString("GameMainUI.Help"),
            UI_TEXT_ADJUSTMENT_MODE
                    ? LocaleService.getString("GameMainUI.HelpMove")
                    : LocaleService.getString("GameMainUI.HelpSelect"),
            () -> { }
        ));

        Label selectionLabel = new Label(
                LocaleService.getString("GameMainUI.SelNone"));
        selectionLabel.setStyle("-fx-background-color: rgba(20, 14, 6, 0.78);"
                + " -fx-background-radius: 14;"
                + " -fx-text-fill: white;"
                + " -fx-font-size: 13px;"
                + " -fx-font-weight: bold;"
                + " -fx-padding: 8 16;");

        TextField positionLabel = null;
        UiPositionAdjustmentTool positionTool = null;
        if (UI_TEXT_ADJUSTMENT_MODE) {
            positionLabel = new TextField();
            positionLabel.setPromptText("x, y");
            positionLabel.setPrefColumnCount(10);
            positionLabel.setStyle(statusLabelStyle());
            positionTool = new UiPositionAdjustmentTool(positionLabel);
        }

        Label gameStatusLabel = new Label();
        gameStatusLabel.setStyle(statusLabelStyle());
        gameStatusLabel.setWrapText(true);
        gameStatusLabel.setMaxWidth(Double.MAX_VALUE);

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #24180d;");
        GameUiContext gameUiContext = new GameUiContext(
                stage,
                selectionLabel,
                gameStatusLabel,
                gameState,
                simulateInitialArmyPlacement,
                backSceneSupplier
        );
        BoardScreenView boardScreenView = new BoardScreenView();
        gameUiContext.boardScreenView = boardScreenView;
        StackPane mapCanvas = createMapCanvas(
                positionTool,
                gameUiContext
        );
        StackPane mapViewport = new StackPane(mapCanvas);
        mapViewport.setStyle("-fx-background-color: #171006;");
        NumberBinding mapScale = javafx.beans.binding.Bindings.min(
                mapViewport.widthProperty().divide(
                        TerritoryMapLayout.MAP_WIDTH),
                mapViewport.heightProperty().divide(
                        TerritoryMapLayout.MAP_HEIGHT)
        );
        mapCanvas.scaleXProperty().bind(mapScale);
        mapCanvas.scaleYProperty().bind(mapScale);

        boardScreenView.resizeNavigationButton(backButton, 150);
        boardScreenView.resizeNavigationButton(helpButton, 92);
        HBox playerRoster =
                boardScreenView.createPlayerRoster(gameState.getPlayers());
        HBox navigationBar = new HBox(
                12,
                backButton,
                playerRoster,
                helpButton
        );
        navigationBar.setAlignment(Pos.CENTER);
        HBox.setHgrow(playerRoster, Priority.ALWAYS);
        VBox topBar = new VBox(6, navigationBar, gameStatusLabel);
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(8, 12, 8, 12));
        topBar.setStyle("-fx-background-color: #171006;");

        BorderPane boardLayout = new BorderPane();
        boardLayout.setTop(topBar);
        boardLayout.setLeft(
                boardScreenView.createPhaseFlow(gameUiContext.endPhaseButton)
        );
        boardLayout.setCenter(mapViewport);
        boardLayout.setRight(boardScreenView.createMessagePanel());
        boardLayout.setBottom(boardScreenView.createSelectionBar(
                selectionLabel
        ));
        root.getChildren().add(boardLayout);

        Label transitionBanner = boardScreenView.getTransitionBanner();
        root.getChildren().add(transitionBanner);
        StackPane.setAlignment(transitionBanner, Pos.TOP_CENTER);
        StackPane.setMargin(transitionBanner, new Insets(82, 0, 0, 0));
        refreshGameStatus(gameUiContext);

        if (positionLabel != null) {
            root.getChildren().add(positionLabel);
            StackPane.setAlignment(positionLabel, Pos.BOTTOM_LEFT);
            StackPane.setMargin(positionLabel, new Insets(0, 0, 20, 20));
        }

        Scene scene = new Scene(root, 1280, 720);
        GamePopupView.addStylesheet(scene);
        if (positionTool != null) {
            positionTool.install(scene);
        }
        Platform.runLater(
                () -> showCurrentSetupStagePopup(stage, gameState));
        return scene;
    }

    private StackPane createMapCanvas(
            UiPositionAdjustmentTool positionTool,
            GameUiContext gameUiContext) {
        StackPane mapCanvas = new StackPane();
        mapCanvas.setMinSize(
                TerritoryMapLayout.MAP_WIDTH,
                TerritoryMapLayout.MAP_HEIGHT);
        mapCanvas.setPrefSize(
                TerritoryMapLayout.MAP_WIDTH,
                TerritoryMapLayout.MAP_HEIGHT);
        mapCanvas.setMaxSize(
                TerritoryMapLayout.MAP_WIDTH,
                TerritoryMapLayout.MAP_HEIGHT);

        URL mapUrl = getClass().getResource("/ui/images/world-map.png");
        if (mapUrl != null) {
            ImageView mapView =
                    new ImageView(new Image(mapUrl.toExternalForm()));
            mapView.setFitWidth(TerritoryMapLayout.MAP_WIDTH);
            mapView.setFitHeight(TerritoryMapLayout.MAP_HEIGHT);
            mapView.setPreserveRatio(false);
            mapView.setMouseTransparent(true);
            mapCanvas.getChildren().add(mapView);
        }

        Pane territoryLayer = new Pane();
        territoryLayer.setMinSize(
                TerritoryMapLayout.MAP_WIDTH,
                TerritoryMapLayout.MAP_HEIGHT);
        territoryLayer.setPrefSize(
                TerritoryMapLayout.MAP_WIDTH,
                TerritoryMapLayout.MAP_HEIGHT);
        territoryLayer.setMaxSize(
                TerritoryMapLayout.MAP_WIDTH,
                TerritoryMapLayout.MAP_HEIGHT);
        ToggleGroup territorySelection = new ToggleGroup();
        GameState gameState = gameUiContext.gameState;

        TerritoryMapLayout.POSITIONS.forEach((territoryName, position) ->
                addTerritoryMarker(
                        territoryLayer,
                        territorySelection,
                        positionTool,
                        gameUiContext,
                        territoryName,
                        position));

        Button endPhaseButton = new Button(
                LocaleService.getString("GameMainUI.EndAttack"));
        GamePopupView.configureOverlayButton(endPhaseButton);
        endPhaseButton.setMinSize(170, 46);
        endPhaseButton.setPrefSize(170, 46);
        endPhaseButton.setOnAction(
                event -> completeCurrentPhase(gameUiContext));
        gameUiContext.endPhaseButton = endPhaseButton;

        territorySelection.selectedToggleProperty().addListener(
                (observable, previous, selected) -> {
                    if (selected == null) {
                        gameUiContext.selectionLabel.setText(
                                LocaleService.getString("GameMainUI.SelNone"));
                    } else {
                        refreshSelectionLabel(
                                gameUiContext.selectionLabel,
                                gameState,
                                selected.getUserData().toString(),
                                "");
                    }
                });

        mapCanvas.getChildren().add(territoryLayer);
        return mapCanvas;
    }

    private void addTerritoryMarker(Pane layer,
                                    ToggleGroup selection,
                                    UiPositionAdjustmentTool positionTool,
                                    GameUiContext gameUiContext,
                                    String territoryName,
                                    TerritoryMapLayout.Position position) {
        Label territoryLabel = new Label(territoryName);
        territoryLabel.setAlignment(Pos.CENTER);
        territoryLabel.setWrapText(true);
        territoryLabel.setPrefWidth(TERRITORY_LABEL_WIDTH);
        territoryLabel.setMaxWidth(TERRITORY_LABEL_WIDTH);
        territoryLabel.setLayoutX(position.getLabelX());
        territoryLabel.setLayoutY(position.getLabelY());
        territoryLabel.setMouseTransparent(positionTool == null);
        territoryLabel.setStyle("-fx-background-color:"
                + " rgba(255, 248, 218, 0.80);"
                + " -fx-background-radius: 4;"
                + " -fx-text-fill: #211507;"
                + " -fx-font-size: 10px;"
                + " -fx-font-weight: bold;"
                + " -fx-padding: 1 2;");

        GameState gameState = gameUiContext.gameState;
        Territory territory = findTerritory(gameState, territoryName);
        ToggleButton territoryButton = new ToggleButton(
                Integer.toString(territory.getArmyCount()));
        territoryButton.setToggleGroup(selection);
        territoryButton.setUserData(territoryName);
        Tooltip territoryTooltip = new Tooltip();
        territoryButton.setTooltip(territoryTooltip);
        territoryButton.setMinSize(
                TERRITORY_BUTTON_SIZE,
                TERRITORY_BUTTON_SIZE);
        territoryButton.setPrefSize(
                TERRITORY_BUTTON_SIZE,
                TERRITORY_BUTTON_SIZE);
        territoryButton.setMaxSize(
                TERRITORY_BUTTON_SIZE,
                TERRITORY_BUTTON_SIZE);
        territoryButton.setLayoutX(
                position.getButtonX() - TERRITORY_BUTTON_SIZE / 2);
        territoryButton.setLayoutY(
                position.getButtonY() - TERRITORY_BUTTON_SIZE / 2);
        refreshTerritoryMarker(
                territoryButton, territoryTooltip, territory, false);
        territoryButton.selectedProperty().addListener(
                (observable, wasSelected, isSelected) ->
                        refreshTerritoryMarker(
                                territoryButton,
                                territoryTooltip,
                                territory,
                                isSelected));
        territoryButton.setOnAction(event -> {
            String errorMessage = "";
            boolean startedArmyPlacement = false;
            try {
                startedArmyPlacement = handleTerritoryClick(
                        gameUiContext,
                        territory
                );
            } catch (IllegalArgumentException
                    | IllegalStateException exception) {
                errorMessage = exception.getMessage();
            }
            refreshAllTerritoryMarkers(gameUiContext);
            refreshSelectionLabel(
                    gameUiContext.selectionLabel,
                    gameState,
                    territoryName,
                    errorMessage);
            refreshGameStatus(gameUiContext);
            if (startedArmyPlacement) {
                showInitialArmyPlacementPopup(gameUiContext.stage);
            }
        });
        refreshTerritoryButtonSelectableState(
                territoryButton,
                gameUiContext,
                territory
        );
        gameUiContext.territoryMarkers.put(
                territory,
                new TerritoryMarker(territoryButton, territoryTooltip)
        );

        if (positionTool != null) {
            positionTool.register(
                    territoryLabel,
                    position::getLabelX,
                    position::getLabelY,
                    x -> {
                        position.setLabelX(x);
                        territoryLabel.setLayoutX(x);
                    },
                    y -> {
                        position.setLabelY(y);
                        territoryLabel.setLayoutY(y);
                    }
            );
            positionTool.register(
                    territoryButton,
                    position::getButtonX,
                    position::getButtonY,
                    x -> {
                        position.setButtonX(x);
                        territoryButton.setLayoutX(
                                x - TERRITORY_BUTTON_SIZE / 2);
                    },
                    y -> {
                        position.setButtonY(y);
                        territoryButton.setLayoutY(
                                y - TERRITORY_BUTTON_SIZE / 2);
                    }
            );
        }

        layer.getChildren().addAll(territoryLabel, territoryButton);
    }

    private Territory findTerritory(
            GameState gameState,
            String territoryName
    ) {
        return controller.findTerritoryByName(
                gameState, territoryName);
    }

    private boolean handleTerritoryClick(
            GameUiContext gameUiContext,
            Territory territory
    ) {
        GameState gameState = gameUiContext.gameState;
        if (gameState.getCurrentPhase() != GamePhase.SETUP) {
            if (gameState.getCurrentPhase() == GamePhase.REINFORCEMENT) {
                placeReinforcementFromMap(gameState, territory);
            } else if (gameState.getCurrentPhase() == GamePhase.ATTACK) {
                handleAttackTerritoryClick(gameUiContext, territory);
            } else if (gameState.getCurrentPhase() == GamePhase.FORTIFY) {
                handleFortifyTerritoryClick(gameUiContext, territory);
            }
            return false;
        }

        Player currentPlayer = gameState.getCurrentPlayer();
        if (gameState.getSetupStage() == SetupStage.TERRITORY_SELECTION) {
            controller.claimTerritory(
                    gameState, currentPlayer, territory);
            if (gameState.getSetupStage()
                    == SetupStage.INITIAL_ARMY_PLACEMENT) {
                if (gameUiContext.simulateInitialArmyPlacement) {
                    setupSimulationService.simulateInitialArmyPlacement(
                            gameState);
                    applyConfiguredPhaseAutomation(gameState);
                    return false;
                }
                return true;
            }
            return false;
        }

        if (gameState.getSetupStage()
                == SetupStage.INITIAL_ARMY_PLACEMENT) {
            controller.placeInitialArmies(
                    gameState,
                    currentPlayer,
                    territory,
                    INITIAL_ARMIES_PER_CLICK);
            if (gameState.getCurrentPhase() == GamePhase.REINFORCEMENT) {
                applyConfiguredPhaseAutomation(gameState);
            }
        }
        return false;
    }

    private void handleFortifyTerritoryClick(
            final GameUiContext gameUiContext,
            final Territory territory
    ) {
        GameState gameState = gameUiContext.gameState;
        if (gameUiContext.fortifySourceTerritory == null) {
            if (!hasFortifyDestination(gameState, territory)) {
                throw new IllegalArgumentException(
                        "Select a territory with more than 1 army and "
                                + "a connected territory to transfer to"
                );
            }
            gameUiContext.fortifySourceTerritory = territory;
            return;
        }

        Territory source = gameUiContext.fortifySourceTerritory;
        fortifyFromMap(gameState, source, territory);
        gameUiContext.fortifySourceTerritory = null;
        clearTerritorySelection(gameUiContext);
        publishGameplayMessage(
                gameUiContext,
                FORTIFY_ARMIES_PER_TRANSFER
                        + LocaleService.getString("GameMainUI.ArmyMoved")
                        + source.getName()
                        + " "
                        + LocaleService.getString("GameMainUI.to")
                        + territory.getName()
                        + "."
        );
    }

    void prepareFortification(final GameState gameState) {
        controller.prepareFortification(gameState);
    }

    boolean hasFortifyDestination(
            final GameState gameState,
            final Territory source
    ) {
        if (!gameState.getCurrentPlayer().equals(source.getOwner())
                || source.getArmyCount() <= 1) {
            return false;
        }
        for (Territory destination : gameState.getTerritories()) {
            if (controller.canFortify(
                    gameState,
                    gameState.getCurrentPlayer(),
                    source,
                    destination,
                    FORTIFY_ARMIES_PER_TRANSFER
            )) {
                return true;
            }
        }
        return false;
    }

    void fortifyFromMap(
            final GameState gameState,
            final Territory source,
            final Territory destination
    ) {
        controller.fortify(
                gameState,
                gameState.getCurrentPlayer(),
                source,
                destination,
                FORTIFY_ARMIES_PER_TRANSFER
        );
    }

    private void handleAttackTerritoryClick(
            final GameUiContext gameUiContext,
            final Territory territory
    ) {
        GameState gameState = gameUiContext.gameState;
        if (gameState.isConquestMoveRequired()) {
            throw new IllegalStateException(
                    "Complete the required conquest move first"
            );
        }

        if (gameUiContext.defendingTerritory == null) {
            List<Territory> targets =
                    controller.findAttackableTargets(gameState);
            if (!targets.contains(territory)) {
                throw new IllegalArgumentException(
                        "This territory cannot be attacked"
                );
            }
            gameUiContext.defendingTerritory = territory;
            return;
        }

        List<Territory> sources =
                controller.findValidAttackingTerritories(
                        gameState,
                        gameUiContext.defendingTerritory
                );
        if (!sources.contains(territory)) {
            throw new IllegalArgumentException(
                    "Select a valid adjacent territory you own"
            );
        }
        gameUiContext.attackingTerritory = territory;
        showAttackConfirmation(gameUiContext);
    }

    private void showAttackConfirmation(
            final GameUiContext gameUiContext
    ) {
        Territory from = gameUiContext.attackingTerritory;
        Territory to = gameUiContext.defendingTerritory;
        int attackerDice = controller.maximumAttackerDice(from);
        int defenderDice = controller.maximumDefenderDice(to);
        GamePopupView.showAttackConfirmation(
                gameUiContext.stage,
                from,
                to,
                attackerDice,
                defenderDice,
                () -> Platform.runLater(
                        () -> showBattlePopup(gameUiContext)
                ),
                () -> resetAttackSelection(gameUiContext)
        );
    }

    private void showBattlePopup(
            final GameUiContext gameUiContext
    ) {
        Stage battleStage = new Stage(StageStyle.TRANSPARENT);
        battleStage.initOwner(gameUiContext.stage);
        battleStage.initModality(Modality.WINDOW_MODAL);
        battleStage.setResizable(false);
        battleStage.setOnCloseRequest(event -> event.consume());
        showUnrolledBattleRound(
                battleStage,
                gameUiContext,
                new BattleResult(0, 0)
        );
        battleStage.show();
    }

    private void showUnrolledBattleRound(
            final Stage battleStage,
            final GameUiContext gameUiContext,
            final BattleResult accumulatedResult
    ) {
        Territory from = gameUiContext.attackingTerritory;
        Territory to = gameUiContext.defendingTerritory;
        int attackerDice = controller.maximumAttackerDice(from);
        int defenderDice = controller.maximumDefenderDice(to);
        int diceColumns = Math.max(attackerDice, defenderDice);

        Label title = GamePopupView.createTitle(
                LocaleService.getString("GameMainUI.Battle")
        );
        Label attackerLabel = createBattleSideLabel(
                from.getName()
                + " "
                + LocaleService.getString("GameMainUI.Attacker")
        );
        Label defenderLabel = createBattleSideLabel(
                to.getName()
                + " "
                + LocaleService.getString("GameMainUI.Defender")
        );
        VBox battleRolls = createBattleRollLayout(
                attackerLabel,
                createDicePlaceholderRow(
                        attackerDice,
                        diceColumns
                ),
                defenderLabel,
                createDicePlaceholderRow(
                        defenderDice,
                        diceColumns
                )
        );
        Button rollButton = new Button(
                LocaleService.getString("GameMainUI.Roll")
        );
        GamePopupView.configureButton(rollButton);
        rollButton.setOnAction(event -> executeBattleRound(
                battleStage,
                gameUiContext,
                attackerDice,
                defenderDice,
                accumulatedResult
        ));

        VBox contentBox = new VBox(
                8,
                title,
                battleRolls,
                rollButton
        );
        configureBattleContent(contentBox);
        setBattlePopupScene(battleStage, contentBox);
    }

    private void executeBattleRound(
            final Stage battleStage,
            final GameUiContext gameUiContext,
            final int attackerDice,
            final int defenderDice,
            final BattleResult accumulatedResult
    ) {
        Territory from = gameUiContext.attackingTerritory;
        Territory to = gameUiContext.defendingTerritory;
        Player defender = to.getOwner();
        try {
            BattleResult result = controller.executeAttackRound(
                    gameUiContext.gameState,
                    from,
                    to,
                    attackerDice,
                    defenderDice
            );
            BattleResult battleTotal = accumulateBattleResults(
                    accumulatedResult,
                    result
            );
            refreshAllTerritoryMarkers(gameUiContext);
            refreshGameStatus(gameUiContext);
            showRolledBattleRound(
                    battleStage,
                    gameUiContext,
                    result,
                    battleTotal,
                    defender
            );
        } catch (IllegalArgumentException
                | IllegalStateException exception) {
            battleStage.close();
            resetAttackSelection(gameUiContext);
            String errorMessage =
                    LocaleService.getString("GameMainUI.AttackFailed")
                            + exception.getMessage();
            Platform.runLater(() -> ShowNotifPopUp(
                    gameUiContext.stage,
                    LocaleService.getString("GameMainUI.BattleResult"),
                    errorMessage,
                    () -> { }
            ));
        }
    }

    private void showRolledBattleRound(
            final Stage battleStage,
            final GameUiContext gameUiContext,
            final BattleResult roundResult,
            final BattleResult accumulatedResult,
            final Player defender
    ) {
        Territory from = gameUiContext.attackingTerritory;
        Territory to = gameUiContext.defendingTerritory;
        int diceColumns = Math.max(
                roundResult.getAttackerRolls().size(),
                roundResult.getDefenderRolls().size()
        );
        Label title = GamePopupView.createTitle(
                LocaleService.getString("GameMainUI.Battle")
        );
        Label attackerLabel = createBattleSideLabel(
                from.getName()
                + " "
                + LocaleService.getString("GameMainUI.Attacker")
        );
        Label defenderLabel = createBattleSideLabel(
                to.getName()
                + " "
                + LocaleService.getString("GameMainUI.Defender")
        );
        VBox battleRolls = createBattleRollLayout(
                attackerLabel,
                createRolledDiceRow(
                        roundResult,
                        true,
                        diceColumns
                ),
                defenderLabel,
                createRolledDiceRow(
                        roundResult,
                        false,
                        diceColumns
                )
        );
        VBox battleActions = new VBox(8);
        battleActions.setAlignment(Pos.CENTER);
        if (canContinueBattle(gameUiContext.gameState, from, to)) {
            Button continueButton = new Button(
                    continueBattleButtonText(from)
            );
            GamePopupView.configureButton(continueButton);
            configureContinueBattleButton(continueButton);
            continueButton.setOnAction(event -> showUnrolledBattleRound(
                    battleStage,
                    gameUiContext,
                    accumulatedResult
            ));
            Button endBattleButton = new Button(
                    LocaleService.getString("GameMainUI.EndCurrentBattle")
            );
            GamePopupView.configureDangerButton(endBattleButton);
            configureContinueBattleButton(endBattleButton);
            endBattleButton.setOnAction(event -> {
                battleStage.close();
                showExistingBattleResult(
                        gameUiContext,
                        accumulatedResult,
                        defender
                );
            });
            battleActions.getChildren().addAll(
                    continueButton,
                    endBattleButton
            );
        } else {
            Button resultButton = new Button(
                    LocaleService.getString("GameMainUI.ShowResult")
            );
            GamePopupView.configureButton(resultButton);
            resultButton.setOnAction(event -> {
                battleStage.close();
                showExistingBattleResult(
                        gameUiContext,
                        accumulatedResult,
                        defender
                );
            });
            battleActions.getChildren().add(resultButton);
        }

        VBox contentBox = new VBox(
                8,
                title,
                battleRolls,
                battleActions
        );
        configureBattleContent(contentBox);
        setBattlePopupScene(battleStage, contentBox);
    }

    private VBox createBattleRollLayout(
            final Label attackerLabel,
            final HBox attackerDiceRow,
            final Label defenderLabel,
            final HBox defenderDiceRow
    ) {
        VBox rolls = new VBox(
                8,
                attackerLabel,
                attackerDiceRow,
                createVersusLabel(),
                defenderLabel,
                defenderDiceRow
        );
        rolls.setAlignment(Pos.CENTER);
        return rolls;
    }

    private HBox createRolledDiceRow(
            final BattleResult result,
            final boolean attacker,
            final int diceColumns
    ) {
        List<Integer> rolls = attacker
                ? result.getAttackerRolls()
                : result.getDefenderRolls();
        int comparedDice = Math.min(
                result.getAttackerRolls().size(),
                result.getDefenderRolls().size()
        );
        HBox diceRow = new HBox(10);
        diceRow.setAlignment(Pos.CENTER);
        for (int index = 0; index < diceColumns; index++) {
            if (index < rolls.size()) {
                String outcome = attacker && index < comparedDice
                        ? comparisonOutcome(result, index) : "";
                diceRow.getChildren().add(createDiceCell(
                        createDiceImage(rolls.get(index)),
                        outcome,
                        !outcome.isEmpty()
                ));
            } else {
                diceRow.getChildren().add(createEmptyDiceCell());
            }
        }
        return diceRow;
    }

    private ImageView createDiceImage(final int roll) {
        URL diceUrl = getClass().getResource(
                "/ui/images/Dice/" + roll + ".png"
        );
        if (diceUrl == null) {
            throw new IllegalStateException(
                    "Missing dice image for roll " + roll
            );
        }
        ImageView dice = new ImageView(
                new Image(diceUrl.toExternalForm())
        );
        dice.setFitWidth(54);
        dice.setFitHeight(54);
        dice.setPreserveRatio(true);
        return dice;
    }

    private HBox createDicePlaceholderRow(
            final int numberOfDice,
            final int diceColumns
    ) {
        HBox diceRow = new HBox(10);
        diceRow.setAlignment(Pos.CENTER);
        for (int index = 0; index < diceColumns; index++) {
            if (index < numberOfDice) {
                Label placeholder = new Label("?");
                placeholder.setAlignment(Pos.CENTER);
                placeholder.setMinSize(54, 54);
                placeholder.setPrefSize(54, 54);
                placeholder.setStyle("-fx-background-color: white;"
                        + " -fx-background-radius: 9;"
                        + " -fx-border-color: #d4af37;"
                        + " -fx-border-width: 2;"
                        + " -fx-border-radius: 9;"
                        + " -fx-font-size: 25px;"
                        + " -fx-font-weight: bold;"
                        + " -fx-text-fill: #0b1020;");
                diceRow.getChildren().add(createDiceCell(
                        placeholder,
                        "",
                        false
                ));
            } else {
                diceRow.getChildren().add(createEmptyDiceCell());
            }
        }
        return diceRow;
    }

    private VBox createDiceCell(
            final Node dice,
            final String outcome,
            final boolean outcomeVisible
    ) {
        Label outcomeLabel = new Label(
                outcomeVisible ? outcome
                        : LocaleService.getString("GameMainUI.Lose")
        );
        String color =
                LocaleService.getString("GameMainUI.Win")
                        .equals(outcome)
                ? "#f2c94c" : "#ef4444";
        outcomeLabel.setStyle("-fx-font-size: 13px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: " + color + ";");
        outcomeLabel.setVisible(outcomeVisible);
        VBox cell = new VBox(1, dice, outcomeLabel);
        cell.setAlignment(Pos.TOP_CENTER);
        cell.setMinWidth(64);
        cell.setPrefWidth(64);
        return cell;
    }

    private Region createEmptyDiceCell() {
        Region emptyCell = new Region();
        emptyCell.setMinSize(64, 72);
        emptyCell.setPrefSize(64, 72);
        return emptyCell;
    }

    private Label createBattleSideLabel(final String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 14px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: white;");
        return label;
    }

    private Label createVersusLabel() {
        Label versus = new Label(
                LocaleService.getString("GameMainUI.VS")
        );
        versus.setStyle("-fx-font-size: 17px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #f2c94c;");
        return versus;
    }

    private void configureBattleContent(final VBox contentBox) {
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(24, 30, 22, 30));
        contentBox.setMaxSize(GamePopupView.WIDTH, BATTLE_POP_UP_HEIGHT);
    }

    private void setBattlePopupScene(
            final Stage battleStage,
            final VBox contentBox
    ) {
        Scene scene = new Scene(
                GamePopupView.createRoot(
                        contentBox,
                        GamePopupView.WIDTH,
                        BATTLE_POP_UP_HEIGHT
                ),
                GamePopupView.WIDTH,
                BATTLE_POP_UP_HEIGHT
        );
        scene.setFill(Color.TRANSPARENT);
        GamePopupView.addStylesheet(scene);
        battleStage.setScene(scene);
    }

    final boolean canContinueBattle(
            final GameState gameState,
            final Territory from,
            final Territory to
    ) {
        return gameState != null
                && !gameState.isConquestMoveRequired()
                && gameState.getCurrentPhase() == GamePhase.ATTACK
                && gameState.getCurrentPlayer() != null
                && controller.canAttack(
                        gameState.getCurrentPlayer(),
                        from,
                        to
                );
    }

    final String continueBattleButtonText(final Territory from) {
        return LocaleService.getString("GameMainUI.ContinueBattle")
                + Math.max(0, from.getArmyCount() - 1)
                + " "
                + LocaleService.getString("GameMainUI.SpaceArmy");
    }

    final String comparisonOutcome(
            final BattleResult result,
            final int index
    ) {
        return result.getAttackerRolls().get(index)
                > result.getDefenderRolls().get(index)
                ? LocaleService.getString("GameMainUI.Win")
                : LocaleService.getString("GameMainUI.Lose");
    }

    final BattleResult accumulateBattleResults(
            final BattleResult accumulatedResult,
            final BattleResult roundResult
    ) {
        return new BattleResult(
                accumulatedResult.getAttackerLosses()
                        + roundResult.getAttackerLosses(),
                accumulatedResult.getDefenderLosses()
                        + roundResult.getDefenderLosses(),
                roundResult.getAttackerRolls(),
                roundResult.getDefenderRolls()
        );
    }

    private void showExistingBattleResult(
            final GameUiContext gameUiContext,
            final BattleResult result,
            final Player defender
    ) {
        Territory from = gameUiContext.attackingTerritory;
        Territory to = gameUiContext.defendingTerritory;
        boolean conquestPending =
                gameUiContext.gameState.isConquestMoveRequired();
        String additionalText = "";
        if (conquestPending) {
            additionalText = to.getName()
                    + " "
                    + LocaleService.getString("GameMainUI.HasNoDefendArmy")
                    + conquestMovementInstruction(
                            gameUiContext.gameState.getPendingConquest()
                    );
        }
        GamePopupView.showBattleResult(
                gameUiContext.stage,
                result.getAttackerLosses(),
                result.getDefenderLosses(),
                from.getName() + ": " + from.getArmyCount()
                        + " | " + to.getName() + ": "
                        + to.getArmyCount(),
                additionalText,
                conquestPending
                        ? () -> showConquestMovementPopup(
                                gameUiContext,
                                defender
                        )
                        : () -> resetAttackSelection(gameUiContext)
        );
    }

    final String conquestMovementInstruction(
            final PendingConquest pendingConquest
    ) {
        int minimumArmies =
                pendingConquest.getMinimumArmiesToMove();
        int maximumArmies =
                pendingConquest.getMaximumArmiesToMove();
        if (minimumArmies == maximumArmies) {
            return LocaleService.getString("GameMainUI.Move")
                    + minimumArmies
                    + " "
                    + LocaleService.getString("GameMainUI.ArmiesToComplete");
        }
        return LocaleService.getString("GameMainUI.Move")
                + minimumArmies
                + " "
                + LocaleService.getString("GameMainUI.to")
                + maximumArmies
                + " "
                + LocaleService.getString("GameMainUI.ArmiesToComplete");
    }

    private void showConquestMovementPopup(
            final GameUiContext gameUiContext,
            final Player defender
    ) {
        PendingConquest pendingConquest =
                gameUiContext.gameState.getPendingConquest();
        if (hasSingleConquestMovementOption(pendingConquest)) {
            completeConquestMovement(
                    gameUiContext,
                    defender,
                    pendingConquest,
                    pendingConquest.getMinimumArmiesToMove(),
                    () -> { }
            );
            return;
        }

        Stage movementStage = new Stage(StageStyle.TRANSPARENT);
        movementStage.initOwner(gameUiContext.stage);
        movementStage.initModality(Modality.WINDOW_MODAL);
        movementStage.setResizable(false);
        movementStage.setOnCloseRequest(event -> event.consume());

        Label title = GamePopupView.createTitle(
                LocaleService.getString("GameMainUI.CompleteConquest"));
        Label instructions = GamePopupView.createContent(
                LocaleService.getString("GameMainUI.MoveArmies")
                        + pendingConquest.getSource().getName()
                        + " "
                        + LocaleService.getString("GameMainUI.to")
                        + pendingConquest.getDestination().getName()
                        + LocaleService.getString("GameMainUI.EnterValue")
                        + pendingConquest.getMinimumArmiesToMove()
                        + " "
                        + LocaleService.getString("GameMainUI.to")
                        + pendingConquest.getMaximumArmiesToMove()
                        + "."
        );
        int minimumArmies =
                pendingConquest.getMinimumArmiesToMove();
        int maximumArmies =
                pendingConquest.getMaximumArmiesToMove();
        IntegerProperty selectedArmies = new SimpleIntegerProperty(
                minimumArmies
        );
        Label armiesLabel = new Label();
        armiesLabel.textProperty().bind(
                selectedArmies.asString()
        );
        armiesLabel.setAlignment(Pos.CENTER);
        armiesLabel.setMinSize(80, 52);
        armiesLabel.setPrefSize(80, 52);
        armiesLabel.setStyle("-fx-background-color: rgba(255,255,255,0.92);"
                + " -fx-background-radius: 10;"
                + " -fx-border-color: #d4af37;"
                + " -fx-border-width: 2;"
                + " -fx-border-radius: 10;"
                + " -fx-font-size: 24px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #0b1020;");

        Button increaseButton = createArrowButton(
                "/ui/images/arrow-up.png",
                "\u25B2"
        );
        increaseButton.setOnAction(event -> selectedArmies.set(
                adjustConquestArmyCount(
                        selectedArmies.get(),
                        1,
                        minimumArmies,
                        maximumArmies
                )
        ));
        Button decreaseButton = createArrowButton(
                "/ui/images/arrow-down.png",
                "\u25BC"
        );
        decreaseButton.setOnAction(event -> selectedArmies.set(
                adjustConquestArmyCount(
                        selectedArmies.get(),
                        -1,
                        minimumArmies,
                        maximumArmies
                )
        ));
        VBox armySelector = new VBox(
                6,
                increaseButton,
                armiesLabel,
                decreaseButton
        );
        armySelector.setAlignment(Pos.CENTER);
        Label validationLabel = GamePopupView.createContent("");
        Button moveButton = new Button(
                LocaleService.getString("GameMainUI.MoveArmiesBasic")
        );
        GamePopupView.configureButton(moveButton);
        moveButton.setOnAction(event -> {
            try {
                int armiesToMove = selectedArmies.get();
                completeConquestMovement(
                        gameUiContext,
                        defender,
                        pendingConquest,
                        armiesToMove,
                        movementStage::close
                );
            } catch (IllegalArgumentException
                    | IllegalStateException exception) {
                validationLabel.setText(exception.getMessage());
            }
        });

        VBox contentBox = new VBox(
                16,
                title,
                instructions,
                armySelector,
                validationLabel,
                moveButton
        );
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(28, 30, 24, 30));
        contentBox.setMaxSize(GamePopupView.WIDTH, GamePopupView.HEIGHT);
        movementStage.setScene(new Scene(
                GamePopupView.createRoot(contentBox),
                GamePopupView.WIDTH,
                GamePopupView.HEIGHT
        ));
        movementStage.getScene().setFill(Color.TRANSPARENT);
        GamePopupView.addStylesheet(movementStage.getScene());
        movementStage.show();
    }

    final boolean hasSingleConquestMovementOption(
            final PendingConquest pendingConquest
    ) {
        return pendingConquest.getMinimumArmiesToMove()
                == pendingConquest.getMaximumArmiesToMove();
    }

    private void completeConquestMovement(
            final GameUiContext gameUiContext,
            final Player defender,
            final PendingConquest pendingConquest,
            final int armiesToMove,
            final Runnable closeMovementPopup
    ) {
        controller.completeConquest(
                gameUiContext.gameState,
                armiesToMove
        );
        closeMovementPopup.run();
        resetAttackSelection(gameUiContext);
        publishGameplayMessage(
                gameUiContext,
                armiesToMove
                        + " "
                        + LocaleService.getString("GameMainUI.ArmyMoved")
                        + pendingConquest.getSource().getName()
                        + " "
                        + LocaleService.getString("GameMainUI.to")
                        + pendingConquest.getDestination().getName()
                        + "."
        );
        if (shouldShowWinnerScreen(gameUiContext.gameState)) {
            gameUiContext.stage.setScene(createWinnerScene(
                    gameUiContext.stage,
                    gameUiContext.backSceneSupplier,
                    gameUiContext.gameState
            ));
        }
    }

    boolean shouldShowWinnerScreen(final GameState gameState) {
        return gameState.getGameFinished();
    }

    private Scene createWinnerScene(
            final Stage stage,
            final Supplier<Scene> backSceneSupplier,
            final GameState gameState
    ) {
        return new WinnerView().createScene(
                gameState.getWinner(),
                () -> stage.setScene(backSceneSupplier.get())
        );
    }

    private Button createArrowButton(
            final String imagePath,
            final String fallbackText
    ) {
        Button button = new Button();
        URL imageUrl = getClass().getResource(imagePath);
        if (imageUrl == null) {
            button.setText(fallbackText);
            button.setStyle("-fx-background-color: transparent;"
                    + " -fx-font-size: 16px;"
                    + " -fx-font-weight: bold;"
                    + " -fx-text-fill: #f2c94c;"
                    + " -fx-cursor: hand;");
        } else {
            button.setStyle("-fx-background-color: transparent;"
                    + " -fx-background-image: url('"
                    + imageUrl.toExternalForm()
                    + "');"
                    + " -fx-background-repeat: no-repeat;"
                    + " -fx-background-position: center;"
                    + " -fx-background-size: contain;"
                    + " -fx-cursor: hand;");
        }
        button.setAlignment(Pos.CENTER);
        button.setMinSize(54, 34);
        button.setPrefSize(54, 34);
        return button;
    }

    final int adjustConquestArmyCount(
            final int currentArmies,
            final int adjustment,
            final int minimumArmies,
            final int maximumArmies
    ) {
        return Math.max(
                minimumArmies,
                Math.min(maximumArmies, currentArmies + adjustment)
        );
    }

    private void resetAttackSelection(
            final GameUiContext gameUiContext
    ) {
        gameUiContext.attackingTerritory = null;
        gameUiContext.defendingTerritory = null;
        gameUiContext.territoryMarkers.values().forEach(
                marker -> marker.button.setSelected(false)
        );
        gameUiContext.selectionLabel.setText(
                LocaleService.getString("GameMainUI.SelNone"));
        refreshAllTerritoryMarkers(gameUiContext);
        refreshGameStatus(gameUiContext);
    }

    private void endAttackPhase(final GameUiContext gameUiContext) {
        if (gameUiContext.gameState.isConquestMoveRequired()) {
            ShowNotifPopUp(
                    gameUiContext.stage,
                    LocaleService.getString("GameMainUI.AttackPhase"),
                    LocaleService.getString("GameMainUI.RequiredConquest"),
                    () -> { }
            );
            return;
        }
        controller.completeAttackPhase(gameUiContext.gameState);
        applyConfiguredPhaseAutomation(gameUiContext.gameState);
        resetAttackSelection(gameUiContext);
    }

    private void completeCurrentPhase(
            final GameUiContext gameUiContext
    ) {
        if (gameUiContext.gameState.getCurrentPhase() == GamePhase.ATTACK) {
            endAttackPhase(gameUiContext);
        } else if (gameUiContext.gameState.getCurrentPhase()
                == GamePhase.FORTIFY) {
            endFortifyPhase(gameUiContext);
        }
    }

    private void endFortifyPhase(final GameUiContext gameUiContext) {
        String playerName =
                gameUiContext.gameState.getCurrentPlayer().getName();
        skipFortificationFromMap(gameUiContext.gameState);
        gameUiContext.fortifySourceTerritory = null;
        publishGameplayMessage(
                gameUiContext,
                playerName
                + " "
                + LocaleService.getString("GameMainUI.EndFortifyNoMove")
        );
        clearTerritorySelection(gameUiContext);
        refreshAllTerritoryMarkers(gameUiContext);
        refreshGameStatus(gameUiContext);
    }

    private void clearTerritorySelection(
            final GameUiContext gameUiContext
    ) {
        gameUiContext.territoryMarkers.values().forEach(
                marker -> marker.button.setSelected(false)
        );
    }

    void skipFortificationFromMap(final GameState gameState) {
        controller.skipFortification(gameState);
        applyConfiguredPhaseAutomation(gameState);
    }

    void placeReinforcementFromMap(
            final GameState gameState,
            final Territory territory
    ) {
        Player currentPlayer = gameState.getCurrentPlayer();
        controller.placeReinforcements(
                currentPlayer,
                territory,
                INITIAL_ARMIES_PER_CLICK,
                gameState
        );
        if (gameState.getCurrentPhase() == GamePhase.ATTACK) {
            applyConfiguredPhaseAutomation(gameState);
        }
    }

    private void applyConfiguredPhaseAutomation(
            final GameState gameState
    ) {
        if (Main.PLAYER_REINFORCE_ARMY_PLACEMENT_SIMULATION_FOR_TEST
                && gameState.getCurrentPhase() == GamePhase.REINFORCEMENT) {
            setupSimulationService.simulateReinforcementPlacement(gameState);
        }
        if (Main.PLAYER_AUTO_SKIPPED_ATTACK_PHASE_FOR_TEST
                && gameState.getCurrentPhase() == GamePhase.ATTACK
                && !gameState.isConquestMoveRequired()) {
            controller.completeAttackPhase(gameState);
        }
        if (Main.PLAYER_AUTO_SKIPPED_FORTIFY_PHASE_FOR_TEST
                && gameState.getCurrentPhase() == GamePhase.FORTIFY) {
            controller.skipFortification(gameState);
        }
    }

    private void showCurrentSetupStagePopup(
            Stage stage,
            GameState gameState
    ) {
        if (gameState.getCurrentPhase() != GamePhase.SETUP) {
            return;
        }
        if (gameState.getSetupStage() == SetupStage.TERRITORY_SELECTION) {
            ShowNotifPopUp(
                    stage,
                    LocaleService.getString("GameMainUI.TerritorySelection"),
                    LocaleService.getString(
                            "GameMainUI.TerritorySelectionExtend"),
                    () -> { }
            );
        } else if (gameState.getSetupStage()
                == SetupStage.INITIAL_ARMY_PLACEMENT) {
            showInitialArmyPlacementPopup(stage);
        }
    }

    private void showInitialArmyPlacementPopup(final Stage stage) {
        ShowNotifPopUp(
                stage,
                LocaleService.getString("GameMainUI.InitialPlacement"),
                LocaleService.getString("GameMainUI.InitialPlacementExtended"),
                () -> { }
        );
    }

    private void refreshAllTerritoryMarkers(
            GameUiContext gameUiContext
    ) {
        gameUiContext.territoryMarkers.forEach((territory, marker) -> {
            refreshTerritoryMarker(
                    marker.button,
                    marker.tooltip,
                    territory,
                    marker.button.isSelected()
            );
            refreshTerritoryButtonSelectableState(
                    marker.button,
                    gameUiContext,
                    territory
            );
        });
    }

    private void refreshSelectionLabel(
            Label selectionLabel,
            GameState gameState,
            String territoryName,
            String errorMessage
    ) {
        Territory territory = findTerritory(gameState, territoryName);
        String ownerName = territory.getOwner() == null
                ? LocaleService.getString("GameMainUI.Unowned")
                : territory.getOwner().getName();
        String text = LocaleService.getString("GameMainUI.SelectedTerritory")
                + territoryName
                + " "
                + LocaleService.getString("GameMainUI.Owner")
                + ownerName
                + LocaleService.getString("GameMainUI.Armies")
                + territory.getArmyCount();
        if (!errorMessage.isEmpty()) {
            text += " | " + errorMessage;
        }
        selectionLabel.setText(text);
    }

    private void refreshGameStatus(final GameUiContext gameUiContext) {
        gameUiContext.synchronizeReinforcementGrant();
        String statusText = gameStatusText(
                gameUiContext.gameState,
                gameUiContext.reinforcementArmiesGranted,
                gameUiContext.defendingTerritory,
                gameUiContext.fortifySourceTerritory
        );
        gameUiContext.gameStatusLabel.setText(statusText);
        gameUiContext.boardScreenView.refreshPhase(
                gameUiContext.gameState.getCurrentPhase()
        );
        gameUiContext.boardScreenView.refreshPlayers(
                gameUiContext.gameState.getCurrentPlayer()
        );
        gameUiContext.boardScreenView.refreshContinentBonuses(
                continentBonusContributors(gameUiContext.gameState)
        );
        publishPhaseAndPlayerChanges(gameUiContext);
        refreshEndPhaseButton(gameUiContext);
    }

    String gameStatusText(
            final GameState gameState,
            final int reinforcementArmiesGranted
    ) {
        return gameStatusText(
                gameState,
                reinforcementArmiesGranted,
                null,
                null
        );
    }

    String gameStatusText(
            final GameState gameState,
            final int reinforcementArmiesGranted,
            final Territory defendingTerritory
    ) {
        return gameStatusText(
                gameState,
                reinforcementArmiesGranted,
                defendingTerritory,
                null
        );
    }

    String gameStatusText(
            final GameState gameState,
            final int reinforcementArmiesGranted,
            final Territory defendingTerritory,
            final Territory fortifySourceTerritory
    ) {
        Player currentPlayer = gameState.getCurrentPlayer();
        if (gameState.getCurrentPhase() == GamePhase.SETUP
                && gameState.getSetupStage()
                == SetupStage.TERRITORY_SELECTION) {
            return LocaleService.getString("GameMainUI.UnownedChoose");
        }
        if (gameState.getCurrentPhase() == GamePhase.SETUP
                && gameState.getSetupStage()
                == SetupStage.INITIAL_ARMY_PLACEMENT) {
            return LocaleService.getString("GameMainUI.PlaceArmiesOwned")
                    + LocaleService.getString("GameMainUI.ArmiesRemaining")
                    + currentPlayer.getRemainingArmiesToPlace();
        }
        if (gameState.getCurrentPhase() == GamePhase.REINFORCEMENT) {
            return LocaleService.getString("GameMainUI.PlaceAll")
                    + reinforcementArmiesGranted
                    + " "
                    + LocaleService.getString("GameMainUI.ReinforceOnYourTerr")
                    + " "
                    + LocaleService.getString("GameMainUI.ArmiesRemaining")
                    + currentPlayer.getRemainingArmiesToPlace();
        }
        if (gameState.getCurrentPhase() == GamePhase.ATTACK) {
            if (gameState.isConquestMoveRequired()) {
                PendingConquest pendingConquest =
                        gameState.getPendingConquest();
                return
                        LocaleService.getString(
                                "GameMainUI.CompleteConquestMove"
                        )
                        + pendingConquest.getMinimumArmiesToMove()
                        + " "
                        + LocaleService.getString("GameMainUI.to")
                        + pendingConquest.getMaximumArmiesToMove()
                        + " "
                        + LocaleService.getString("GameMainUI.ArmiesFrom")
                        + pendingConquest.getSource().getName()
                        + " "
                        + LocaleService.getString("GameMainUI.to")
                        + pendingConquest.getDestination().getName()
                        + ".";
            }
            if (defendingTerritory == null) {
                return LocaleService.getString("GameMainUI.SelectEnemy");
            }
            return LocaleService.getString("GameMainUI.Target")
                    + defendingTerritory.getName()
                    + " "
                    + LocaleService.getString(
                            "GameMainUI.SelAdjacentTerritories");
        }
        if (gameState.getCurrentPhase() == GamePhase.FORTIFY) {
            if (fortifySourceTerritory == null) {
                return
                        LocaleService.getString(
                                "GameMainUI.TransferFromTerritory"
                        );
            }
            return
                    LocaleService.getString("GameMainUI.TransferFrom")
                    + fortifySourceTerritory.getName()
                    + " "
                    + LocaleService.getString("GameMainUI.TransferTo");
        }
        return gameState.getGameFinished()
                ? LocaleService.getString("GameMainUI.GameComplete")
                : LocaleService.getString("GameMainUI.FollowInstructions");
    }

    List<Continent> continentBonusContributors(final GameState gameState) {
        List<Continent> contributors = new ArrayList<>();
        if (gameState.getCurrentPhase() != GamePhase.REINFORCEMENT) {
            return contributors;
        }
        Player player = gameState.getCurrentPlayer();
        for (Continent continent : Continent.values()) {
            if (controller.controlsContinent(
                    player,
                    continent,
                    gameState
            )) {
                contributors.add(continent);
            }
        }
        return contributors;
    }

    private void publishPhaseAndPlayerChanges(
            final GameUiContext gameUiContext
    ) {
        Player currentPlayer = gameUiContext.gameState.getCurrentPlayer();
        GamePhase currentPhase = gameUiContext.gameState.getCurrentPhase();
        if (gameUiContext.observedPlayer != currentPlayer) {
            publishGameplayMessage(
                    gameUiContext,
                    LocaleService.getString("GameMainUI.ControlPasses")
                            + currentPlayer.getName() + "."
            );
            gameUiContext.boardScreenView.showPlayerTransition(currentPlayer);
            gameUiContext.observedPlayer = currentPlayer;
        }
        if (gameUiContext.observedPhase != currentPhase) {
            if (currentPhase == GamePhase.REINFORCEMENT
                    || currentPhase == GamePhase.ATTACK
                    || currentPhase == GamePhase.FORTIFY) {
                publishGameplayMessage(
                        gameUiContext,
                        phaseDisplayName(currentPhase)
                        + LocaleService.getString("GameMainUI.PhaseStarted")
                );
            }
            gameUiContext.observedPhase = currentPhase;
        }
    }

    private String phaseDisplayName(final GamePhase phase) {
        switch (phase) {
            case REINFORCEMENT:
                return LocaleService.getString("GameMainUI.Reinforcement");
            case ATTACK:
                return LocaleService.getString("GameMainUI.AttackStage");
            case FORTIFY:
                return LocaleService.getString("GameMainUI.FortifyStage");
            default:
                return phase.toString();
        }
    }

    private void publishGameplayMessage(
            final GameUiContext gameUiContext,
            final String message
    ) {
        gameUiContext.boardScreenView.publishMessage(message);
    }

    private void refreshTerritoryMarker(
            ToggleButton territoryButton,
            Tooltip territoryTooltip,
            Territory territory,
            boolean selected
    ) {
        territoryButton.setText(
                Integer.toString(territory.getArmyCount()));
        String ownerName = territory.getOwner() == null
                ? LocaleService.getString("GameMainUI.Unowned")
                : territory.getOwner().getName();
        territoryTooltip.setText(
                territory.getName()
                        + " "
                        + LocaleService.getString("GameMainUI.Owner")
                        + ownerName
                        + " "
                        + LocaleService.getString("GameMainUI.Armies")
                        + territory.getArmyCount());
        territoryButton.setStyle(
                territoryButtonStyle(
                        selected,
                        territory,
                        !territoryButton.isDisabled()
                ));
    }

    boolean shouldEnableTerritoryButton(
            final GameState gameState,
            final Territory territory
    ) {
        return shouldEnableTerritoryButton(
                gameState,
                territory,
                null,
                null
        );
    }

    boolean shouldEnableTerritoryButton(
            final GameState gameState,
            final Territory territory,
            final Territory defendingTerritory
    ) {
        return shouldEnableTerritoryButton(
                gameState,
                territory,
                defendingTerritory,
                null
        );
    }

    boolean shouldEnableTerritoryButton(
            final GameState gameState,
            final Territory territory,
            final Territory defendingTerritory,
            final Territory fortifySourceTerritory
    ) {
        if (gameState.getGameFinished()) {
            return false;
        }
        if (gameState.isConquestMoveRequired()) {
            return false;
        }
        if (gameState.getCurrentPhase() == GamePhase.REINFORCEMENT) {
            return gameState.getCurrentPlayer().equals(territory.getOwner());
        }
        if (gameState.getCurrentPhase() == GamePhase.ATTACK) {
            if (defendingTerritory == null) {
                return controller.findAttackableTargets(
                        gameState).contains(territory);
            }
            return controller.findValidAttackingTerritories(
                    gameState,
                    defendingTerritory
            ).contains(territory);
        }
        if (gameState.getCurrentPhase() == GamePhase.FORTIFY) {
            if (fortifySourceTerritory == null) {
                return hasFortifyDestination(gameState, territory);
            }
            return controller.canFortify(
                    gameState,
                    gameState.getCurrentPlayer(),
                    fortifySourceTerritory,
                    territory,
                    FORTIFY_ARMIES_PER_TRANSFER
            );
        }
        return true;
    }

    private void refreshTerritoryButtonSelectableState(
            final ToggleButton territoryButton,
            final GameUiContext gameUiContext,
            final Territory territory
    ) {
        boolean selectable = shouldEnableTerritoryButton(
                gameUiContext.gameState,
                territory,
                gameUiContext.defendingTerritory,
                gameUiContext.fortifySourceTerritory
        );
        if (!selectable && territoryButton.isSelected()) {
            territoryButton.setSelected(false);
        }
        territoryButton.setVisible(true);
        territoryButton.setManaged(true);
        territoryButton.setDisable(!selectable);
        territoryButton.setStyle(territoryButtonStyle(
                territoryButton.isSelected(),
                territory,
                selectable
        ));
    }

    private void refreshEndPhaseButton(
            final GameUiContext gameUiContext
    ) {
        GamePhase phase = gameUiContext.gameState.getCurrentPhase();
        boolean visible = (phase == GamePhase.ATTACK
                || phase == GamePhase.FORTIFY)
                && !gameUiContext.gameState.getGameFinished();
        gameUiContext.endPhaseButton.setText(
                phaseCompletionButtonText(gameUiContext.gameState)
        );
        gameUiContext.endPhaseButton.setVisible(visible);
        gameUiContext.endPhaseButton.setManaged(visible);
        gameUiContext.endPhaseButton.setDisable(
                phase == GamePhase.ATTACK
                        && gameUiContext.gameState.isConquestMoveRequired()
        );
    }

    String phaseCompletionButtonText(final GameState gameState) {
        return gameState.getCurrentPhase() == GamePhase.FORTIFY
                ? LocaleService.getString("GameMainUI.EndFortify")
                : LocaleService.getString("GameMainUI.EndAttack");
    }

    public void ShowYesNoPopup(Stage ownerStage,
                               String titleText,
                               String contentText,
                               Runnable yesAction,
                               Runnable noAction) {
        GamePopupView.showYesNo(
                ownerStage,
                titleText,
                contentText,
                yesAction,
                noAction
        );
    }

    public void ShowNotifPopUp(Stage ownerStage,
                               String titleText,
                               String contentText,
                               Runnable okAction) {
        GamePopupView.showNotification(
                ownerStage,
                titleText,
                contentText,
                okAction
        );
    }

    public void ShowPopUp(Stage ownerStage,
                          String titleText,
                          String contentText,
                          String firstButtonText,
                          String secondButtonText,
                          Runnable firstAction,
                          Runnable secondAction) {
        GamePopupView.showChoice(
                ownerStage,
                titleText,
                contentText,
                firstButtonText,
                secondButtonText,
                firstAction,
                secondAction
        );
    }

    private void configureContinueBattleButton(final Button button) {
        button.setMinWidth(300);
        button.setPrefWidth(300);
    }

    private String statusLabelStyle() {
        return "-fx-background-color: rgba(20, 14, 6, 0.78);"
                + " -fx-background-radius: 14;"
                + " -fx-text-fill: white;"
                + " -fx-font-size: 12px;"
                + " -fx-font-weight: bold;"
                + " -fx-padding: 8 12;";
    }

    private String territoryButtonStyle(
            boolean selected,
            Territory territory,
            boolean selectable
    ) {
        String backgroundColor = territoryColor(territory);
        String textColor = territoryTextColor(territory);
        String borderColor = selected && selectable ? "white" : "#4b3104";
        double borderWidth = selected && selectable ? 2.5 : 1.2;
        double opacity = selectable ? 1.0 : 0.48;
        String cursor = selectable ? "hand" : "default";
        return "-fx-background-color: " + backgroundColor + ";"
                + " -fx-text-fill: " + textColor + ";"
                + " -fx-font-size: 10px;"
                + " -fx-font-weight: bold;"
                + " -fx-padding: 0;"
                + " -fx-background-radius: 20;"
                + " -fx-border-radius: 20;"
                + " -fx-border-color: " + borderColor + ";"
                + " -fx-border-width: " + borderWidth + ";"
                + " -fx-opacity: " + opacity + ";"
                + " -fx-cursor: " + cursor + ";";
    }

    private String territoryColor(Territory territory) {
        if (territory.getOwner() == null) {
            return "#f6cf45";
        }

        PlayerColor color = territory.getOwner().getColor();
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
                        "Unsupported player color: " + color);
        }
    }

    private String territoryTextColor(Territory territory) {
        if (territory.getOwner() == null) {
            return "#4b3104";
        }
        PlayerColor color = territory.getOwner().getColor();
        return color == PlayerColor.YELLOW || color == PlayerColor.WHITE
                ? "#211507"
                : "white";
    }

    private static final class GameUiContext {

        private final Stage stage;
        private final Label selectionLabel;
        private final Label gameStatusLabel;
        private final GameState gameState;
        private final boolean simulateInitialArmyPlacement;
        private final Supplier<Scene> backSceneSupplier;
        private final Map<Territory, TerritoryMarker> territoryMarkers =
                new HashMap<>();
        private Player reinforcementPlayer;
        private Player observedPlayer;
        private GamePhase observedPhase;
        private int reinforcementArmiesGranted;
        private Territory attackingTerritory;
        private Territory defendingTerritory;
        private Territory fortifySourceTerritory;
        private Button endPhaseButton;
        private BoardScreenView boardScreenView;

        private GameUiContext(
                Stage newStage,
                Label newSelectionLabel,
                Label newGameStatusLabel,
                GameState newGameState,
                boolean newSimulateInitialArmyPlacement,
                Supplier<Scene> newBackSceneSupplier
        ) {
            stage = newStage;
            selectionLabel = newSelectionLabel;
            gameStatusLabel = newGameStatusLabel;
            gameState = newGameState;
            simulateInitialArmyPlacement =
                    newSimulateInitialArmyPlacement;
            backSceneSupplier = newBackSceneSupplier;
            observedPlayer = gameState.getCurrentPlayer();
            observedPhase = gameState.getCurrentPhase();
        }

        private void synchronizeReinforcementGrant() {
            if (gameState.getCurrentPhase() == GamePhase.REINFORCEMENT
                    && gameState.getCurrentPlayer() != reinforcementPlayer) {
                reinforcementPlayer = gameState.getCurrentPlayer();
                reinforcementArmiesGranted =
                        reinforcementPlayer.getRemainingArmiesToPlace();
            }
        }
    }

    private static final class TerritoryMarker {

        private final ToggleButton button;
        private final Tooltip tooltip;

        private TerritoryMarker(
                ToggleButton newButton,
                Tooltip newTooltip
        ) {
            button = newButton;
            tooltip = newTooltip;
        }
    }
}

