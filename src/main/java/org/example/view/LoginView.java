package org.example.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import org.example.config.DatabaseConnection;
import org.example.repositories.StudentRepository;
import org.example.services.TutoringService;
import org.example.view.ui.Async;
import org.example.view.ui.Components;
import org.example.view.ui.Icons;

import java.time.Year;
import java.util.function.BiConsumer;

import static org.example.view.ui.Components.label;

public class LoginView {

    private final TutoringService service;
    private final BiConsumer<Integer, String> onLogin;
    private final HBox root = new HBox();

    private final TextField idField = new TextField();
    private final Label errorLabel = new Label();
    private final Button loginButton = Components.primaryButton("Ingresar");

    public LoginView(TutoringService service, BiConsumer<Integer, String> onLogin) {
        this.service = service;
        this.onLogin = onLogin;
        root.getStyleClass().add("login-root");

        Node brand = brandPane();
        HBox.setHgrow(brand, Priority.ALWAYS);
        root.getChildren().addAll(brand, formPane());
    }

    public Node getView() {
        return root;
    }

    private Node brandPane() {
        Pane decoration = new Pane();
        Circle big = new Circle(190);
        big.getStyleClass().add("login-bubble");
        big.centerXProperty().bind(decoration.widthProperty().multiply(0.92));
        big.setCenterY(70);
        Circle small = new Circle(240);
        small.getStyleClass().add("login-bubble");
        small.setCenterX(-40);
        small.centerYProperty().bind(decoration.heightProperty().multiply(0.98));
        Circle tiny = new Circle(46);
        tiny.getStyleClass().add("login-bubble-strong");
        tiny.centerXProperty().bind(decoration.widthProperty().multiply(0.78));
        tiny.centerYProperty().bind(decoration.heightProperty().multiply(0.72));
        decoration.getChildren().addAll(big, small, tiny);
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(decoration.widthProperty());
        clip.heightProperty().bind(decoration.heightProperty());
        decoration.setClip(clip);

        HBox logo = new HBox(14, Components.logoMark(48), label("UniTutor", "login-brand-name"));
        logo.setAlignment(Pos.CENTER_LEFT);

        Label headline = label("Tu apoyo académico,\norganizado en un solo lugar.", "login-headline");
        headline.setWrapText(true);
        Label lead = label("Reserva tutorías con tus docentes, sigue tu calendario y lleva el control de tu aprendizaje.",
                "login-lead");
        lead.setWrapText(true);
        lead.setMaxWidth(460);

        VBox features = new VBox(14,
                feature("Tutorías individuales y grupales"),
                feature("Búsqueda por materia, fecha o tutor"),
                feature("Calendario y cancelación en un clic"));

        VBox text = new VBox(22, headline, lead, features);
        VBox content = new VBox(logo, Components.spacer(), text, Components.spacer(),
                label("© " + Year.now() + " UniTutor", "login-footer"));
        content.setPadding(new Insets(48, 56, 40, 56));

        StackPane brand = new StackPane(decoration, content);
        brand.getStyleClass().add("login-brand");
        brand.setMinWidth(480);
        return brand;
    }

    private Node feature(String text) {
        Region check = Components.icon(Icons.CHECK_CIRCLE, 20);
        check.getStyleClass().add("login-feature-icon");
        Label label = new Label(text, check);
        label.setGraphicTextGap(12);
        label.getStyleClass().add("login-feature");
        return label;
    }

    private Node formPane() {
        Label title = label("Bienvenido", "login-title");
        Label subtitle = label("Ingresa tu ID de estudiante para acceder a tus tutorías.", "page-subtitle");
        subtitle.setWrapText(true);

        idField.setPromptText("Ej. 1024");
        idField.getStyleClass().add("input-bare");
        idField.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,9}") ? change : null));
        HBox.setHgrow(idField, Priority.ALWAYS);
        HBox inputGroup = new HBox(10, Components.icon(Icons.PERSON, 18), idField);
        inputGroup.setAlignment(Pos.CENTER_LEFT);
        inputGroup.getStyleClass().add("input-group");
        idField.focusedProperty().addListener((obs, was, focused) -> {
            if (focused) inputGroup.getStyleClass().add("focused");
            else inputGroup.getStyleClass().remove("focused");
        });
        idField.textProperty().addListener((obs, old, value) -> hideError());

        errorLabel.setGraphic(Components.icon(Icons.ERROR, 16));
        errorLabel.setGraphicTextGap(8);
        errorLabel.getStyleClass().add("form-error");
        errorLabel.setWrapText(true);
        errorLabel.managedProperty().bind(errorLabel.visibleProperty());
        errorLabel.setVisible(false);

        loginButton.getStyleClass().add("button-large");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setDefaultButton(true);
        loginButton.setOnAction(e -> login());

        Label hint = label("¿No conoces tu ID? Consúltalo con la coordinación académica.", "hint");
        hint.setWrapText(true);

        VBox fieldBox = new VBox(8, label("ID de estudiante", "field-label"), inputGroup, errorLabel);
        VBox form = new VBox(26, new VBox(8, title, subtitle), fieldBox, loginButton, hint);
        form.setMaxWidth(360);
        form.setAlignment(Pos.CENTER_LEFT);

        StackPane pane = new StackPane(form);
        pane.getStyleClass().add("login-form-pane");
        pane.setPadding(new Insets(40));
        pane.setMinWidth(460);
        pane.setPrefWidth(520);
        return pane;
    }

    private void login() {
        String text = idField.getText().trim();
        if (text.isEmpty()) {
            showError("Escribe tu ID de estudiante.");
            return;
        }
        int studentId = Integer.parseInt(text);
        setBusy(true);
        Async.run(() -> {
            if (!DatabaseConnection.isAvailable()) {
                throw new IllegalStateException("database unavailable");
            }
            if (!StudentRepository.existsById(studentId)) {
                return null;
            }
            service.loadSubjects();
            return StudentRepository.getStudentName(studentId);
        }, name -> {
            setBusy(false);
            if (name == null) {
                showError("No encontramos un estudiante con ese ID.");
            } else {
                onLogin.accept(studentId, name.isBlank() ? "Estudiante" : name);
            }
        }, error -> {
            setBusy(false);
            showError("No se pudo conectar con la base de datos. Verifica que MySQL esté en ejecución.");
        });
    }

    private void setBusy(boolean busy) {
        idField.setDisable(busy);
        loginButton.setDisable(busy);
        if (busy) {
            ProgressIndicator spinner = new ProgressIndicator();
            spinner.getStyleClass().add("button-spinner");
            spinner.setPrefSize(16, 16);
            loginButton.setGraphic(spinner);
            loginButton.setText("Verificando…");
        } else {
            loginButton.setGraphic(null);
            loginButton.setText("Ingresar");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        idField.requestFocus();
    }

    private void hideError() {
        errorLabel.setVisible(false);
    }
}
