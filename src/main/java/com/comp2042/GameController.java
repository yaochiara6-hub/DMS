package com.comp2042;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.Random;

/**
 * Runs one game session. Translates keyboard input into movement, applies
 * coin effects, and refreshes the board and score after each tick.
 */
public class GameController {
    /** The coin types available to the spawn logic. */
    enum PowerUpKind {
        /** Awards the gold coin's higher point value. */
        GOLD,
        /** Temporarily increases the movement rate. */
        RAINBOW,
        /** Allows the snake to wrap around the board edges. */
        BLUE,
        /** Creates obstacles when collected in Classic. */
        SILVER,
        /** The standard red coin with no special effect. */
        NORMAL
    }

    /** Snake for the current attempt, replaced on restart. */
    private Snake snek;
    /** Collectible currently on the board. */
    private Coin coin;
    /** Renders the board and the round status. */
    private final GameView gameView;
    /** Holds the selected level, score, and win condition. */
    private final Game game;
    /** Window for this game session. */
    private final Stage stage;
    /** Classpath location of the coin collection sound asset. */
    private String coinSoundPath = "resources/views/res/coinSound.wav";
    /** Walls occupied by the current level or added by a silver coin. */
    private final Obstacle obstacle;

    /** Direction to apply on the next movement tick. */
    private KeyCode direction = KeyCode.LEFT;
    /** Records whether a turn has already been accepted for this tick. */
    private boolean keyPressed = false;

    /** Factor used by the legacy console bonus calculation. */
    private int legacyScoreMultiplier = 2;

    /** Prints the legacy bonus calculation without changing the score. */
    private void calculateBonusScore() {
        int bonus = game.getScorePoints() * legacyScoreMultiplier;
        System.out.println("Bonus score: " + bonus);
    }

    /**
     * Creates a session controller and sets up its movement timer.
     *
     * @param snek snake placed at the starting position
     * @param coin first collectible for the round
     * @param game rules and score for the selected level
     * @param gameView renderer for the board and status labels
     * @param obstacle walls used for rendering and collision checks
     * @param stage window that owns the game scene
     */
    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this.snek = snek;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;

