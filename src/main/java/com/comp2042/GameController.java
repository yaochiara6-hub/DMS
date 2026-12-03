package com.comp2042;

import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.awt.Point;
import java.util.Random;

/**
 * Runs one game session. Translates keyboard input into movement, applies
 * coin effects, and renders intermediate frames between grid steps.
 */
public class GameController {
    /** Caps catch-up after a long pause in JavaFX pulses so the snake cannot skip many cells. */
    private static final double MAX_FRAME_GAP_SECONDS = 0.1;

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

    /** Direction of the step currently being displayed. */
    private KeyCode direction = KeyCode.LEFT;
    /** One turn accepted for the next cell boundary. */
    private KeyCode queuedDirection;
    /** Legal landing cell of the current step, or null when a collision is ahead. */
    private Point nextHead;
    /** Whether a step is prepared, including while paused. */
    private boolean stepPlanned;
    /** Fraction of the current grid step rendered so far. */
    private double progress;
    /** Current cells per second, including any coin effect. */
    private double stepRate;
    /** Timestamp in nanoseconds of the previous frame, or zero before the first pulse. */
    private long lastPulse;
    /** Whether frame rendering and movement are active. */
    private boolean running;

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
        stepRate = game.getSpeed();
    }

    /** Redraws at JavaFX's pulse rate while the round is running. */
    private final AnimationTimer animation = new AnimationTimer() {
        @Override
        public void handle(long now) {
            renderFrame(now);
        }
    };

    /**
     * Advances the visual progress at the current rate and commits moves only at cell boundaries.
     *
     * @param now JavaFX pulse timestamp in nanoseconds
     */
    private void renderFrame(long now) {
        double elapsed = lastPulse == 0 ? 0 : Math.min((now - lastPulse) / 1_000_000_000.0, MAX_FRAME_GAP_SECONDS);
        lastPulse = now;
        while (running && elapsed >= (1 - progress) / stepRate) {
            elapsed -= (1 - progress) / stepRate;
            advanceRound();
            progress = 0;
            if (running) {
                prepareStep();
            }
        }
        if (running) {
            progress += elapsed * stepRate;
            drawCurrentFrame();
        }
    }

    /** Applies the queued turn and determines the next drawable destination. */
    private void prepareStep() {
        if (queuedDirection != null) {
            direction = queuedDirection;
            queuedDirection = null;
        }
        nextHead = snek.previewDestination(movementDirection(direction), coin.getPos(), obstacle.getObstacles());
        stepPlanned = true;
    }

    /** Draws the current position or the fraction of the prepared step. */
    private void drawCurrentFrame() {
        gameView.drawGrid(coin, snek, obstacle, nextHead, movementDirection(direction), progress);
    }

    /**
     * Advances a running round by one cell, handles any coin collected, and
     * updates the score. A collision or victory stops the timer and draws the final board.
     */
    private void advanceRound() {
        if (snek.getDead() || game.gameWon()) {
            return;
        }

        if (snek.move(movementDirection(direction), coin.getPos(), obstacle.getObstacles())) {
            powerCoin();
            game.incScore();
            if (!game.gameWon()) {
                newCoin();
            }
            gameView.updateScoreLabel();
        }

        if (snek.getDead() || game.gameWon()) {
            stopAnimation();
            nextHead = null;
            gameView.drawGrid(coin, snek, obstacle);
            gameView.gameWon();
            gameView.gameOver(snek);
        }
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
                acceptTurn(pressed);
                if (!running) {
                    if (!stepPlanned) {
                        prepareStep();
                    }
                    running = true;
                    animation.start();
                }
            }
            event.consume();
            return;
        }

        if (event.getCode().equals(KeyCode.P)) {
            stopAnimation();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
            event.consume();
        }

        if (event.getCode().equals(KeyCode.PLUS)) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coin);
            drawCurrentFrame();
            gameView.gameOverLabel.setStyle("-fx-font-size: 50;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 50;");
        }

        if (event.getCode().equals(KeyCode.MINUS)) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coin);
            drawCurrentFrame();
            gameView.gameOverLabel.setStyle("-fx-font-size: 15;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 15;");
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            Main.getViewManager().getPrimaryStage().show();
            stage.close();
        }
    }

    /**
     * Lets the player turn before a step becomes visible. Once the snake is between
     * cells, saves one turn for the next cell boundary so the sprites do not jump.
     *
     * @param pressed the requested arrow key
     */
    private void acceptTurn(KeyCode pressed) {
        if (pressed == direction) {
            return;
        }
        if (!stepPlanned || progress == 0 || nextHead == null) {
            Direction requested = movementDirection(pressed);
            if (requested != null && !requested.isOpposite(snek.getDirection())) {
                direction = pressed;
                queuedDirection = null;
                progress = 0;
                prepareStep();
            }
        } else if (queuedDirection == null && isValidDirection(direction, pressed)) {
            queuedDirection = pressed;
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
        Direction nextDirection = movementDirection(next);
        return nextDirection != null && !nextDirection.isOpposite(movementDirection(current));
    }

    /**
     * Converts a JavaFX input key into a board direction.
     *
     * @param key key to translate, which may be {@code null}
     * @return the corresponding direction, or {@code null} for a non-arrow key
     */
    private static Direction movementDirection(KeyCode key) {
        return switch (key) {
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            case null, default -> null;
        };
    }

    /** Pauses movement and clears the timestamp so time does not accumulate while paused. */
    void stopAnimation() {
        animation.stop();
        running = false;
        lastPulse = 0;
    }

    /**
     * Restarts the selected level with its original walls, starting speed,
     * a fresh snake and coin, and zero score and collected coins.
     */
    private void reset() {
        stopAnimation();
        stepRate = game.getSpeed();
        direction = KeyCode.LEFT;
        queuedDirection = null;
        nextHead = null;
        stepPlanned = false;
        progress = 0;
        game.resetScore();
        obstacle.reset(game.getLevel());

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder());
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
        stepRate = game.getSpeed();
        snek.ignoreBorders(false);
        if (coin.getClass().equals(RainbowCoin.class)) {
            RainbowCoin tempCoin = (RainbowCoin) coin;
            stepRate += tempCoin.getSpeedBonus();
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
