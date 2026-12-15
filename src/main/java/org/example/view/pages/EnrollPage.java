package org.example.view.pages;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.example.models.Subject;
import org.example.models.TutoringSession;
import org.example.view.AppContext;
import org.example.view.ui.Async;
import org.example.view.ui.Components;
import org.example.view.ui.Dialogs;
import org.example.view.ui.Icons;
import org.example.view.ui.Toast;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.example.view.ui.Components.label;

public class EnrollPage extends BasePage {

    private static final String ALL = "Todas";
    private static final String INDIVIDUAL = "Individuales";
    private static final String GROUP = "Grupales";
    private static final Subject ALL_SUBJECTS = new Subject(0, "Todas las materias", "");
    private static final double MIN_CARD_WIDTH = 290;
    private static final double GAP = 16;

    private final ToggleGroup kindGroup = new ToggleGroup();
    private final ComboBox<Subject> subjectBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker();
    private final TextField searchField = new TextField();
    private final Label resultCount = label("", "muted");
    private final FlowPane grid = new FlowPane(GAP, GAP);

    private List<TutoringSession> all = List.of();
    private boolean loaded;

    public EnrollPage(AppContext context) {
        super(context);
        Button refresh = Components.iconButton(Icons.REFRESH, "Actualizar");
        refresh.setOnAction(e -> refresh());
        setTop(Components.pageHeader("Inscribirse a una tutoría",
                "Encuentra sesiones individuales o grupales y reserva tu lugar.", refresh), toolbar());

        grid.widthProperty().addListener((obs, old, width) -> resizeCards());
    }

