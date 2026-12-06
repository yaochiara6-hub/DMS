package com.comp2042;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.comp2042.JavaFxTestSupport.awaitJavaFx;
import static com.comp2042.JavaFxTestSupport.onJavaFx;
import static com.comp2042.JavaFxTestSupport.press;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfSystemProperty(named = "snake.uiTests", matches = "true")
class MazeSurvivalUiTest {
    @BeforeAll
    static void prepareToolkit() throws Exception {
        JavaFxTestSupport.startJavaFx();
    }

    @ParameterizedTest
    @ValueSource(ints = {9, 10})
    void survivingPastTenCoinsKeepsMovementAndShowsOnlyTheScore(int previousCoins) throws Exception {
        Round round = onJavaFx(() -> {
            Game game = new Game(Level.MAZE);
            Snake snake = new Snake(game.getWidth(), game.getHeight(), false);
            Obstacle walls = new Obstacle(game.getWidth(), game.getHeight());
            walls.reset(Level.MAZE);
            for (int i = 0; i < previousCoins; i++) {
                game.incScore();
                game.addPoints(5);
            }
            Coin coin = new Coin(game.getWidth(), game.getHeight(), snake, walls) {
                @Override
                public Point getPos() {
                    return new Point(9, 10);
                }
            };
            return openRound(game, snake, walls, coin);
        });
        try {
            moveLeft(round);
            awaitJavaFx(() -> round.snake().getHead().x <= 8,
                    "Maze should move past the coin that would have ended the old round");
            onJavaFx(() -> {
                press(round.stage(), KeyCode.P);
                assertTrue(round.game().getCoinsCollected() > previousCoins);
                assertEquals("Maze  |  Goal: Survive", round.label("#levelGoalLabel").getText());
                assertEquals("Score: " + round.game().getScorePoints(), round.label("#scoreLabel").getText());
                assertNull(round.label("#movesRemainingLabel"));
                assertFalse(round.label("#gameWonLabel").isVisible());
                assertFalse(round.label("#gameOverLabel").isVisible());
                press(round.stage(), KeyCode.TAB);
                assertEquals("Score: 0", round.label("#scoreLabel").getText());
                return null;
            });
        } finally {
            closeRound(round);
        }
    }

    @Test
    void aPickupThatFillsTheBoardLeavesMazePlayable() throws Exception {
        Round round = onJavaFx(() -> {
            Game game = new Game(Level.MAZE);
            Snake snake = new Snake(game.getWidth(), game.getHeight(), false);
            // An empty test layout gives the snake a cycle that visits every cell.
            Obstacle walls = new Obstacle(game.getWidth(), game.getHeight());
            List<Point> cycle = rectangularCycle(game.getWidth(), game.getHeight());
            int start = cycle.indexOf(snake.getHead());
            for (int i = 1; i < cycle.size() - 2; i++) {
                Point next = cycle.get((start + i) % cycle.size());
                Point head = snake.getHead();
                for (Direction direction : Direction.values()) {
                    if (direction.stepFrom(head).equals(next)) {
                        assertTrue(snake.move(direction, next, List.of()));
                        break;
                    }
                }
                game.incScore();
                game.addPoints(5);
            }
            assertEquals(cycle.size() - 1, snake.occupiedCellCount());
            Coin coin = new Coin(game.getWidth(), game.getHeight(), snake, walls);
            assertEquals(new Point(12, 10), coin.getPos());
            return openRound(game, snake, walls, coin);
        });
        try {
            moveLeft(round);
            awaitJavaFx(() -> round.snake().getHead().x <= 11,
                    "After filling every cell, the snake should still move into its vacating tail");
            onJavaFx(() -> {
                press(round.stage(), KeyCode.P);
                assertEquals(400, round.snake().occupiedCellCount());
                assertEquals("Score: 1990", round.label("#scoreLabel").getText());
                assertFalse(round.label("#gameWonLabel").isVisible());
                assertFalse(round.label("#gameOverLabel").isVisible());
                return null;
            });
        } finally {
            closeRound(round);
        }
    }

    private static List<Point> rectangularCycle(int width, int height) {
        List<Point> cells = new ArrayList<>();
        cells.add(new Point(0, 0));
        for (int y = 0; y < height; y++) {
            for (int x = 1; x < width; x++) {
                cells.add(new Point(y % 2 == 0 ? x : width - x, y));
            }
        }
        for (int y = height - 1; y > 0; y--) {
            cells.add(new Point(0, y));
        }
        return cells.reversed();
    }

    private static Round openRound(Game game, Snake snake, Obstacle walls, Coin coin) {
        GameView view = new GameView(game);
        BorderPane root = new BorderPane(view.makeBoard(snake, coin, walls));
        root.setTop(view.getHud());
        Stage stage = new Stage();
        GameController controller = new GameController(snake, coin, game, view, walls, stage);
        Scene scene = new Scene(root);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, controller::handle);
        stage.setScene(scene);
        stage.show();
        return new Round(game, snake, stage, controller);
    }

    private static void moveLeft(Round round) throws Exception {
        onJavaFx(() -> {
            press(round.stage(), KeyCode.LEFT);
            return null;
        });
    }

    private static void closeRound(Round round) throws Exception {
        onJavaFx(() -> {
            round.controller().stopAnimation();
            round.stage().close();
            return null;
        });
    }

    private record Round(Game game, Snake snake, Stage stage, GameController controller) {
        Label label(String selector) {
            return (Label) stage.getScene().lookup(selector);
        }
    }
}
