package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.Territory;
import service.LocaleService;
import service.PlayerColor;

import java.net.URL;

final class GamePopupView {

    static final double WIDTH = 600;
    static final double HEIGHT = 448;
    private static final String BUTTON_STYLESHEET =
            "/ui/styles/buttons.css";

    private GamePopupView() {
    }

    static void showYesNo(
            final Stage ownerStage,
            final String titleText,
            final String contentText,
            final Runnable yesAction,
            final Runnable noAction
    ) {
        showChoice(
                ownerStage,
                titleText,
                contentText,
                LocaleService.getString("Popup.Yes"),
                LocaleService.getString("Popup.No"),
                yesAction,
                noAction
        );
    }

    static void showAttackConfirmation(
            final Stage ownerStage,
            final Territory attackingTerritory,
            final Territory defendingTerritory,
            final int attackerDice,
            final int defenderDice,
            final Runnable yesAction,
            final Runnable noAction
    ) {
        Stage popupStage = createStage(ownerStage);
        Button yesButton = createActionButton(
                LocaleService.getString("Popup.Yes"),
                yesAction,
                popupStage
        );
        Button noButton = createActionButton(
                LocaleService.getString("Popup.No"),
                noAction,
                popupStage
        );

        TextFlow attackQuestion = new TextFlow(
                createQuestionText(
                        LocaleService.getString("Popup.Attack")
                ),
                createTerritoryText(
                        defendingTerritory.getName(),
                        playerColor(defendingTerritory.getOwner().getColor())
                ),
                createQuestionText(" "
                + LocaleService.getString("Popup.From")),
                createTerritoryText(
                        attackingTerritory.getName(),
                        playerColor(attackingTerritory.getOwner().getColor())
                ),
                createQuestionText("?")
        );
        attackQuestion.setMaxWidth(420);
        attackQuestion.setTextAlignment(
                javafx.scene.text.TextAlignment.CENTER
        );
        Label diceSummary = createContent(
                LocaleService.getString("Popup.AttackerDice")
                        + attackerDice
                        + " "
                        + LocaleService.getString("Popup.DefenderDice")
                        + defenderDice
        );
        diceSummary.setAlignment(Pos.CENTER);

        VBox contentBox = new VBox(
                28,
                createTitle(
                        LocaleService.getString("Popup.ConfirmAttack")
                ),
                attackQuestion,
                diceSummary,
                createButtonRow(yesButton, noButton)
        );
        configureContentBox(contentBox);
        show(popupStage, contentBox);
    }

    static void showBattleResult(
            final Stage ownerStage,
            final int attackerLosses,
            final int defenderLosses,
            final String armySummary,
            final String additionalText,
            final Runnable okAction
    ) {
        Stage popupStage = createStage(ownerStage);
        Button okButton = new Button(
                LocaleService.getString("Popup.OK")
        );
        configureButton(okButton);
        okButton.setOnAction(event -> {
            okAction.run();
            popupStage.close();
        });

        TextFlow losses = new TextFlow(
                createResultText(
                        LocaleService.getString("Popup.AttackerLost")
                ),
                createLossText(attackerLosses),
                createResultText(" "
                + LocaleService.getString("Popup.DefenderLost")),
                createLossText(defenderLosses),
                createResultText(" "
                + LocaleService.getString("Popup.army"))
        );
        losses.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        losses.setMaxWidth(430);
        Label summary = createContent(armySummary);
        summary.setAlignment(Pos.CENTER);
        Label details = createContent(additionalText);
        details.setAlignment(Pos.CENTER);
        details.setVisible(!additionalText.isEmpty());
        details.setManaged(!additionalText.isEmpty());

        VBox contentBox = new VBox(
                22,
                createTitle(
                        LocaleService.getString("Popup.BattleResult")
                ),
                losses,
                summary,
                details,
                okButton
        );
        configureContentBox(contentBox);
        show(popupStage, contentBox);
    }

    static void showNotification(
            final Stage ownerStage,
            final String titleText,
            final String contentText,
            final Runnable okAction
    ) {
        Stage popupStage = createStage(ownerStage);
        Button okButton = new Button(
                LocaleService.getString("Popup.OK")
        );
        configureButton(okButton);
        okButton.setOnAction(event -> {
            okAction.run();
            popupStage.close();
        });

        VBox contentBox = new VBox(
                24,
                createTitle(titleText),
                createContent(contentText),
                okButton
        );
        configureContentBox(contentBox);
        show(popupStage, contentBox);
    }

    static void showChoice(
            final Stage ownerStage,
            final String titleText,
            final String contentText,
            final String firstButtonText,
            final String secondButtonText,
            final Runnable firstAction,
            final Runnable secondAction
    ) {
        Stage popupStage = createStage(ownerStage);
        Button firstButton = createActionButton(
                firstButtonText,
                firstAction,
                popupStage
        );
        Button secondButton = createActionButton(
                secondButtonText,
                secondAction,
                popupStage
        );

        VBox contentBox = new VBox(
                40,
                createTitle(titleText),
                createContent(contentText),
                createButtonRow(firstButton, secondButton)
        );
        configureContentBox(contentBox);
        show(popupStage, contentBox);
    }

