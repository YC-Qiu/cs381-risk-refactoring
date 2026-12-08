package ui;

import java.net.URL;
import java.util.Objects;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Player;
import service.LocaleService;

final class WinnerView {

    static final String BACKGROUND_RESOURCE =
            "/ui/images/win-phase-bg.png";
    private static final double SCENE_WIDTH = 1280;
    private static final double SCENE_HEIGHT = 720;

    Scene createScene(
            final Player winner,
            final Runnable returnToMenu
    ) {
        Objects.requireNonNull(winner, "winner");
        Objects.requireNonNull(returnToMenu, "returnToMenu");

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #24180d;");
        addBackground(root);

        Label title = new Label(
                LocaleService.getString("Winner.Victory")
        );
        title.setStyle("-fx-font-size: 52px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #5a2f0c;"
                + " -fx-effect: dropshadow(gaussian,"
                + " rgba(255, 226, 143, 0.8), 8, 0.3, 0, 2);");

        Label winnerLabel = new Label(winnerHeadline(winner));
        winnerLabel.setStyle("-fx-font-size: 38px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #211507;");

        Label message = new Label(
                LocaleService.getString("Winner.HasConquered")
        );
        message.setStyle("-fx-font-size: 20px;"
                + " -fx-text-fill: #5a2f0c;");

        Button returnButton = new Button(
                LocaleService.getString("Winner.ReturnMain")
        );
        GamePopupView.configureOverlayButton(returnButton);
        returnButton.setMinSize(220, 58);
        returnButton.setPrefSize(220, 58);
        returnButton.setOnAction(event -> returnToMenu.run());

        VBox content = new VBox(
                18,
                title,
                winnerLabel,
                message,
                returnButton
        );
        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(700);
        content.setTranslateY(34);
        root.getChildren().add(content);

        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
        GamePopupView.addStylesheet(scene);
        return scene;
    }

    static String winnerHeadline(final Player winner) {
        return winner.getName() + " Wins!";
    }

    private void addBackground(final StackPane root) {
        URL backgroundUrl = WinnerView.class.getResource(
                BACKGROUND_RESOURCE
        );
        if (backgroundUrl == null) {
            throw new IllegalStateException(
                    "Winner background is missing: " + BACKGROUND_RESOURCE
            );
        }
        ImageView backgroundView = new ImageView(
                new Image(backgroundUrl.toExternalForm())
        );
        backgroundView.setPreserveRatio(false);
        backgroundView.fitWidthProperty().bind(root.widthProperty());
        backgroundView.fitHeightProperty().bind(root.heightProperty());
        backgroundView.setManaged(false);
        backgroundView.setMouseTransparent(true);
        root.getChildren().add(backgroundView);
    }
}

