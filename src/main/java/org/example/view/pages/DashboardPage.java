package org.example.view.pages;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.example.models.TutoringSession;
import org.example.view.AppContext;
import org.example.view.PageId;
import org.example.view.ui.Components;
import org.example.view.ui.Icons;

import java.time.LocalDate;
import java.util.List;

import static org.example.view.ui.Components.label;

public class DashboardPage extends BasePage {

    private record Data(List<TutoringSession> enrolled, List<TutoringSession> available) {
    }

    public DashboardPage(AppContext context) {
        super(context);
        Button refresh = Components.iconButton(Icons.REFRESH, "Actualizar");
        refresh.setOnAction(e -> refresh());
        setTop(Components.pageHeader(
                "Hola, " + Components.firstName(context.studentName()),
                Components.longDate(LocalDate.now()) + " · Este es el resumen de tus tutorías.",
                refresh));
    }

    @Override
    public void refresh() {
        int id = context.studentId();
        load(() -> new Data(context.service().enrolled(id), context.service().available(id)), this::render);
    }

    private void render(Data data) {
        List<TutoringSession> upcoming = data.enrolled().stream().filter(s -> !s.isPast()).toList();
        long individual = upcoming.stream().filter(s -> s.kind() == TutoringSession.Kind.INDIVIDUAL).count();
        long completed = data.enrolled().stream().filter(TutoringSession::isPast).count();

        HBox stats = new HBox(16,
                statCard(Icons.EVENT, upcoming.size(), "Próximas tutorías", "violet"),
                statCard(Icons.PERSON, individual, "Individuales", "coral"),
                statCard(Icons.GROUP, upcoming.size() - individual, "Grupales", "teal"),
                statCard(Icons.CHECK_CIRCLE, completed, "Completadas", "green"));

        Node hero = upcoming.isEmpty() ? emptyHero() : nextSessionHero(upcoming.get(0));
        Node available = availableCard(data.available());
        HBox.setHgrow(hero, Priority.ALWAYS);
        HBox middle = new HBox(16, hero, available);

        show(new VBox(16, stats, middle, upcomingCard(upcoming)));
    }

    private Node statCard(String iconPath, long value, String text, String color) {
        StackPane badge = new StackPane(Components.icon(iconPath, 20));
        badge.getStyleClass().addAll("stat-icon", "stat-icon-" + color);
        VBox numbers = new VBox(0, label(String.valueOf(value), "stat-value"), label(text, "stat-label"));
        HBox card = new HBox(14, badge, numbers);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().addAll("card", "stat-card");
        card.setPrefWidth(200);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private Node nextSessionHero(TutoringSession next) {
        Label eyebrow = label("TU PRÓXIMA TUTORÍA", "hero-eyebrow");
        Label relative = label(Components.relative(next.dateTime()), "hero-chip");
        HBox top = new HBox(10, eyebrow, Components.spacer(), relative);
        top.setAlignment(Pos.CENTER_LEFT);

        Label title = label(next.subjectName(), "hero-title");
        title.setWrapText(true);

        HBox meta = new HBox(22,
                heroMeta(Icons.PERSON, next.tutor()),
                heroMeta(Icons.EVENT, Components.longDate(next.dateTime().toLocalDate())),
                heroMeta(Icons.CLOCK, Components.time(next.dateTime()) + " h"));
        meta.setAlignment(Pos.CENTER_LEFT);

        HBox chips = new HBox(8, label(next.kind().label(), "hero-tag"),
                label(next.modality() == null ? "—" : next.modality(), "hero-tag"));

        Button open = Components.button("Ver en mi calendario", "button-light");
        open.setOnAction(e -> context.navigate(PageId.MY_TUTORINGS));

        VBox hero = new VBox(14, top, title, meta, chips, Components.spacer(), open);
        hero.getStyleClass().add("hero-card");
        return hero;
    }

    private Node emptyHero() {
        Label title = label("No tienes tutorías próximas", "hero-title");
        Label text = label("Explora las sesiones disponibles y reserva tu lugar en pocos pasos.", "hero-text");
        text.setWrapText(true);
        Button explore = Components.button("Buscar tutorías", "button-light");
        explore.setOnAction(e -> context.navigate(PageId.ENROLL));
        VBox hero = new VBox(12, label("TU PRÓXIMA TUTORÍA", "hero-eyebrow"), title, text, Components.spacer(), explore);
        hero.getStyleClass().add("hero-card");
        return hero;
    }

    private Label heroMeta(String iconPath, String text) {
        Label label = new Label(text, Components.icon(iconPath, 16));
        label.getStyleClass().add("hero-meta");
        label.setGraphicTextGap(8);
        return label;
    }

    private Node availableCard(List<TutoringSession> available) {
        HBox header = new HBox(10, label("Disponibles para ti", "card-title"), Components.spacer(),
                Components.chip(String.valueOf(available.size()), "individual"));
        header.setAlignment(Pos.CENTER_LEFT);

        VBox list = new VBox(4);
        if (available.isEmpty()) {
            Label none = label("No hay sesiones abiertas por ahora.", "muted");
            none.setWrapText(true);
            list.getChildren().add(none);
        }
        for (TutoringSession session : available.stream().limit(3).toList()) {
            Label subject = label(session.subjectName(), "mini-title");
            Label when = label(Components.shortDate(session.dateTime().toLocalDate()) + " · "
                    + Components.time(session.dateTime()) + " h", "muted-small");
            VBox text = new VBox(2, subject, when);
            HBox.setHgrow(text, Priority.ALWAYS);
            text.setMinWidth(0);
            HBox row = new HBox(10, text, Components.kindChip(session));
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("mini-row");
            list.getChildren().add(row);
        }

        Button explore = Components.primaryButton("Explorar tutorías");
        explore.setGraphic(Components.icon(Icons.ARROW_RIGHT, 16));
        explore.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
        explore.setMaxWidth(Double.MAX_VALUE);
        explore.setOnAction(e -> context.navigate(PageId.ENROLL));

        VBox card = Components.card(header, list, Components.spacer(), explore);
        card.setPrefWidth(340);
        card.setMinWidth(300);
        return card;
    }

    private Node upcomingCard(List<TutoringSession> upcoming) {
        Button calendar = Components.button("Ver calendario", "link-button");
        calendar.setOnAction(e -> context.navigate(PageId.MY_TUTORINGS));
        HBox header = new HBox(10, label("Próximas sesiones", "card-title"), Components.spacer(), calendar);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox rows = new VBox(10);
        if (upcoming.isEmpty()) {
            rows.getChildren().add(Components.emptyState(Icons.EVENT, "Tu agenda está libre",
                    "Cuando te inscribas en una tutoría aparecerá aquí.", null));
        }
        upcoming.stream().limit(4).forEach(s -> rows.getChildren().add(Components.sessionRow(s, null)));
        VBox card = Components.card(header, rows);
        card.setMinHeight(Region.USE_PREF_SIZE);
        return card;
    }
}
