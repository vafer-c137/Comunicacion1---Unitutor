package org.example.view.pages;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import org.example.models.TutoringSession;
import org.example.view.AppContext;
import org.example.view.PageId;
import org.example.view.ui.Async;
import org.example.view.ui.Components;
import org.example.view.ui.Dialogs;
import org.example.view.ui.Icons;
import org.example.view.ui.Toast;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.example.view.ui.Components.label;

public class MyTutoringsPage extends BasePage {

    private static final String[] WEEKDAYS = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"};
    private static final DateTimeFormatter MONTH_TITLE = DateTimeFormatter.ofPattern("MMMM yyyy", Components.SPANISH);

    private List<TutoringSession> sessions = List.of();
    private YearMonth month = YearMonth.now();
    private LocalDate selected;

    public MyTutoringsPage(AppContext context) {
        super(context);
        Button refresh = Components.iconButton(Icons.REFRESH, "Actualizar");
        refresh.setOnAction(e -> refresh());
        setTop(Components.pageHeader("Mis tutorías",
                "Consulta tu calendario y gestiona tus sesiones programadas.", refresh));
    }

    @Override
    public void refresh() {
        load(() -> context.service().enrolled(context.studentId()), list -> {
            sessions = list;
            render();
        });
    }

    private void render() {
        Node calendar = calendarCard();
        Node list = listCard();
        HBox.setHgrow(list, Priority.ALWAYS);
        HBox layout = new HBox(16, calendar, list);
        layout.setAlignment(Pos.TOP_LEFT);
        show(layout);
    }

    // ---------- Calendar ----------

    private Node calendarCard() {
        Button previous = Components.iconButton(Icons.CHEVRON_LEFT, "Mes anterior");
        previous.setOnAction(e -> {
            month = month.minusMonths(1);
            render();
        });
        Button next = Components.iconButton(Icons.CHEVRON_RIGHT, "Mes siguiente");
        next.setOnAction(e -> {
            month = month.plusMonths(1);
            render();
        });
        Label title = label(Components.capitalize(MONTH_TITLE.format(month)), "calendar-title");
        Button today = Components.button("Hoy", "link-button");
        today.setOnAction(e -> {
            month = YearMonth.now();
            selected = LocalDate.now();
            render();
        });
        HBox header = new HBox(6, title, Components.spacer(), today, previous, next);
        header.setAlignment(Pos.CENTER_LEFT);

        GridPane grid = new GridPane();
        grid.setHgap(4);
        grid.setVgap(4);
        for (int i = 0; i < 7; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / 7);
            grid.getColumnConstraints().add(column);
            Label weekday = label(WEEKDAYS[i], "calendar-weekday");
            weekday.setMaxWidth(Double.MAX_VALUE);
            weekday.setAlignment(Pos.CENTER);
            grid.add(weekday, i, 0);
        }

        LocalDate first = month.atDay(1);
        LocalDate start = first.minusDays(first.getDayOfWeek().getValue() - 1L);
        for (int i = 0; i < 42; i++) {
            LocalDate date = start.plusDays(i);
            grid.add(dayCell(date), i % 7, 1 + i / 7);
        }

        HBox legend = new HBox(16, legendItem("dot-individual", "Individual"), legendItem("dot-group", "Grupal"));
        legend.setAlignment(Pos.CENTER_LEFT);

