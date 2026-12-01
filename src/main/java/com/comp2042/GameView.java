package com.comp2042;

import javafx.geometry.Pos;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.Point;
import java.util.List;

/** Draws the snake board and updates the level, score, and round result shown to the player. */
public class GameView {

    /** Canvas added to the game scene as the board. */
    public Canvas gridCanvas;

    /** Drawing context for the board canvas, created in {@link #makeScene}. */
    public GraphicsContext gc;

    /** Overlay shown when a collision ends the round. */
    public Label gameOverLabel;

    /** Overlay shown when the player reaches the level's goal. */
    public Label gameWonLabel;

    /** Displays points and, in Maze, coins collected toward the goal. */
    private Label scoreLabel;

    /** Panel above the board containing the level goal and score. */
    private VBox hud;

    /** Tracks whether the game over overlay is currently visible. */
    private boolean gameOverVis = false;

    /** Tracks whether the victory overlay is currently visible. */
    private boolean gameWonVis = false;

    /** Source of the level rules, board dimensions, and score. */
    private final Game game;

    /** Board width in pixels at normal window size. */
    private final double boardWidth;

    /** Board height in pixels at normal window size. */
    private final double boardHeight;

    /** Scale factor for drawing grid cells and sprites at the current window size. */
    private double fullScale = 1;

    /** Whether the canvas has already been expanded for full screen. */
    private boolean fullsize = false;

    /** Sprite rotated to face the last successful direction. */
    private final ImageView headSprite = new ImageView(new Image("resources/views/res/snakehead.png"));
    /** Sprite for a straight body segment. */
    private final ImageView bodySprite = new ImageView(new Image("resources/views/res/snakebody.png"));
    /** Sprite for a segment where the snake turns. */
    private final ImageView turnSprite = new ImageView(new Image("resources/views/res/snaketurnleft.png"));
    /** Sprite that tapers away from the head. */
    private final ImageView tailSprite = new ImageView(new Image("resources/views/res/snaketail.png"));
    /** Keeps the background transparent when rotating sprites. */
    private final SnapshotParameters spriteSnapshot = new SnapshotParameters();

    /**
     * Creates a board view sized for the game model.
     *
     * @param game game model that supplies the board size, level, and score
     */
    public GameView(Game game) {
        this.game = game;
        boardWidth = game.getWidth() * game.getMultiplier();
        boardHeight = game.getHeight() * game.getMultiplier();
        spriteSnapshot.setFill(Color.TRANSPARENT);
    }

    /**
     * Creates the canvas, overlays, and score panel, then draws the starting board.
     *
     * @param snek snake to draw at its starting position
     * @param coin first coin to display
     * @param obstacle starting obstacle layout for the selected level
     */
    public void makeScene(Snake snek, Coin coin, Obstacle obstacle) {
        gridCanvas = new Canvas(boardWidth, boardHeight);
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snek, obstacle);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "resources/views/styling.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        Label levelGoalLabel = new Label(game.getLevel() + "  |  Goal: " + game.getLevel().goalText());
        levelGoalLabel.setId("levelGoalLabel");
        scoreLabel = new Label();
        scoreLabel.setId("scoreLabel");
        updateScoreLabel();

