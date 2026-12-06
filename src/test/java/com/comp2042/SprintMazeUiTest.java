package com.comp2042;

import java.awt.Point;
import java.util.concurrent.TimeUnit;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static com.comp2042.JavaFxTestSupport.awaitJavaFx;
import static com.comp2042.JavaFxTestSupport.onJavaFx;
import static com.comp2042.JavaFxTestSupport.press;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfSystemProperty(named = "snake.uiTests", matches = "true")
class SprintMazeUiTest {
    private static final int MOVE_BUDGET = 120;

    @BeforeAll
    static void prepareToolkit() throws Exception {
        JavaFxTestSupport.startJavaFx();
    }

    @Test
    void fifthCoinOnLastMoveWinsWithoutRespawningOrResuming() throws Exception {
        Point landing = new Point(9, 10);
        Round round = onJavaFx(() -> createRound(landing, 4));
        try {
            onJavaFx(() -> {
                press(round.stage(), KeyCode.LEFT);
                return null;
            });
            awaitJavaFx(() -> round.label("#gameWonLabel").isVisible(),
                    "The fifth coin on the last move should win");

            onJavaFx(() -> {
                assertEquals(5, round.game().getCoinsCollected());
                assertEquals(25, round.game().getScorePoints());
                assertEquals(0, round.game().getMovesRemaining());
                assertTrue(round.game().gameWon());
                assertFalse(round.label("#gameOverLabel").isVisible());
                assertFalse(round.label("#lossControls").getParent().isVisible());
                assertEquals(landing, round.snake().getHead());
                assertSame(round.coin(), activeCoin(round.controller()));
                press(round.stage(), KeyCode.UP);
                return null;
            });
            TimeUnit.MILLISECONDS.sleep(300);
            onJavaFx(() -> {
                assertEquals(landing, round.snake().getHead());
                assertFalse(round.snake().getDead());
                return null;
            });
        } finally {
            closeRound(round);
        }
    }

    @Test
    void pausePreservesTheLastMoveAndTabResetsAnExhaustedRound() throws Exception {
        Round round = onJavaFx(() -> createRound(new Point(0, 0), 0));
        try {
            onJavaFx(() -> {
                assertTrue(round.label("#movesRemainingLabel").isVisible());
                assertTrue(round.label("#movesRemainingLabel").getText().endsWith(" 1"));
                press(round.stage(), KeyCode.LEFT);
                press(round.stage(), KeyCode.P);
                return null;
            });
            TimeUnit.MILLISECONDS.sleep(300);
            onJavaFx(() -> {
                assertEquals(new Point(10, 10), round.snake().getHead());
                assertEquals(1, round.game().getMovesRemaining());
                assertFalse(round.label("#gameOverLabel").isVisible());
                press(round.stage(), KeyCode.LEFT);
                return null;
            });
            awaitJavaFx(() -> round.label("#gameOverLabel").isVisible(),
                    "Moving without the final coin should exhaust the sprint");

            onJavaFx(() -> {
                assertEquals(new Point(9, 10), round.snake().getHead());
                assertEquals(0, round.game().getMovesRemaining());
                assertTrue(round.game().movesExhausted());
                assertFalse(round.snake().getDead());
                assertFalse(round.label("#gameWonLabel").isVisible());
                assertEquals("OUT OF MOVES", round.label("#gameOverLabel").getText());
                Label controls = round.label("#lossControls");
                assertEquals("Tab to RESTART\nEsc to EXIT", controls.getText());
                assertTrue(controls.getParent().isVisible());
                assertTrue(round.label("#movesRemainingLabel").getText().endsWith(" 0"));
                press(round.stage(), KeyCode.UP);
                return null;
            });
            TimeUnit.MILLISECONDS.sleep(300);
            onJavaFx(() -> {
                assertEquals(new Point(9, 10), round.snake().getHead());
                assertFalse(round.snake().getDead());
                press(round.stage(), KeyCode.TAB);
                assertEquals(MOVE_BUDGET, round.game().getMovesRemaining());
                assertEquals(0, round.game().getScorePoints());
                assertEquals(0, round.game().getCoinsCollected());
                assertEquals(Level.SPRINT_MAZE.startingObstacles(), round.walls().getObstacles());
                assertFalse(round.label("#gameOverLabel").isVisible());
                assertFalse(round.label("#lossControls").getParent().isVisible());
                assertFalse(round.label("#gameWonLabel").isVisible());
                assertTrue(round.label("#movesRemainingLabel").getText().endsWith(" " + MOVE_BUDGET));
                return null;
            });
        } finally {
            closeRound(round);
        }
    }

    private static Round createRound(Point coinPosition, int coinsAlreadyCollected) {
        Game game = new Game(Level.SPRINT_MAZE);
        Snake snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder());
        Obstacle walls = new Obstacle(game.getWidth(), game.getHeight());
        walls.reset(Level.SPRINT_MAZE);
        assertFalse(walls.getObstacles().contains(coinPosition));
        assertEquals(new Point(9, 10), snake.previewDestination(Direction.LEFT, coinPosition, walls.getObstacles()));

        for (int move = 1; move < MOVE_BUDGET; move++) {
            game.recordMove();
        }
        for (int i = 0; i < coinsAlreadyCollected; i++) {
            game.incScore();
            game.addPoints(CoinEffect.NORMAL.points());
        }
        // The normal coin has no position-dependent effect. Supply a deterministic landing cell.
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snake, walls) {
            @Override
            public Point getPos() {
                return new Point(coinPosition);
            }
        };

        GameView view = new GameView(game);
        BorderPane root = new BorderPane(view.makeBoard(snake, coin, walls));
        root.setTop(view.getHud());
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        GameController controller = new GameController(snake, coin, game, view, walls, stage);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, controller::handle);
        stage.setScene(scene);
        stage.show();
        return new Round(game, snake, walls, coin, controller, stage);
    }

    private static Coin activeCoin(GameController controller) throws ReflectiveOperationException {
        var field = GameController.class.getDeclaredField("coin");
        field.setAccessible(true);
        return (Coin) field.get(controller);
    }

    private static void closeRound(Round round) throws Exception {
        onJavaFx(() -> {
            round.controller().stopAnimation();
            round.stage().close();
            return null;
        });
    }

    private record Round(Game game, Snake snake, Obstacle walls, Coin coin, GameController controller, Stage stage) {
        Label label(String selector) {
            return (Label) stage.getScene().lookup(selector);
        }
    }
}
