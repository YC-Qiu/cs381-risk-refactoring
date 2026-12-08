package ui;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;

public final class UiPositionAdjustmentTool {

    private static final double MOVE_STEP = 2;

    private final TextField positionDisplay;
    private Selection selected;

    public UiPositionAdjustmentTool(TextField positionDisplay) {
        this.positionDisplay = positionDisplay;
        updateDisplay();
    }

    public void install(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
    }

    public void register(Node node,
                         DoubleSupplier xSupplier,
                         DoubleSupplier ySupplier,
                         DoubleConsumer xUpdater,
                         DoubleConsumer yUpdater) {
        node.setOnMouseClicked(event -> select(new Selection(
                node,
                xSupplier,
                ySupplier,
                xUpdater,
                yUpdater
        )));
    }

    private void select(Selection newSelection) {
        if (selected != null) {
            selected.node.setEffect(null);
        }
        selected = newSelection;
        selected.node.setEffect(new DropShadow(8, Color.web("#00e5ff")));
        updateDisplay();
    }

    private void handleKeyPressed(KeyEvent event) {
        if (selected == null || !isArrowKey(event.getCode())) {
            return;
        }

        double x = selected.xSupplier.getAsDouble();
        double y = selected.ySupplier.getAsDouble();
        if (event.getCode() == KeyCode.LEFT) {
            x -= MOVE_STEP;
        } else if (event.getCode() == KeyCode.RIGHT) {
            x += MOVE_STEP;
        } else if (event.getCode() == KeyCode.UP) {
            y -= MOVE_STEP;
        } else if (event.getCode() == KeyCode.DOWN) {
            y += MOVE_STEP;
        }

        selected.xUpdater.accept(x);
        selected.yUpdater.accept(y);
        updateDisplay();
        event.consume();
    }

    private boolean isArrowKey(KeyCode keyCode) {
        return keyCode == KeyCode.LEFT
                || keyCode == KeyCode.RIGHT
                || keyCode == KeyCode.UP
                || keyCode == KeyCode.DOWN;
    }

    private void updateDisplay() {
        if (selected == null) {
            positionDisplay.clear();
            return;
        }

        positionDisplay.setText(String.format(
                "%.0f, %.0f",
                selected.xSupplier.getAsDouble(),
                selected.ySupplier.getAsDouble()
        ));
    }

    private static final class Selection {
        private final Node node;
        private final DoubleSupplier xSupplier;
        private final DoubleSupplier ySupplier;
        private final DoubleConsumer xUpdater;
        private final DoubleConsumer yUpdater;

        private Selection(Node node,
                          DoubleSupplier xSupplier,
                          DoubleSupplier ySupplier,
                          DoubleConsumer xUpdater,
                          DoubleConsumer yUpdater) {
            this.node = node;
            this.xSupplier = xSupplier;
            this.ySupplier = ySupplier;
            this.xUpdater = xUpdater;
            this.yUpdater = yUpdater;
        }
    }
}

