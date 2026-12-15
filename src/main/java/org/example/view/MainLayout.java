package org.example.view;

import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.example.view.pages.DashboardPage;
import org.example.view.pages.EnrollPage;
import org.example.view.pages.HistoryPage;
import org.example.view.pages.MyTutoringsPage;
import org.example.view.pages.Page;
import org.example.view.ui.Components;
import org.example.view.ui.Icons;

import java.util.EnumMap;
import java.util.Map;

import static org.example.view.ui.Components.label;

/** Sidebar navigation plus the area where each section is shown. */
public class MainLayout {

    private final BorderPane root = new BorderPane();
    private final StackPane content = new StackPane();
    private final ToggleGroup navGroup = new ToggleGroup();
    private final Map<PageId, Page> pages = new EnumMap<>(PageId.class);
    private final Map<PageId, ToggleButton> navButtons = new EnumMap<>(PageId.class);

    public MainLayout(AppContext context, Runnable onLogout) {
        context.setNavigator(this::navigate);
        pages.put(PageId.HOME, new DashboardPage(context));
        pages.put(PageId.ENROLL, new EnrollPage(context));
        pages.put(PageId.MY_TUTORINGS, new MyTutoringsPage(context));
        pages.put(PageId.HISTORY, new HistoryPage(context));

        content.getStyleClass().add("content");
        root.setLeft(sidebar(context, onLogout));
        root.setCenter(content);
        navigate(PageId.HOME);
    }

    public Node getView() {
        return root;
    }

    private Node sidebar(AppContext context, Runnable onLogout) {
        VBox brandText = new VBox(0, label("UniTutor", "brand-name"), label("Tutorías académicas", "brand-tagline"));
        HBox brand = new HBox(12, Components.logoMark(40), brandText);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.getStyleClass().add("sidebar-brand");

        VBox nav = new VBox(4,
                navButton(PageId.HOME, Icons.HOME, "Inicio"),
                navButton(PageId.ENROLL, Icons.SCHOOL, "Inscribirse"),
                navButton(PageId.MY_TUTORINGS, Icons.EVENT, "Mis tutorías"),
                navButton(PageId.HISTORY, Icons.HISTORY, "Historial"));

        Label name = label(context.studentName(), "user-name");
        name.setWrapText(true);
        VBox userText = new VBox(2, name, label("Estudiante · ID " + context.studentId(), "user-id"));
        HBox user = new HBox(12, Components.avatar(context.studentName(), 40), userText);
        user.setAlignment(Pos.CENTER_LEFT);
        user.getStyleClass().add("user-card");

        Button logout = new Button("Cerrar sesión", Components.icon(Icons.LOGOUT, 18));
        logout.getStyleClass().add("logout-button");
        logout.setGraphicTextGap(12);
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> onLogout.run());

        VBox sidebar = new VBox(8, brand, label("MENÚ", "sidebar-section"), nav, Components.spacer(), user, logout);
        sidebar.getStyleClass().add("sidebar");
        return sidebar;
    }

    private ToggleButton navButton(PageId id, String iconPath, String text) {
        ToggleButton button = new ToggleButton(text, Components.icon(iconPath, 20));
        button.setToggleGroup(navGroup);
        button.getStyleClass().add("nav-button");
        button.setGraphicTextGap(14);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> navigate(id));
        navButtons.put(id, button);
        return button;
    }

    private void navigate(PageId id) {
        navButtons.get(id).setSelected(true);
        Page page = pages.get(id);
        Node view = page.view();
        content.getChildren().setAll(view);
        view.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(180), view);
        fade.setToValue(1);
        fade.play();
        page.refresh();
    }
}
