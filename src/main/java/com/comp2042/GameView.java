package com.comp2042;

import javafx.geometry.Pos;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.*;
import java.util.Arrays;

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

    /** Turn sprite rotation in quarter turns, indexed by x and y, with zero for no recorded turn. */
    private final int[][] turnArray;

    /**
     * Creates a board view sized for the game model.
     *
     * @param game game model that supplies the board size, level, and score
     */
    public GameView(Game game) {
        this.game = game;
        boardWidth = game.getWidth() * game.getMultiplier();
        boardHeight = game.getHeight() * game.getMultiplier();
        turnArray = new int[game.getWidth()][game.getHeight()];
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

        hud = new VBox(4, levelGoalLabel, scoreLabel);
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

        int bodyIndex = 0;
        for (Point point : snek.getBody()) {
            drawBody(snek, point, bodyIndex);
            bodyIndex++;
        }

        drawHead(snek);

        gc.setFill(obstacle.getColor());
        for (Point point : obstacle.getObstacles()) {
            gc.fillRect(point.x * cellSize, point.y * cellSize, cellSize, cellSize);
        }
    }

    /**
     * Rotates the head sprite to face the direction of movement and draws it at the head cell.
     *
     * @param snek snake that supplies the head position, sprite, and direction
     */
    private void drawHead(Snake snek) {
        snek.getImageViewHead().setRotate(snek.getSnakeDir());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = snek.getImageViewHead().snapshot(params, null);
        Point head = snek.getHead();
        double cellSize = game.getMultiplier() * fullScale;
        gc.drawImage(rotatedImage, head.x * cellSize, head.y * cellSize, cellSize, cellSize);
    }

    /**
     * Draws a body cell using the tail, corner, or straight sprite and clears the turn at the tail.
     *
     * @param snek snake that supplies the segment positions and sprites
     * @param point position of the segment on the grid
     * @param index segment index, starting with zero at the tail
     */
    private void drawBody(Snake snek, Point point, int index) {
        Image rotatedImage;
        if (snek.getBody().size() <= 1) {
            snek.getImageViewTail().setRotate(snek.getSnakeDir());
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewTail().snapshot(params, null);
        } else if (index == 0) {
            int rotateTail;
            if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() - 1) {
                rotateTail = 0;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() + 1) {
                rotateTail = 180;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() - 1 && snek.getBody().get(1).getY() == snek.getBody().get(0).getY()) {
                rotateTail = 270;
            } else {
                rotateTail = 90;
            }
            snek.getImageViewTail().setRotate(rotateTail);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewTail().snapshot(params, null);
        } else if (index > 0 && (turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()] != 0)) {
            snek.getImageViewTurn().setRotate(90 * turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()]);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewTurn().snapshot(params, null);
        } else {
            snek.getImageViewBody().setRotate(snek.getBodyDir(index));
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewBody().snapshot(params, null);
        }

        if (turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] != 0) {
            turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] = 0;
        }

        double cellSize = game.getMultiplier() * fullScale;
        gc.drawImage(rotatedImage, point.x * cellSize, point.y * cellSize, cellSize, cellSize);
    }

    /**
     * Records the corner orientation at the current head cell for later body rendering.
     *
     * @param snek snake whose head cell is turning
     * @param previous direction before the turn
     * @param next direction after the turn
     */
    public void turnDir(Snake snek, KeyCode previous, KeyCode next) {
        if ((previous == KeyCode.LEFT && next == KeyCode.UP) || (previous == KeyCode.DOWN && next == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 2;
        } else if ((previous == KeyCode.LEFT && next == KeyCode.DOWN) || (previous == KeyCode.UP && next == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 3;
        } else if ((previous == KeyCode.RIGHT && next == KeyCode.UP) || (previous == KeyCode.DOWN && next == KeyCode.LEFT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 1;
        } else if ((previous == KeyCode.UP && next == KeyCode.LEFT) || (previous == KeyCode.RIGHT && next == KeyCode.DOWN)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 4;
        } else turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 0;
    }

    /** Clears the recorded corner orientations when a round restarts. */
    void clearTurns() {
        for (int[] column : turnArray) {
            Arrays.fill(column, 0);
        }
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