    private Node toolbar() {
        HBox segmented = Components.segmented(kindGroup, ALL, INDIVIDUAL, GROUP);
        kindGroup.selectedToggleProperty().addListener((obs, old, value) -> applyFilters());

        searchField.setPromptText("Buscar por tutor o materia");
        searchField.getStyleClass().add("input-bare");
        searchField.textProperty().addListener((obs, old, value) -> applyFilters());
        HBox.setHgrow(searchField, Priority.ALWAYS);
        HBox search = new HBox(10, Components.icon(Icons.SEARCH, 18), searchField);
        search.setAlignment(Pos.CENTER_LEFT);
        search.getStyleClass().add("input-group");
        searchField.focusedProperty().addListener((obs, was, focused) -> {
            if (focused) search.getStyleClass().add("focused");
            else search.getStyleClass().remove("focused");
        });
        HBox.setHgrow(search, Priority.ALWAYS);
        search.setMinWidth(180);

        subjectBox.getItems().setAll(ALL_SUBJECTS);
        subjectBox.getSelectionModel().select(ALL_SUBJECTS);
        subjectBox.setPrefWidth(200);
        subjectBox.valueProperty().addListener((obs, old, value) -> applyFilters());

        datePicker.setPromptText("Cualquier fecha");
        datePicker.setPrefWidth(170);
        datePicker.setEditable(false);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault());
        datePicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : format.format(date);
            }

            @Override
            public LocalDate fromString(String text) {
                return text == null || text.isBlank() ? null : LocalDate.parse(text, format);
            }
        });
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });
        datePicker.valueProperty().addListener((obs, old, value) -> applyFilters());

        Button clear = Components.secondaryButton("Limpiar filtros");
        clear.setOnAction(e -> clearFilters());

        HBox top = new HBox(12, segmented, Components.spacer(), resultCount);
        top.setAlignment(Pos.CENTER_LEFT);
        HBox filters = new HBox(12, search, subjectBox, datePicker, clear);
        filters.setAlignment(Pos.CENTER_LEFT);

        VBox toolbar = new VBox(14, top, filters);
        toolbar.getStyleClass().addAll("card", "toolbar");
        return toolbar;
    }

    @Override
    public void refresh() {
        loaded = false;
        int id = context.studentId();
        load(() -> {
            if (context.service().subjects().isEmpty()) {
                context.service().loadSubjects();
            }
            return context.service().available(id);
        }, sessions -> {
            all = sessions;
            Subject selected = subjectBox.getValue();
            List<Subject> subjects = new ArrayList<>();
            subjects.add(ALL_SUBJECTS);
            subjects.addAll(context.service().subjects());
            subjectBox.getItems().setAll(subjects);
            subjectBox.setValue(subjects.contains(selected) ? selected : ALL_SUBJECTS);
            loaded = true;
            applyFilters();
        });
    }

    private void clearFilters() {
        loaded = false;
        kindGroup.selectToggle(kindGroup.getToggles().get(0));
        subjectBox.setValue(ALL_SUBJECTS);
        datePicker.setValue(null);
        searchField.clear();
        loaded = true;
        applyFilters();
    }

    private void applyFilters() {
        if (!loaded) {
            return;
        }
        String kind = kindGroup.getSelectedToggle() == null ? ALL : (String) kindGroup.getSelectedToggle().getUserData();
        Subject subject = subjectBox.getValue();
        LocalDate date = datePicker.getValue();
        String text = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);

        List<TutoringSession> filtered = all.stream()
                .filter(s -> kind.equals(ALL)
                        || (kind.equals(INDIVIDUAL) && s.kind() == TutoringSession.Kind.INDIVIDUAL)
                        || (kind.equals(GROUP) && s.kind() == TutoringSession.Kind.GROUP))
                .filter(s -> subject == null || subject.id() == 0 || s.subjectId() == subject.id())
                .filter(s -> date == null || s.dateTime().toLocalDate().equals(date))
                .filter(s -> text.isEmpty()
                        || s.tutor().toLowerCase(Locale.ROOT).contains(text)
                        || s.subjectName().toLowerCase(Locale.ROOT).contains(text))
                .toList();

        resultCount.setText(filtered.size() == 1 ? "1 tutoría disponible" : filtered.size() + " tutorías disponibles");

        if (all.isEmpty()) {
            show(Components.emptyState(Icons.SCHOOL, "No hay tutorías disponibles",
                    "Por ahora no hay sesiones abiertas. Vuelve a revisar más tarde.", null));
            return;
        }
        if (filtered.isEmpty()) {
            Button clear = Components.secondaryButton("Limpiar filtros");
            clear.setOnAction(e -> clearFilters());
            show(Components.emptyState(Icons.SEARCH, "Sin resultados",
                    "Ninguna tutoría coincide con los filtros. Prueba con otra materia, fecha o tutor.", clear));
            return;
        }
        grid.getChildren().setAll(filtered.stream().map(this::sessionCard).toList());
        resizeCards();
        show(grid);
    }

    private void resizeCards() {
        double width = grid.getWidth();
        if (width <= 0) {
            return;
        }
        int columns = Math.max(1, (int) ((width + GAP) / (MIN_CARD_WIDTH + GAP)));
        double cardWidth = Math.floor((width - GAP * (columns - 1)) / columns) - 1;
        grid.getChildren().forEach(node -> ((Region) node).setPrefWidth(cardWidth));
    }

    private Node sessionCard(TutoringSession session) {
        HBox chips = new HBox(6, Components.kindChip(session),
                Components.chip(session.modality() == null ? "—" : session.modality(), "neutral"),
                Components.spacer(), label(Components.relative(session.dateTime()), "relative"));
        chips.setAlignment(Pos.CENTER_LEFT);

        Label title = label(session.subjectName(), "card-title");
        title.setWrapText(true);
        title.setMinHeight(Region.USE_PREF_SIZE);

        VBox meta = new VBox(9,
                Components.meta(Icons.PERSON, session.tutor()),
                Components.meta(Icons.EVENT, Components.longDate(session.dateTime().toLocalDate())),
                Components.meta(Icons.CLOCK, Components.time(session.dateTime()) + " h"),
                Components.meta(Icons.GROUP, Components.spotsText(session)));

        Button enroll = Components.primaryButton("Inscribirme");
        enroll.setMaxWidth(Double.MAX_VALUE);
        enroll.setOnAction(e -> confirmEnroll(session));

        VBox card = Components.card(chips, title, meta, Components.spacer(), enroll);
        card.getStyleClass().add("session-card");
        card.setMinWidth(MIN_CARD_WIDTH - 40);
        return card;
    }

    private void confirmEnroll(TutoringSession session) {
        Dialogs.confirm(context.overlay(), "Confirmar inscripción",
                "¿Quieres reservar tu lugar en esta tutoría?", details(session),
                "Inscribirme", false, () -> enroll(session));
    }

    private void enroll(TutoringSession session) {
        Async.run(() -> context.service().enroll(session, context.studentId()), ok -> {
            if (ok) {
                Toast.success(context.overlay(), "¡Listo! Te inscribiste en " + session.subjectName() + ".");
            } else {
                Toast.error(context.overlay(),
                        "No se pudo completar la inscripción. Es posible que la tutoría ya no tenga cupos.");
            }
            refresh();
        }, error -> Toast.error(context.overlay(), "Ocurrió un error al inscribirte. Inténtalo de nuevo."));
    }

    static Node details(TutoringSession session) {
        Label subject = label(session.subjectName(), "row-title");
        VBox box = new VBox(8, subject,
                Components.meta(Icons.PERSON, session.tutor()),
                Components.meta(Icons.EVENT, Components.longDate(session.dateTime().toLocalDate())
                        + " · " + Components.time(session.dateTime()) + " h"),
                Components.meta(Icons.BOOK, session.kind().label() + " · "
                        + (session.modality() == null ? "—" : session.modality())));
        box.getStyleClass().add("dialog-details");
        return box;
    }
}
