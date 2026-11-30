package com.comp2042;

import javafx.application.Application;
import javafx.stage.Stage;

/** Launches the JavaFX Snake application and opens its main menu. */
public class Main extends Application {

    /** Shared window manager initialized when JavaFX starts the application. */
    private static ViewManager viewManager;

    /** Creates the application instance used by the JavaFX launcher. */
    public Main() {
    }

    /**
     * Initializes the window manager and displays the main menu on the JavaFX application thread.
     *
     * @param primaryStage stage supplied by JavaFX when starting the application
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initalizeMainMenu();
    }

    /**
     * Starts the JavaFX runtime and launches the game.
     *
     * @param args command line arguments passed to the JavaFX launcher
     */
    public static void main(String[] args) {
        launch(args);
    }

    /** {@return the shared window manager, or {@code null} before startup} */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}
