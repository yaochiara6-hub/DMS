package com.comp2042;

import java.awt.Point;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@EnabledIfSystemProperty(named = "snake.uiTests", matches = "true")
class ClassicFinalPickupTest {
    @BeforeAll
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

    @Test
    void finalPickupWinsWithoutRespawningAndTabStartsAnotherRound() throws Exception {
        Round round = onJavaFx(ClassicFinalPickupTest::createNearlyFullRound);
        try {
            onJavaFx(() -> {
                press(round, KeyCode.RIGHT);
                return null;
            });
            awaitJavaFx(() -> round.victory().isVisible(), "The final pickup should show victory");

            onJavaFx(() -> {
                assertTrue(round.game().gameWon());
                assertEquals(2, round.game().getCoinsCollected());
                assertEquals(10, round.game().getScorePoints());
                assertEquals("Score: 10", round.score().getText());
                assertEquals(new Point(1, 0), round.snake().getHead());
                assertEquals(3, round.snake().getBody().size());
                // The board is full. Attempting another spawn would fail before the victory overlay.
                assertTrue(GridPositionPicker.availablePositions(2, 2, round.snake().getHead(),
                        round.snake().getBody(), round.walls().getObstacles(), null).isEmpty());
                press(round, KeyCode.DOWN);
                return null;
            });

            TimeUnit.MILLISECONDS.sleep(300);
            onJavaFx(() -> {
                assertEquals(new Point(1, 0), round.snake().getHead());
                assertFalse(round.snake().getDead());
                assertTrue(round.victory().isVisible());
                assertFalse(round.gameOver().isVisible());

                press(round, KeyCode.TAB);
                assertEquals(Level.CLASSIC, round.game().getLevel());
                assertEquals(2, round.game().getCoinGoal());
                assertEquals(0, round.game().getCoinsCollected());
                assertEquals("Score: 0", round.score().getText());
                assertFalse(round.victory().isVisible());
                assertFalse(round.gameOver().isVisible());

                // The new round accepts input again. Left from its starting cell hits the board edge.
                press(round, KeyCode.LEFT);
                return null;
            });
            awaitJavaFx(() -> round.gameOver().isVisible(), "The restarted round should respond to input");
        } finally {
            onJavaFx(() -> {
                round.controller().stopAnimation();
                round.stage().close();
                return null;
            });
        }
    }

    private static Round createNearlyFullRound() {
        Game game = new Game(2, 2, false, 'N');
        Snake snake = new Snake(2, 2, game.isNoBorder());
        Obstacle walls = new Obstacle(2, 2);

        assertTrue(snake.move(Direction.UP, new Point(0, 0), List.of()));
        game.incScore();
        game.addPoints(CoinEffect.NORMAL.points());

        Coin finalCoin = new Coin(2, 2, snake, walls);
        assertEquals(new Point(1, 0), finalCoin.getPos());

        GameView view = new GameView(game);
        BorderPane root = new BorderPane(view.makeBoard(snake, finalCoin, walls));
        root.setTop(view.getHud());
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        GameController controller = new GameController(snake, finalCoin, game, view, walls, stage);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, controller::handle);
        stage.setScene(scene);
        stage.show();
        return new Round(game, snake, walls, controller, stage);
    }

    private static void press(Round round, KeyCode code) {
        round.stage().getScene().getRoot().fireEvent(
                new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
    }

    private static <T> T onJavaFx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(10, TimeUnit.SECONDS);
    }

    private static void awaitJavaFx(Callable<Boolean> condition, String failureMessage) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < deadline) {
            if (onJavaFx(condition)) {
                return;
            }
            TimeUnit.MILLISECONDS.sleep(25);
        }
        fail(failureMessage);
    }

    private record Round(Game game, Snake snake, Obstacle walls, GameController controller, Stage stage) {
        Label victory() {
            return (Label) stage.getScene().lookup("#gameWonLabel");
        }

        Label gameOver() {
            return (Label) stage.getScene().lookup("#gameOverLabel");
        }

        Label score() {
            return (Label) stage.getScene().lookup("#scoreLabel");
        }
    }
}
