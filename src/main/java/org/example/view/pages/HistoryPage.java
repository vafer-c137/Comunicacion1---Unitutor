package org.example.view.pages;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.models.TutoringSession;
import org.example.view.AppContext;
import org.example.view.ui.Components;
import org.example.view.ui.Icons;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.example.view.ui.Components.label;

public class HistoryPage extends BasePage {

    private static final String ALL = "Todas";
    private static final String INDIVIDUAL = "Individuales";
    private static final String GROUP = "Grupales";
    private static final DateTimeFormatter MONTH_TITLE = DateTimeFormatter.ofPattern("MMMM yyyy", Components.SPANISH);

    private final ToggleGroup filter = new ToggleGroup();
    private final Label summary = label("", "muted");
    private List<TutoringSession> past = List.of();

    public HistoryPage(AppContext context) {
        super(context);
        Button refresh = Components.iconButton(Icons.REFRESH, "Actualizar");
        refresh.setOnAction(e -> refresh());

        HBox segmented = Components.segmented(filter, ALL, INDIVIDUAL, GROUP);
        filter.selectedToggleProperty().addListener((obs, old, value) -> render());
        HBox toolbar = new HBox(12, segmented, Components.spacer(), summary);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        setTop(Components.pageHeader("Historial", "Las tutorías a las que ya asististe.", refresh), toolbar);
    }

    @Override
    public void refresh() {
        load(() -> context.service().enrolled(context.studentId()).stream()
                .filter(TutoringSession::isPast)
                .sorted(Comparator.comparing(TutoringSession::dateTime).reversed())
                .toList(), list -> {
            past = list;
            render();
        });
    }

    private void render() {
        String kind = filter.getSelectedToggle() == null ? ALL : (String) filter.getSelectedToggle().getUserData();
        List<TutoringSession> shown = past.stream()
                .filter(s -> kind.equals(ALL)
                        || (kind.equals(INDIVIDUAL) && s.kind() == TutoringSession.Kind.INDIVIDUAL)
                        || (kind.equals(GROUP) && s.kind() == TutoringSession.Kind.GROUP))
                .toList();
        summary.setText(shown.size() == 1 ? "1 tutoría completada" : shown.size() + " tutorías completadas");

        if (shown.isEmpty()) {
            show(Components.emptyState(Icons.HISTORY, "Aún no tienes historial",
                    "Cuando completes tus tutorías aparecerán aquí.", null));
            return;
        }

        Map<YearMonth, List<TutoringSession>> byMonth = shown.stream().collect(Collectors.groupingBy(
                s -> YearMonth.from(s.dateTime()), LinkedHashMap::new, Collectors.toList()));

        VBox groups = new VBox(16);
        byMonth.forEach((month, sessions) -> {
            VBox rows = new VBox(10);
            sessions.forEach(s -> rows.getChildren().add(
                    Components.sessionRow(s, Components.chip("Completada", "success"))));
            Node card = Components.card(
                    label(Components.capitalize(MONTH_TITLE.format(month)), "card-title"), rows);
            groups.getChildren().add(card);
        });
        show(groups);
    }
}
