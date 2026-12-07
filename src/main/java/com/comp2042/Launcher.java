package com.comp2042;

/** Starts the JavaFX game from the bundled application JAR. */
public final class Launcher {
    /** Prevents creation of launcher instances. */
    private Launcher() {
    }

    /**
     * Starts the application through its JavaFX entry point.
     * @param args arguments passed to the game
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}
