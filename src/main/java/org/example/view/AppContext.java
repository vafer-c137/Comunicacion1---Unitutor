package org.example.view;

import javafx.scene.layout.StackPane;
import org.example.services.TutoringService;

import java.util.function.Consumer;

/** Logged-in student plus the shared services every screen needs. */
public final class AppContext {

    private final int studentId;
    private final String studentName;
    private final TutoringService service;
    private final StackPane overlay;
    private Consumer<PageId> navigator = page -> { };

    public AppContext(int studentId, String studentName, TutoringService service, StackPane overlay) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.service = service;
        this.overlay = overlay;
    }

    public int studentId() {
        return studentId;
    }

    public String studentName() {
        return studentName;
    }

    public TutoringService service() {
        return service;
    }

    /** Root pane used to show toasts and dialogs above the current screen. */
    public StackPane overlay() {
        return overlay;
    }

    public void navigate(PageId page) {
        navigator.accept(page);
    }

    void setNavigator(Consumer<PageId> navigator) {
        this.navigator = navigator;
    }
}
