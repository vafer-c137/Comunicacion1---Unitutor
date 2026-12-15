package org.example.view.ui;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import org.example.models.TutoringSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/** Small building blocks shared by every screen. */
public final class Components {

    public static final Locale SPANISH = Locale.forLanguageTag("es-ES");
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", SPANISH);
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("d MMM yyyy", SPANISH);
    private static final DateTimeFormatter MONTH_ABBR = DateTimeFormatter.ofPattern("MMM", SPANISH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private Components() {
    }

    // ---------- Formatting ----------

    public static String capitalize(String text) {
        return text == null || text.isEmpty() ? "" : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    public static String longDate(LocalDate date) {
        return capitalize(LONG_DATE.format(date));
    }

    public static String shortDate(LocalDate date) {
        return SHORT_DATE.format(date).replace(".", "");
    }

    public static String time(LocalDateTime dateTime) {
        return TIME.format(dateTime);
    }

    public static String relative(LocalDateTime dateTime) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), dateTime.toLocalDate());
        if (days == 0) return "Hoy";
        if (days == 1) return "Mañana";
        if (days == -1) return "Ayer";
        if (days > 1) return days < 30 ? "En " + days + " días" : "En " + (days / 30) + (days < 60 ? " mes" : " meses");
        long ago = -days;
        return ago < 30 ? "Hace " + ago + " días" : "Hace " + (ago / 30) + (ago < 60 ? " mes" : " meses");
    }

    public static String initials(String fullName) {
        StringBuilder initials = new StringBuilder();
        for (String part : fullName.trim().split("\\s+")) {
            if (!part.isEmpty() && initials.length() < 2) {
                initials.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return initials.length() == 0 ? "?" : initials.toString();
    }

    public static String firstName(String fullName) {
        String trimmed = fullName.trim();
        int space = trimmed.indexOf(' ');
        return space > 0 ? trimmed.substring(0, space) : trimmed;
    }

    public static String spotsText(TutoringSession session) {
        if (session.kind() == TutoringSession.Kind.INDIVIDUAL) {
            return "Sesión 1 a 1";
        }
        return session.spots() == 1 ? "1 cupo disponible" : session.spots() + " cupos disponibles";
    }

    // ---------- Basic nodes ----------

    /** Icon drawn from a 24x24 SVG path, scaled uniformly and centered in a size x size box. */
    public static Region icon(String svgPath, double size) {
        SVGPath path = new SVGPath();
        path.setContent(svgPath);
        path.getStyleClass().add("icon");
        double extent = Math.max(path.getLayoutBounds().getWidth(), path.getLayoutBounds().getHeight());
        double scale = size * 0.92 / (extent > 0 ? extent : 24.0);
        path.setScaleX(scale);
        path.setScaleY(scale);
        StackPane box = new StackPane(new Group(path));
        box.getStyleClass().add("icon-box");
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);
        return box;
    }

    public static Label label(String text, String... styleClasses) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    public static Label meta(String svgPath, String text) {
        Label label = new Label(text, icon(svgPath, 15));
        label.getStyleClass().add("meta");
        label.setGraphicTextGap(8);
        return label;
    }

    public static Label chip(String text, String variant) {
        Label chip = new Label(text);
        chip.getStyleClass().addAll("chip", "chip-" + variant);
        chip.setMinWidth(Region.USE_PREF_SIZE);
        return chip;
    }

    public static Label kindChip(TutoringSession session) {
        return chip(session.kind().label(), session.kind() == TutoringSession.Kind.INDIVIDUAL ? "individual" : "group");
    }

    public static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        VBox.setVgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    public static Button primaryButton(String text) {
        return button(text, "button-primary");
    }

    public static Button secondaryButton(String text) {
        return button(text, "button-secondary");
    }

    public static Button dangerButton(String text) {
        return button(text, "button-danger");
    }

    public static Button button(String text, String styleClass) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        button.setMinWidth(Region.USE_PREF_SIZE);
        return button;
    }

    public static Button iconButton(String svgPath, String tooltip) {
        Button button = new Button();
        button.setGraphic(icon(svgPath, 18));
        button.getStyleClass().add("icon-button");
        button.setAccessibleText(tooltip);
        button.setTooltip(new javafx.scene.control.Tooltip(tooltip));
        return button;
    }

    public static VBox card(Node... children) {
        VBox card = new VBox(12, children);
        card.getStyleClass().add("card");
        return card;
    }

    public static ScrollPane scroll(Node content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("page-scroll");
        return scroll;
    }

    public static VBox loading(String message) {
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setPrefSize(38, 38);
        VBox box = new VBox(14, spinner, label(message, "muted"));
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("state-box");
        return box;
    }

    public static VBox emptyState(String svgPath, String title, String message, Node action) {
        StackPane badge = new StackPane(icon(svgPath, 28));
        badge.getStyleClass().add("empty-badge");
        Label titleLabel = label(title, "empty-title");
        Label messageLabel = label(message, "muted");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(380);
        messageLabel.setAlignment(Pos.CENTER);
        messageLabel.setStyle("-fx-text-alignment: center;");
        VBox box = new VBox(10, badge, titleLabel, messageLabel);
        if (action != null) {
            VBox.setMargin(action, new javafx.geometry.Insets(6, 0, 0, 0));
            box.getChildren().add(action);
        }
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("state-box");
        return box;
    }

    public static VBox errorState(Runnable retry) {
        Button button = secondaryButton("Reintentar");
        button.setOnAction(e -> retry.run());
        return emptyState(Icons.ERROR, "No pudimos cargar la información",
                "Revisa tu conexión con la base de datos e inténtalo de nuevo.", button);
    }

    public static StackPane logoMark(double size) {
        Rectangle background = new Rectangle(size, size);
        background.setArcWidth(size * 0.16);
        background.setArcHeight(size * 0.16);
        background.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#2E5288")), new Stop(1, Color.web("#142A4F"))));
        SVGPath cap = new SVGPath();
        cap.setContent(Icons.SCHOOL);
        cap.setFill(Color.WHITE);
        cap.setScaleX(size * 0.6 / 24.0);
        cap.setScaleY(size * 0.6 / 24.0);
        StackPane logo = new StackPane(background, new Group(cap));
        logo.setMinSize(size, size);
        logo.setMaxSize(size, size);
        return logo;
    }

    public static StackPane avatar(String fullName, double size) {
        Rectangle circle = new Rectangle(size, size);
        circle.setArcWidth(6);
        circle.setArcHeight(6);
        circle.setFill(Color.web("#3D63A0"));
        Label letters = label(initials(fullName), "avatar-text");
        StackPane avatar = new StackPane(circle, letters);
        avatar.setMinSize(size, size);
        avatar.setMaxSize(size, size);
        return avatar;
    }

    /** Small square showing the day number and month of a session. */
    public static VBox dateBadge(LocalDateTime dateTime, boolean past) {
        Label day = label(String.valueOf(dateTime.getDayOfMonth()), "date-badge-day");
        Label month = label(MONTH_ABBR.format(dateTime).replace(".", "").toUpperCase(SPANISH), "date-badge-month");
        VBox badge = new VBox(-2, month, day);
        badge.setAlignment(Pos.CENTER);
        badge.getStyleClass().add("date-badge");
        if (past) {
            badge.getStyleClass().add("date-badge-past");
        }
        badge.setMinSize(56, 56);
        badge.setMaxSize(56, 56);
        return badge;
    }

    /** Full-width row used in "Mis tutorías", "Historial" and the dashboard. */
    public static HBox sessionRow(TutoringSession session, Node trailing) {
        Label subject = label(session.subjectName(), "row-title");
        subject.setWrapText(true);
        subject.setMinHeight(Region.USE_PREF_SIZE);
        HBox chips = new HBox(6, kindChip(session), chip(session.modality() == null ? "—" : session.modality(), "neutral"));
        chips.setMinWidth(Region.USE_PREF_SIZE);
        FlowPane titleLine = new FlowPane(10, 6, subject, chips);
        titleLine.setAlignment(Pos.CENTER_LEFT);

        FlowPane metaLine = new FlowPane(18, 4,
                meta(Icons.PERSON, session.tutor()),
                meta(Icons.EVENT, longDate(session.dateTime().toLocalDate())),
                meta(Icons.CLOCK, time(session.dateTime()) + " h"));
        metaLine.setAlignment(Pos.CENTER_LEFT);

        VBox text = new VBox(6, titleLine, metaLine);
        text.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(text, Priority.ALWAYS);
        text.setMinWidth(0);

        HBox row = new HBox(16, dateBadge(session.dateTime(), session.isPast()), text);
        if (trailing != null) {
            row.getChildren().add(trailing);
        }
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("session-row");
        return row;
    }

    /** Pill-shaped group of mutually exclusive options; one option is always selected. */
    public static HBox segmented(javafx.scene.control.ToggleGroup group, String... options) {
        HBox box = new HBox(4);
        box.getStyleClass().add("segmented");
        for (String option : options) {
            javafx.scene.control.ToggleButton button = new javafx.scene.control.ToggleButton(option);
            button.setUserData(option);
            button.setToggleGroup(group);
            button.getStyleClass().add("segment");
            box.getChildren().add(button);
        }
        group.selectedToggleProperty().addListener((obs, previous, selected) -> {
            if (selected == null && previous != null) {
                previous.setSelected(true);
            }
        });
        group.selectToggle(group.getToggles().get(0));
        box.setMaxWidth(Region.USE_PREF_SIZE);
        return box;
    }

    /** Header with title, subtitle and optional actions on the right. */
    public static HBox pageHeader(String title, String subtitle, Node... actions) {
        VBox text = new VBox(4, label(title, "page-title"), label(subtitle, "page-subtitle"));
        HBox header = new HBox(12, text, spacer());
        header.getChildren().addAll(actions);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }
}
