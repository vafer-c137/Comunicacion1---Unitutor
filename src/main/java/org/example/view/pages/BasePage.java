package org.example.view.pages;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.example.view.AppContext;
import org.example.view.ui.Async;
import org.example.view.ui.Components;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** Common layout (header + body) and loading/error handling for the pages. */
abstract class BasePage implements Page {

    protected final AppContext context;
    private final VBox root = new VBox(22);
    private final StackPane body = new StackPane();
    private final ScrollPane scroll;
    private int requestId;

    protected BasePage(AppContext context) {
        this.context = context;
        root.getStyleClass().add("page");
        body.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(body, Priority.ALWAYS);
        scroll = Components.scroll(root);
    }

    /** Nodes shown above the body (header, toolbars). */
    protected void setTop(Node... nodes) {
        root.getChildren().setAll(nodes);
        root.getChildren().add(body);
    }

    @Override
    public Node view() {
        return scroll;
    }

    protected void show(Node node) {
        body.getChildren().setAll(node);
    }

    /** Loads data in the background; stale results from an earlier request are ignored. */
    protected <T> void load(Callable<T> work, Consumer<T> onLoaded) {
        int current = ++requestId;
        show(Components.loading("Cargando…"));
        Async.run(work,
                result -> {
                    if (current == requestId) onLoaded.accept(result);
                },
                error -> {
                    if (current == requestId) show(Components.errorState(this::refresh));
                });
    }
}
