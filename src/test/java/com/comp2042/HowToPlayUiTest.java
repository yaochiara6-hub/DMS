package com.comp2042;

import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfSystemProperty(named = "snake.uiTests", matches = "true")
class HowToPlayUiTest {
    @Test
    void menuOpensScrollableGuideAndKeepsTheSelectedMode() throws Exception {
        JavaFxTestSupport.startJavaFx();
        JavaFxTestSupport.onJavaFx(() -> {
            new Main().start(new Stage());
            ViewManager views = Main.getViewManager();
            Stage menu = views.getPrimaryStage();
            Stage guide = null;
            try {
                assertNull(menu.getScene().lookup("#menuControls"));
                ChoiceBox<?> levels = (ChoiceBox<?>) menu.getScene().lookup("#levelChoice");
                assertEquals(List.of(Level.CLASSIC, Level.MAZE, Level.SPRINT_MAZE), levels.getItems());
                assertEquals(Level.CLASSIC, levels.getValue());
                levels.getSelectionModel().select(Level.SPRINT_MAZE.ordinal());
                ((Button) menu.getScene().lookup("#howToPlayButton")).fire();
                guide = Window.getWindows().stream()
                        .filter(window -> window instanceof Stage stage && stage.getOwner() == menu)
                        .map(Stage.class::cast)
                        .findFirst().orElseThrow();
                assertEquals("How to Play", guide.getTitle());

                DialogPane pane = (DialogPane) guide.getScene().lookup("#howToPlayPane");
                ScrollPane scroll = (ScrollPane) pane.getContent();
                Set<String> labels = scroll.getContent().lookupAll(".label").stream()
                        .map(Label.class::cast).map(Label::getText).collect(Collectors.toSet());
                assertTrue(labels.containsAll(List.of("Classic", "Maze", "Sprint Maze",
                        "Red", "Gold", "Rainbow", "Blue", "Silver", "Arrow keys", "P", "Tab", "Esc", "F11")));
                assertTrue(scroll.getContent().getLayoutBounds().getHeight() > scroll.getViewportBounds().getHeight());
                scroll.setVvalue(scroll.getVmax());
                assertEquals(scroll.getVmax(), scroll.getVvalue());

                Button close = (Button) pane.lookupButton(pane.getButtonTypes().getFirst());
                assertEquals("Close", close.getText());
                close.fire();
                assertFalse(guide.isShowing());
                assertTrue(menu.isShowing());
                assertEquals(Level.SPRINT_MAZE, levels.getValue());
                ((Button) menu.getScene().lookup("#btn_start")).fire();
                Label moves = (Label) views.getGameStage().getScene().lookup("#movesRemainingLabel");
                assertEquals("Moves left: 120", moves.getText());
            } finally {
                if (guide != null) {
                    guide.close();
                }
                if (views.getGameStage() != null) {
                    views.getGameStage().close();
                }
                menu.close();
            }
            return null;
        });
    }
}