    static StackPane createRoot(final VBox contentBox) {
        return createRoot(contentBox, WIDTH, HEIGHT);
    }

    static StackPane createRoot(
            final VBox contentBox,
            final double width,
            final double height
    ) {
        StackPane root = new StackPane();
        root.setPrefSize(width, height);
        root.setMinSize(width, height);
        root.setMaxSize(width, height);

        URL backgroundUrl =
                GamePopupView.class.getResource("/ui/images/pop-up-bg.png");
        ImageView backgroundView = new ImageView(
                new Image(backgroundUrl.toExternalForm())
        );
        backgroundView.setFitWidth(width);
        backgroundView.setFitHeight(height);
        backgroundView.setPreserveRatio(false);
        backgroundView.setMouseTransparent(true);
        backgroundView.setManaged(false);
        root.getChildren().add(backgroundView);

        StackPane popupFrame = new StackPane();
        popupFrame.getStyleClass().add("image-popup-frame");
        popupFrame.setMouseTransparent(true);
        root.getChildren().add(popupFrame);

        root.getChildren().add(contentBox);
        StackPane.setAlignment(contentBox, Pos.CENTER);
        return root;
    }

    static Label createTitle(final String titleText) {
        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 28px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: white;");
        return title;
    }

    static Label createContent(final String contentText) {
        Label content = new Label(contentText);
        content.setWrapText(true);
        content.setMaxWidth(350);
        content.setStyle("-fx-font-size: 14px;"
                + " -fx-text-fill: rgba(255,255,255,0.88);"
                + " -fx-background-color: transparent;"
                + " -fx-padding: 0;");
        return content;
    }

    static void configureButton(final Button button) {
        configureButton(button, "image-popup-button");
    }

    static void configureDangerButton(final Button button) {
        configureButton(button, "image-popup-button-red");
    }

    static void addStylesheet(final Scene scene) {
        scene.getStylesheets().add(
                GamePopupView.class
                        .getResource(BUTTON_STYLESHEET)
                        .toExternalForm()
        );
    }

    static void configureOverlayButton(final Button button) {
        button.getStyleClass().add("image-overlay-button");
        button.setMinSize(180, 50);
        button.setPrefSize(180, 50);
    }

    private static Stage createStage(final Stage ownerStage) {
        Stage popupStage = new Stage(StageStyle.TRANSPARENT);
        popupStage.initOwner(ownerStage);
        popupStage.initModality(Modality.WINDOW_MODAL);
        popupStage.setResizable(false);
        return popupStage;
    }

    private static Button createActionButton(
            final String text,
            final Runnable action,
            final Stage popupStage
    ) {
        Button button = new Button(text);
        configureButton(button);
        button.setOnAction(event -> {
            action.run();
            popupStage.close();
        });
        return button;
    }

    private static Text createQuestionText(final String text) {
        Text questionText = new Text(text);
        questionText.setStyle("-fx-font-size: 20px;"
                + " -fx-fill: rgba(255,255,255,0.9);");
        return questionText;
    }

    private static Text createTerritoryText(
            final String text,
            final String borderColor
    ) {
        Text territoryText = new Text(text);
        territoryText.setStyle("-fx-font-size: 22px;"
                + " -fx-font-weight: bold;"
                + " -fx-fill: black;"
                + " -fx-stroke: " + borderColor + ";"
                + " -fx-stroke-width: 1.4;");
        return territoryText;
    }

    private static Text createResultText(final String text) {
        Text resultText = new Text(text);
        resultText.setStyle("-fx-font-size: 17px;"
                + " -fx-fill: rgba(255,255,255,0.9);");
        return resultText;
    }

    private static Text createLossText(final int losses) {
        Text lossText = new Text(Integer.toString(losses));
        lossText.setStyle("-fx-font-size: 26px;"
                + " -fx-font-weight: bold;"
                + " -fx-fill: #ef4444;");
        return lossText;
    }

    private static String playerColor(final PlayerColor color) {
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

    private static StackPane createButtonRow(
            final Button firstButton,
            final Button secondButton
    ) {
        StackPane row = new StackPane();
        VBox buttons = new VBox(10, firstButton, secondButton);
        buttons.setAlignment(Pos.CENTER);
        row.getChildren().add(buttons);
        return row;
    }

    private static void configureContentBox(final VBox contentBox) {
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(28, 30, 24, 30));
        contentBox.setMaxSize(WIDTH, HEIGHT);
    }

    private static void configureButton(
            final Button button,
            final String styleClass
    ) {
        button.getStyleClass().add(styleClass);
        button.setMinSize(180, 60);
        button.setPrefSize(180, 60);
        button.setEffect(new ColorAdjust(-0.04, 0.14, -0.03, 0.08));
    }

    private static void show(
            final Stage popupStage,
            final VBox contentBox
    ) {
        Scene scene = new Scene(createRoot(contentBox), WIDTH, HEIGHT);
        scene.setFill(Color.TRANSPARENT);
        addStylesheet(scene);
        popupStage.setScene(scene);
        popupStage.show();
    }
}

