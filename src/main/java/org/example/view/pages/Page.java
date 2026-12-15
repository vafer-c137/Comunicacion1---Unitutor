package org.example.view.pages;

import javafx.scene.Node;

public interface Page {
    Node view();

    /** Reloads the data shown on this page. Called every time the page is opened. */
    void refresh();
}
