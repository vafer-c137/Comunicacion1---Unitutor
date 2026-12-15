package org.example.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.example.services.TutoringService;
import org.example.view.ui.Components;

import java.util.Locale;
import java.util.Objects;

public class UniTutorApp extends Application {

    private final TutoringService service = new TutoringService();
    private final StackPane root = new StackPane();

    @Override
    public void init() {
        Locale.setDefault(Components.SPANISH);
    }

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(root, 1240, 800);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/styles/unitutor.css")).toExternalForm());

        stage.setTitle("UniTutor");
        stage.getIcons().add(appIcon());
        stage.setMinWidth(1080);
        stage.setMinHeight(700);
        stage.setScene(scene);
        showLogin();
        stage.show();
    }

    private void showLogin() {
        root.getChildren().setAll(new LoginView(service, this::showMain).getView());
    }

    private void showMain(int studentId, String studentName) {
        AppContext context = new AppContext(studentId, studentName, service, root);
        root.getChildren().setAll(new MainLayout(context, this::showLogin).getView());
    }

    private static Image appIcon() {
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return Components.logoMark(64).snapshot(parameters, null);
    }
}
