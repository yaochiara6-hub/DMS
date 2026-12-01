package com.comp2042;

import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Launches the JavaFX Snake application and opens its main menu. */
public class Main extends Application {

    /** Display label read from the version metadata of this build. */
    private static final String VERSION_LABEL = loadVersionLabel();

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

    /** {@return the version label displayed in the window title and on the game screen} */
    static String versionLabel() {
        return VERSION_LABEL;
    }

    /** {@return the Maven build version prefixed with v, or a development label without build metadata} */
    private static String loadVersionLabel() {
        Properties buildInfo = new Properties();
        try (InputStream resource = Main.class.getResourceAsStream("/build-info.properties")) {
            if (resource != null) {
                buildInfo.load(resource);
            }
        } catch (IOException exception) {
            return "dev build";
        }
        String version = buildInfo.getProperty("version", "").strip();
        return version.isEmpty() || version.startsWith("${") ? "dev build" : "v" + version;
    }
}