        Label versionLabel = new Label(Main.versionLabel());
        versionLabel.setId("buildVersionLabel");
        hud = new VBox(4, levelGoalLabel, scoreLabel, versionLabel);
        hud.setId("gameHud");
        hud.setAlignment(Pos.CENTER);
        hud.getStylesheets().add(css);
    }

    /** {@return the level goal and score panel created by {@link #makeScene}} */
    VBox getHud() {
        return hud;
    }

    /**
     * Switches the game window between full screen and normal size, then redraws the board.
     *
     * @param fullScreen whether to enter full screen
     * @param primaryStage window displaying the game
     * @param obstacle obstacle layout to redraw
     * @param snek snake to redraw
     * @param coin current coin to redraw
     */
    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snek, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        if (fullScreen && !fullsize) {
            var bounds = Screen.getPrimary().getBounds();
            double widthScale = bounds.getWidth() / boardWidth;
            double heightScale = (bounds.getHeight() - hud.getHeight()) / boardHeight;
            fullScale = Math.min(widthScale, heightScale);
            gridCanvas.setWidth(boardWidth * fullScale);
            gridCanvas.setHeight(boardHeight * fullScale);
            fullsize = true;
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(boardWidth);
            gridCanvas.setHeight(boardHeight);
            fullsize = false;
        }

        gameOverLabel.setFont(new Font("Arial", 25 * fullScale));
        gameWonLabel.setFont(new Font("Arial", 25 * fullScale));
        drawGrid(coin, snek, obstacle);
    }

    /**
     * Clears and repaints the board with the current coin, snake, and obstacles.
     *
     * @param coin current coin and its grid position
     * @param snek snake and its current head and body positions
     * @param obstacle obstacle cells to draw
     */
    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle) {
        gc.setFill(game.getColor());
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        double cellSize = game.getMultiplier() * fullScale;
        Point coinPosition = coin.getPos();
        double coinSize = cellSize - 3 * fullScale;
        gc.drawImage(coin.getImage(), coinPosition.x * cellSize, coinPosition.y * cellSize, coinSize, coinSize);

        List<Point> body = snek.getBody();
        Point head = snek.getHead();
        for (int index = 0; index < body.size(); index++) {
            drawBody(body, head, index, cellSize);
        }
        drawSprite(headSprite, head, rotation(snek.getDirection()), cellSize);

        gc.setFill(obstacle.getColor());
        for (Point point : obstacle.getObstacles()) {
            gc.fillRect(point.x * cellSize, point.y * cellSize, cellSize, cellSize);
        }
    }

    /**
     * Chooses the tail, corner, or straight sprite from the current body geometry.
     *
     * @param body body cells in tail-to-head order
     * @param head current head cell
     * @param index segment to draw
     * @param cellSize grid cell size in pixels
     */
    private void drawBody(List<Point> body, Point head, int index, double cellSize) {
        Point cell = body.get(index);
        Point ahead = index + 1 < body.size() ? body.get(index + 1) : head;
        Direction towardHead = neighborDirection(cell, ahead);
        if (index == 0) {
            drawSprite(tailSprite, cell, rotation(towardHead), cellSize);
            return;
        }

        Direction towardTail = neighborDirection(cell, body.get(index - 1));
        if (towardTail.isOpposite(towardHead)) {
            boolean horizontal = towardHead == Direction.RIGHT || towardHead == Direction.LEFT;
            drawSprite(bodySprite, cell, horizontal ? 270 : 0, cellSize);
        } else {
            drawSprite(turnSprite, cell, cornerRotation(towardHead, towardTail), cellSize);
        }
    }

    /**
     * Finds the direction between adjacent snake cells, including cells across a wrapped edge.
     *
     * @param from cell whose sprite is being oriented
     * @param neighbor adjacent cell in the snake
     * @return direction toward the neighbor, treating a wrap as one step
     */
    private static Direction neighborDirection(Point from, Point neighbor) {
        int dx = neighbor.x - from.x;
        if (dx != 0) {
            return dx == 1 || dx < -1 ? Direction.RIGHT : Direction.LEFT;
        }
        int dy = neighbor.y - from.y;
        return dy == 1 || dy < -1 ? Direction.DOWN : Direction.UP;
    }

    /**
     * Converts a direction into the clockwise rotation of the head or tail sprite.
     *
     * @param direction direction the sprite must face
     * @return clockwise rotation in degrees
     */
    private static int rotation(Direction direction) {
        return switch (direction) {
            case UP -> 0;
            case RIGHT -> 90;
            case DOWN -> 180;
            case LEFT -> 270;
        };
    }

    /**
     * Finds the corner sprite rotation that connects two orthogonal neighbors.
     *
     * @param first direction toward one neighbor
     * @param second direction toward the other neighbor
     * @return clockwise rotation in degrees from the default down-and-left corner
     */
    private static int cornerRotation(Direction first, Direction second) {
        boolean reachesUp = first == Direction.UP || second == Direction.UP;
        boolean reachesLeft = first == Direction.LEFT || second == Direction.LEFT;
        if (reachesUp) {
            return reachesLeft ? 90 : 180;
        }
        return reachesLeft ? 0 : 270;
    }

    /**
     * Rotates a sprite and renders it in a board cell.
     *
     * @param sprite sprite to draw
     * @param cell board coordinates
     * @param rotation clockwise rotation in degrees
     * @param cellSize width and height of a grid cell in pixels
     */
    private void drawSprite(ImageView sprite, Point cell, int rotation, double cellSize) {
        sprite.setRotate(rotation);
        Image rotated = sprite.snapshot(spriteSnapshot, null);
        gc.drawImage(rotated, cell.x * cellSize, cell.y * cellSize, cellSize, cellSize);
    }

    /**
     * Updates the game over overlay to reflect whether the snake has collided.
     *
     * @param snek snake whose state determines overlay visibility
     */
    public void gameOver(Snake snek) {
        if (snek.getDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
        } else if (!snek.getDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverVis = false;
        }
    }

    /** Updates the victory overlay to reflect whether the level goal has been reached. */
    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

    /** Refreshes the points display and includes coin progress for a level with a fixed goal. */
    public void updateScoreLabel() {
        String score = "Score: " + game.getScorePoints();
        if (game.getLevel().hasFixedCoinGoal()) {
            score += "    Coins: " + game.getCoinsCollected() + "/" + game.getCoinGoal();
        }
        scoreLabel.setText(score);
    }

}
