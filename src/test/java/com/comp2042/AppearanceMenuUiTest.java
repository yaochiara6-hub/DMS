package com.comp2042;

import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfSystemProperty(named = "snake.uiTests", matches = "true")
class AppearanceMenuUiTest {
    @Test
    void appearanceChangesPreviewAndCarriesTheSelectedStylesIntoTheGame() throws Exception {
        JavaFxTestSupport.startJavaFx();
        JavaFxTestSupport.onJavaFx(() -> {
            new Main().start(new Stage());
            ViewManager views = Main.getViewManager();
            Stage menu = views.getPrimaryStage();
            try {
                Canvas menuPreview = (Canvas) menu.getScene().lookup("#artPreview");
                ChoiceBox<?> snake = (ChoiceBox<?>) menu.getScene().lookup("#snakeChoice");
                ChoiceBox<?> walls = (ChoiceBox<?>) menu.getScene().lookup("#wallChoice");
                ChoiceBox<?> floor = (ChoiceBox<?>) menu.getScene().lookup("#floorChoice");

                selectAndCheckPreview(snake, Appearance.SnakeStyle.CORAL, menuPreview);
                selectAndCheckPreview(walls, Appearance.WallStyle.BRICK, menuPreview);
                selectAndCheckPreview(floor, Appearance.FloorStyle.PAPER, menuPreview);

                ((Button) menu.getScene().lookup("#btn_start")).fire();
                Stage game = views.getGameStage();
                StackPane board = (StackPane) ((BorderPane) game.getScene().getRoot()).getCenter();
                Canvas background = (Canvas) board.getChildren().getFirst();
                assertEquals(Color.web("#F2E9D8"), background.snapshot(null, null).getPixelReader().getColor(5, 5));
                JavaFxTestSupport.press(game, KeyCode.ESCAPE);
                assertTrue(menu.isShowing());
                assertEquals(Appearance.SnakeStyle.CORAL, snake.getValue());
                assertEquals(Appearance.WallStyle.BRICK, walls.getValue());
                assertEquals(Appearance.FloorStyle.PAPER, floor.getValue());
            } finally {
                if (views.getGameStage() != null) {
                    views.getGameStage().close();
                }
                menu.close();
            }
            return null;
        });
    }

    private static void selectAndCheckPreview(ChoiceBox<?> choice, Object style, Canvas menuPreview) {
        int menuBefore = pixelsHash(menuPreview);
        choice.getSelectionModel().select(choice.getItems().indexOf(style));
        assertEquals(style, choice.getValue());
        assertNotEquals(menuBefore, pixelsHash(menuPreview));
    }

    private static int pixelsHash(Canvas canvas) {
        var image = canvas.snapshot(null, null);
        var pixels = image.getPixelReader();
        int hash = 1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                hash = 31 * hash + pixels.getArgb(x, y);
            }
        }
        return hash;
    }
}
