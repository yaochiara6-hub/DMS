package com.comp2042;

import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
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

    /** Draws the snake from its continuous on-screen outline. */
    private final SnakeArtwork snakeArtwork;
    /** Selected artwork for this session, including restarts. */
    private final Appearance appearance;
    /** Transparent gameplay layer above the stationary floor and walls. */
    private Canvas actors;
    /** Saved obstacle coordinates from the last background repaint. */
    private List<Point> paintedWalls;
    /** Cell size at which the stationary layer was last drawn. */
    private double paintedSize;

    /** Faint halo behind the current pickup to separate it from the grid. */
    private static final Color COIN_HALO = Color.web("#B6E3CC", 0.16);

    /**
     * Creates a board view sized for the game model.
     *
     * @param game game model that supplies the board size, level, and score
     */
    public GameView(Game game) {
        this(game, Appearance.DEFAULT);
    }

    /**
     * Creates a view with the selected art.
     * @param game round model
     * @param appearance selected snake, walls and floor
     */
    GameView(Game game, Appearance appearance) {
        this.game = game;
        this.appearance = appearance;
        boardWidth = game.getWidth() * game.getMultiplier();
        boardHeight = game.getHeight() * game.getMultiplier();
        snakeArtwork = new SnakeArtwork(game.getWidth(), game.getHeight(), appearance.snake());
    }

    /**
     * Builds the live board, separating the static artwork from the animated objects.
     * @param snake starting snake
     * @param coin starting pickup
     * @param obstacle initial wall layout
     * @return board and result overlays
     */
    StackPane makeBoard(Snake snake, Coin coin, Obstacle obstacle) {
        actors = new Canvas(boardWidth, boardHeight);
        makeScene(snake, coin, obstacle);
        return new StackPane(gridCanvas, actors, gameOverLabel, gameWonLabel);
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
        gc = (actors == null ? gridCanvas : actors).getGraphicsContext2D();
        paintedWalls = null;
        drawGrid(coin, snek, obstacle);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.setVisible(false);

        Label levelGoalLabel = new Label(game.getLevel() + "  |  Goal: " + game.getLevel().goalText());
        levelGoalLabel.setId("levelGoalLabel");
        scoreLabel = new Label();
        scoreLabel.setId("scoreLabel");
        updateScoreLabel();

        Label versionLabel = new Label(Main.versionLabel());
        versionLabel.setId("buildVersionLabel");
        HBox levelBar = new HBox(10, levelGoalLabel, versionLabel);
        levelBar.setAlignment(Pos.CENTER);
        hud = new VBox(6, levelBar, scoreLabel);
        hud.setId("gameHud");
        hud.setAlignment(Pos.CENTER);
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

        if (actors != null) {
            actors.setWidth(gridCanvas.getWidth());
            actors.setHeight(gridCanvas.getHeight());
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
        drawGrid(coin, snek, obstacle, null, null, 0);
    }

    /**
     * Draws the current board with the snake partially advanced along its next step.
     *
     * @param coin current coin and its grid position
     * @param snek snake and its last committed positions
     * @param obstacle obstacle cells to draw
     * @param nextHead next legal landing cell, or {@code null} to draw the committed positions
     * @param nextDirection direction of the next step
     * @param progress fraction of the step to draw, between zero inclusive and one exclusive
     */
    void drawGrid(Coin coin, Snake snek, Obstacle obstacle, Point nextHead, Direction nextDirection, double progress) {
        double cellSize = game.getMultiplier() * fullScale;
        var walls = obstacle.getObstacles();
        if (actors == null || paintedSize != cellSize || !walls.equals(paintedWalls)) {
            var board = gridCanvas.getGraphicsContext2D();
            BoardArtwork.drawBackground(board, game.getWidth(), game.getHeight(), cellSize, appearance.floor());
            BoardArtwork.drawWalls(board, walls, cellSize, appearance.walls());
            if (actors != null) {
                paintedSize = cellSize;
                paintedWalls = walls.stream().map(Point::new).toList();
            }
        }
        if (actors != null) {
            gc.clearRect(0, 0, actors.getWidth(), actors.getHeight());
        }

        Point coinPosition = coin.getPos();
        double coinX = coinPosition.x * cellSize;
        double coinY = coinPosition.y * cellSize;
        gc.setFill(COIN_HALO);
        gc.fillOval(coinX + 0.04 * cellSize, coinY + 0.04 * cellSize, 0.92 * cellSize, 0.92 * cellSize);
        double inset = 0.075 * cellSize;
        double coinSize = cellSize - 2 * inset;
        gc.drawImage(coin.getImage(), coinX + inset, coinY + inset, coinSize, coinSize);

        boolean moving = nextHead != null && progress > 0;
        boolean grows = moving && nextHead.equals(coinPosition);
        snakeArtwork.draw(gc, snek, nextDirection, moving ? progress : 0, grows, cellSize);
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
