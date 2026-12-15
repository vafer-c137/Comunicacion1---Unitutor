package org.example.view.ui;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** In-window modal dialogs drawn over the current screen. */
public final class Dialogs {

    private Dialogs() {
    }

    public static void confirm(StackPane host, String title, String message, Node details,
                               String confirmText, boolean danger, Runnable onConfirm) {
        StackPane scrim = new StackPane();
        scrim.getStyleClass().add("dialog-scrim");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("dialog-title");
        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("dialog-message");
        messageLabel.setWrapText(true);

        Button back = Components.secondaryButton("Volver");
        Button confirm = danger ? Components.dangerButton(confirmText) : Components.primaryButton(confirmText);
        confirm.setDefaultButton(true);
        HBox actions = new HBox(10, back, confirm);
        actions.setAlignment(Pos.CENTER_RIGHT);

        VBox box = new VBox(14, titleLabel, messageLabel);
        if (details != null) {
            box.getChildren().add(details);
        }
        box.getChildren().add(actions);
        box.getStyleClass().add("dialog");
        box.setMaxWidth(460);
        box.setMaxHeight(Region.USE_PREF_SIZE);
        scrim.getChildren().add(box);

        Runnable close = () -> {
            FadeTransition fade = new FadeTransition(Duration.millis(120), scrim);
            fade.setToValue(0);
            fade.setOnFinished(e -> host.getChildren().remove(scrim));
            fade.play();
        };
        back.setOnAction(e -> close.run());
        confirm.setOnAction(e -> {
            close.run();
            onConfirm.run();
        });
        scrim.setOnMouseClicked(e -> {
            if (e.getTarget() == scrim) {
                close.run();
            }
        });
        scrim.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                close.run();
                e.consume();
            }
        });

        host.getChildren().add(scrim);
        scrim.setOpacity(0);
        box.setScaleX(0.96);
        box.setScaleY(0.96);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(150), scrim);
        fadeIn.setToValue(1);
        ScaleTransition grow = new ScaleTransition(Duration.millis(150), box);
        grow.setToX(1);
        grow.setToY(1);
        fadeIn.play();
        grow.play();
        confirm.requestFocus();
    }
}
