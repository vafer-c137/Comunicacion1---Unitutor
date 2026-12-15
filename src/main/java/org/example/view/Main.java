package org.example.view;

import javafx.application.Application;

/**
 * Entry point of the graphical application.
 * Kept separate from {@link UniTutorApp} so it also runs from the classpath (IDE "Run Main").
 * The previous text interface is still available in {@link ConsoleMain}.
 */
public class Main {
    public static void main(String[] args) {
        Application.launch(UniTutorApp.class, args);
    }
}
