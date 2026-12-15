package org.example.view.ui;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public final class Toast {

    private Toast() {
    }

    public static void success(StackPane host, String message) {
        show(host, message, true);
    }

    public static void error(StackPane host, String message) {
        show(host, message, false);
    }

    private static void show(StackPane host, String message, boolean success) {
        Region icon = Components.icon(success ? Icons.CHECK_CIRCLE : Icons.ERROR, 18);
        icon.getStyleClass().add(success ? "toast-icon-success" : "toast-icon-error");

        Label toast = new Label(message, icon);
        toast.getStyleClass().add("toast");
        toast.setGraphicTextGap(12);
        toast.setWrapText(true);
        toast.setMaxWidth(400);
        toast.setMaxHeight(Region.USE_PREF_SIZE);
        toast.setMouseTransparent(true);
        StackPane.setAlignment(toast, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(toast, new Insets(24));
        host.getChildren().add(toast);

        toast.setOpacity(0);
        toast.setTranslateY(16);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), toast);
        fadeIn.setToValue(1);
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(200), toast);
        slideIn.setToY(0);
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), toast);
        fadeOut.setToValue(0);

        SequentialTransition animation = new SequentialTransition(
                new ParallelTransition(fadeIn, slideIn),
                new PauseTransition(Duration.seconds(3.2)),
                fadeOut);
        animation.setOnFinished(e -> host.getChildren().remove(toast));
        animation.play();
    }
}
