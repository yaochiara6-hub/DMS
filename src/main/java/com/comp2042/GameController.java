package com.comp2042;

import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.awt.Point;
import java.util.Random;

/**
 * Runs one game session. Translates keyboard input into movement, coordinates
 * pickups, and renders intermediate frames between grid steps.
 */
public class GameController {
    /** Caps catch-up after a long pause in JavaFX pulses so the snake cannot skip many cells. */
    private static final double MAX_FRAME_GAP_SECONDS = 0.1;

    /** Snake for the current attempt, replaced on restart. */
    private Snake snek;
    /** Collectible currently on the board, or null when the snake fills every open cell. */
    private Coin coin;
    /** Renders the board and the round status. */
    private final GameView gameView;
    /** Holds the selected level, score, and win condition. */
    private final Game game;
    /** Window for this game session. */
    private final Stage stage;
    /** Walls occupied by the current level or added by a silver coin. */
    private final Obstacle obstacle;
    /** Random source for pickup effects and coin type selection. */
    private final Random coinRandom = new Random();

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
        nextHead = snek.previewDestination(movementDirection(direction), coinPosition(), obstacle.getObstacles());
        stepPlanned = true;
    }

    /** Draws the current position or the fraction of the prepared step. */
    private void drawCurrentFrame() {
        gameView.drawGrid(coin, snek, obstacle, nextHead, movementDirection(direction), progress);
    }

    /**
     * Advances a running round by one cell, handles any coin collected, and
     * updates round progress. Victory, a collision, or an exhausted move budget ends the round.
     */
    private void advanceRound() {
        if (roundFinished()) {
            return;
        }

        boolean collected = snek.move(movementDirection(direction), coinPosition(), obstacle.getObstacles());
        if (!snek.getDead()) {
            game.recordMove();
        }
        if (collected) {
            stepRate = coin.collect(game, snek, obstacle, coinRandom);
            game.incScore();
            if (!roundFinished()) {
                newCoin();
            }
        }
        if (collected || game.getLevel().hasMoveLimit()) {
            gameView.updateScoreLabel();
        }

        if (roundFinished()) {
            stopAnimation();
            nextHead = null;
            gameView.drawGrid(coin, snek, obstacle);
            gameView.gameWon();
            gameView.gameOver(snek);
        }
    }

    /** {@return the collectible cell, or null when the board has no coin} */
    private Point coinPosition() {
        return coin == null ? null : coin.getPos();
    }

    /** {@return whether play has reached a terminal round state} */
    private boolean roundFinished() {
        return snek.getDead() || game.gameWon() || game.movesExhausted();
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
            if (!roundFinished()) {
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

        if (pressed == KeyCode.PLUS) {
            setFullscreen(true);
        }

        if (pressed == KeyCode.MINUS) {
            setFullscreen(false);
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            Main.getViewManager().getPrimaryStage().show();
            stage.close();
        }
    }

    /**
     * Toggles full screen when F11 is released so holding the key switches only once.
     * @param event key release dispatched by the game scene
     */
    void handleKeyRelease(KeyEvent event) {
        if (event.getCode() == KeyCode.F11) {
            setFullscreen(!stage.isFullScreen());
            event.consume();
        }
    }

    /**
     * Changes the display size and redraws the current animation frame.
     * @param fullscreen whether to enter full screen
     */
    private void setFullscreen(boolean fullscreen) {
        gameView.scaleToFullscreen(fullscreen, stage, obstacle, snek, coin);
        drawCurrentFrame();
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
     * Places another collectible when a free cell is available.
     * Silver coins can spawn on a Classic board with no obstacles.
     */
    private void newCoin() {
        int occupied = snek.occupiedCellCount() + obstacle.getObstacleCount();
        if (occupied == game.getWidth() * game.getHeight()) {
            coin = null;
            return;
        }
        if (game.isPowerUp()) {
            boolean canSpawnSilver = game.getLevel() == Level.CLASSIC && obstacle.getObstacleCount() == 0;
            CoinEffect kind = powerUpForRoll(coinRandom.nextInt(12), canSpawnSilver);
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
    static CoinEffect powerUpForRoll(int roll, boolean canSpawnSilver) {
        return switch (roll) {
            case 1 -> CoinEffect.GOLD;
            case 2 -> CoinEffect.RAINBOW;
            case 3 -> CoinEffect.BLUE;
            case 4 -> canSpawnSilver ? CoinEffect.SILVER : CoinEffect.NORMAL;
            default -> CoinEffect.NORMAL;
        };
    }
}