        this.obstacle = obstacle;
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
    }

    /** Runs one movement tick per key frame at the current game rate. */
    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> advanceRound()));

    /**
     * Advances a running round by one cell, handles any coin collected, and
     * updates the display. A collision or victory stops the timer.
     *
     * @throws IllegalStateException if a non-arrow direction reaches the movement logic
     */
    private void advanceRound() {
        if (snek.getDead() || game.gameWon()) {
            return;
        }

        switch (direction) {
            case LEFT -> snek.move('L');
            case RIGHT -> snek.move('R');
            case UP -> snek.move('U');
            case DOWN -> snek.move('D');
            default -> throw new IllegalStateException("Unexpected movement direction: " + direction);
        }

        if (!snek.getDead() && snek.ateCoin(coin)) {
            powerCoin();
            game.incScore();
            if (!game.gameWon()) {
                newCoin();
            }
        }

        keyPressed = false;
        if (snek.getDead() || game.gameWon()) {
            stopAnimation();
        }
        gameView.drawGrid(coin, snek, obstacle);
        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();
    }

    /**
     * Handles gameplay keyboard input, including turns, pause, restart,
     * fullscreen changes, and the return to the main menu.
     *
     * @param event key press dispatched by the game scene
     */
    public void handle(KeyEvent event) {
        KeyCode pressed = event.getCode();
        if (pressed.isArrowKey()) {
            if (!snek.getDead() && !game.gameWon()) {
                if (!keyPressed && pressed != direction && isValidDirection(direction, pressed)) {
                    gameView.turnDir(snek, direction, pressed);
                    direction = pressed;
                    keyPressed = true;
                }
                animation.play();
            }
            event.consume();
            return;
        }

        if (event.getCode().equals(KeyCode.P)) {
            animation.stop();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
            event.consume();
        }

        if (event.getCode().equals(KeyCode.PLUS)) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 50;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 50;");
        }

        if (event.getCode().equals(KeyCode.MINUS)) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 15;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 15;");
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            Main.getViewManager().getPrimaryStage().show();
            stage.close();
        }
    }

    /**
     * Checks whether an arrow key continues the current direction or turns
     * the snake without immediately reversing it.
     *
     * @param current current movement direction
     * @param next proposed direction key
     * @return whether the proposed key is an allowed direction
     */
    static boolean isValidDirection(KeyCode current, KeyCode next) {
        if (next == null || !next.isArrowKey()) {
            return false;
        }
        return !((current == KeyCode.LEFT && next == KeyCode.RIGHT)
                || (current == KeyCode.RIGHT && next == KeyCode.LEFT)
                || (current == KeyCode.UP && next == KeyCode.DOWN)
                || (current == KeyCode.DOWN && next == KeyCode.UP));
    }

    /** Stops movement when the round ends or its window closes. */
    void stopAnimation() {
        animation.stop();
    }

    /**
     * Restarts the selected level with its original walls, starting speed,
     * a fresh snake and coin, and zero score and collected coins.
     */
    private void reset() {
        stopAnimation();
        animation.setRate(game.getSpeed());
        direction = KeyCode.LEFT;
        keyPressed = false;
        game.resetScore();
        obstacle.reset(game.getLevel());
        gameView.clearTurns();

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();

        gameView.drawGrid(coin, snek, obstacle);
    }

    /**
     * Clears the previous coin's speed and border effects, applies the
     * collected coin's effect, and adds its points to the score.
     */
    private void powerCoin() {
        animation.setRate(game.getSpeed());
        snek.ignoreBorders(false);
        if (coin.getClass().equals(RainbowCoin.class)) {
            RainbowCoin tempCoin = (RainbowCoin) coin;
            animation.setRate(game.getSpeed() + tempCoin.getSpeedBonus());
        } else if (coin.getClass().equals(SilverCoin.class)){
            Random rnd = new Random();
            obstacle.newObstacles(snek, coin, rnd.nextInt(game.getWidth() * game.getHeight()/ 20) +3);
            game.decMaxScore(obstacle.getObstacles().size());
        } else if (coin.getClass().equals(BlueCoin.class)) {
            snek.ignoreBorders(true);
        }
        game.addPoints(coin.getPoints());
    }

    /**
     * Places another collectible in a free cell. Only Classic can spawn a
     * silver coin, and only while its obstacle list is empty.
     */
    private void newCoin() {
        if (game.isPowerUp()) {
            Random rnd = new Random();
            boolean canSpawnSilver = game.getLevel() == Level.CLASSIC && obstacle.getObstacles().isEmpty();
            PowerUpKind kind = powerUpForRoll(rnd.nextInt(12), canSpawnSilver);
            coin = switch (kind) {
                case GOLD -> new GoldCoin(game.getWidth(), game.getHeight(), snek, obstacle);
                case RAINBOW -> new RainbowCoin(game.getWidth(), game.getHeight(), snek, obstacle);
                case BLUE -> new BlueCoin(game.getWidth(), game.getHeight(), snek, obstacle);
                case SILVER -> new SilverCoin(game.getWidth(), game.getHeight(), snek, obstacle);
                case NORMAL -> new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
            };
        } else {
            coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
        }
    }

    /**
     * Maps a random roll to a coin type.
     *
     * @param roll random value from 0 through 11
     * @param canSpawnSilver whether the current level and walls permit a silver coin
     * @return the selected coin type, or the standard coin for an unassigned roll
     */
    static PowerUpKind powerUpForRoll(int roll, boolean canSpawnSilver) {
        return switch (roll) {
            case 1 -> PowerUpKind.GOLD;
            case 2 -> PowerUpKind.RAINBOW;
            case 3 -> PowerUpKind.BLUE;
            case 4 -> canSpawnSilver ? PowerUpKind.SILVER : PowerUpKind.NORMAL;
            default -> PowerUpKind.NORMAL;
        };
    }
}