        VBox card = Components.card(header, grid, legend);
        card.setPrefWidth(370);
        card.setMinWidth(340);
        card.setMaxWidth(370);
        return card;
    }

    private Node dayCell(LocalDate date) {
        Label number = label(String.valueOf(date.getDayOfMonth()), "day-number");
        HBox dots = new HBox(3);
        dots.setAlignment(Pos.CENTER);
        dots.setMinHeight(6);
        List<TutoringSession> daySessions = sessionsOn(date);
        daySessions.stream().limit(3).forEach(s -> {
            Circle dot = new Circle(3);
            dot.getStyleClass().add(s.kind() == TutoringSession.Kind.INDIVIDUAL ? "dot-individual" : "dot-group");
            dots.getChildren().add(dot);
        });

        VBox cell = new VBox(3, number, dots);
        cell.setAlignment(Pos.CENTER);
        cell.getStyleClass().add("calendar-day");
        cell.setMaxWidth(Double.MAX_VALUE);
        cell.setPrefHeight(48);
        if (!YearMonth.from(date).equals(month)) cell.getStyleClass().add("other-month");
        if (date.equals(LocalDate.now())) cell.getStyleClass().add("today");
        if (!daySessions.isEmpty()) cell.getStyleClass().add("has-events");
        if (date.equals(selected)) cell.getStyleClass().add("selected");

        cell.setOnMouseClicked(e -> {
            month = YearMonth.from(date);
            selected = date.equals(selected) ? null : date;
            render();
        });
        return cell;
    }

    private Node legendItem(String dotClass, String text) {
        Circle dot = new Circle(4);
        dot.getStyleClass().add(dotClass);
        Label label = new Label(text, dot);
        label.setGraphicTextGap(6);
        label.getStyleClass().add("muted-small");
        return label;
    }

    private List<TutoringSession> sessionsOn(LocalDate date) {
        return sessions.stream().filter(s -> s.dateTime().toLocalDate().equals(date)).toList();
    }

    // ---------- Session list ----------

    private Node listCard() {
        List<TutoringSession> shown = selected == null
                ? sessions.stream().filter(s -> !s.isPast()).toList()
                : sessionsOn(selected);

        Label title = label(selected == null ? "Próximas sesiones" : Components.longDate(selected), "card-title");
        HBox header = new HBox(10, title, Components.chip(String.valueOf(shown.size()), "individual"), Components.spacer());
        header.setAlignment(Pos.CENTER_LEFT);
        if (selected != null) {
            Button all = Components.button("Ver todas las próximas", "link-button");
            all.setOnAction(e -> {
                selected = null;
                render();
            });
            header.getChildren().add(all);
        }

        VBox rows = new VBox(10);
        if (shown.isEmpty()) {
            Button explore = null;
            if (selected == null) {
                explore = Components.primaryButton("Buscar tutorías");
                explore.setOnAction(e -> context.navigate(PageId.ENROLL));
            }
            rows.getChildren().add(Components.emptyState(Icons.EVENT,
                    selected == null ? "No tienes tutorías próximas" : "Sin tutorías este día",
                    selected == null ? "Inscríbete en una sesión y aparecerá en tu calendario."
                            : "Elige otro día marcado en el calendario.",
                    explore));
        }
        for (TutoringSession session : shown) {
            rows.getChildren().add(Components.sessionRow(session, trailing(session)));
        }
        return Components.card(header, rows);
    }

    private Node trailing(TutoringSession session) {
        if (session.isPast()) {
            return Components.chip("Completada", "success");
        }
        Button cancel = Components.button("Cancelar", "button-danger-ghost");
        cancel.setOnAction(e -> Dialogs.confirm(context.overlay(), "Cancelar tutoría",
                "Se liberará tu lugar y la sesión volverá a estar disponible para otros estudiantes.",
                EnrollPage.details(session), "Sí, cancelar", true, () -> cancel(session)));
        return cancel;
    }

    private void cancel(TutoringSession session) {
        Async.run(() -> context.service().cancel(session, context.studentId()), ok -> {
            if (ok) {
                Toast.success(context.overlay(), "Cancelaste la tutoría de " + session.subjectName() + ".");
            } else {
                Toast.error(context.overlay(), "No se pudo cancelar la tutoría. Inténtalo de nuevo.");
            }
            refresh();
        }, error -> Toast.error(context.overlay(), "Ocurrió un error al cancelar. Inténtalo de nuevo."));
    }
}
