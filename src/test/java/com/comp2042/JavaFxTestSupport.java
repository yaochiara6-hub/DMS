package com.comp2042;

import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import static org.junit.jupiter.api.Assertions.fail;

/** Shared JavaFX launch and event helpers for the desktop regression tests. */
final class JavaFxTestSupport {
    private JavaFxTestSupport() {
    }

    static void startJavaFx() throws Exception {
        try {
            Platform.startup(() -> Platform.setImplicitExit(false));
        } catch (IllegalStateException alreadyRunning) {
            onJavaFx(() -> {
                Platform.setImplicitExit(false);
                return null;
            });
        }
    }

    static <T> T onJavaFx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(10, TimeUnit.SECONDS);
    }

    static void awaitJavaFx(Callable<Boolean> condition, String failureMessage) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < deadline) {
            if (onJavaFx(condition)) {
                return;
            }
            TimeUnit.MILLISECONDS.sleep(25);
        }
        fail(failureMessage);
    }

    static void press(Stage stage, KeyCode code) {
        stage.getScene().getRoot().fireEvent(
                new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
    }
}
