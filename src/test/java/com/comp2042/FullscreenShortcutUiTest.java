package com.comp2042;

import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfSystemProperty(named = "snake.uiTests", matches = "true")
class FullscreenShortcutUiTest {
    @Test
    void f11TogglesFullscreenOncePerKeyRelease() throws Exception {
        JavaFxTestSupport.startJavaFx();
        JavaFxTestSupport.onJavaFx(() -> {
            new Main().start(new Stage());
            ViewManager views = Main.getViewManager();
            Stage menu = views.getPrimaryStage();
            try {
                ((Button) menu.getScene().lookup("#btn_start")).fire();
                Stage game = views.getGameStage();

                JavaFxTestSupport.press(game, KeyCode.F11);
                JavaFxTestSupport.press(game, KeyCode.F11);
                assertFalse(game.isFullScreen());
                releaseF11(game);
                assertTrue(game.isFullScreen());

                JavaFxTestSupport.press(game, KeyCode.F11);
                releaseF11(game);
                assertFalse(game.isFullScreen());
            } finally {
                Stage game = views.getGameStage();
                if (game != null) {
                    game.close();
                }
                menu.close();
            }
            return null;
        });
    }

    private static void releaseF11(Stage stage) {
        stage.getScene().getRoot().fireEvent(
                new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.F11, false, false, false, false));
    }
}
