package com.comp2042;

import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.Point;

/** Draws the snake board and updates the level, score, and round result shown to the player. */
public class GameView {

    /** Canvas added to the game scene as the board. */
    private Canvas gridCanvas;

    /** Drawing context for the layer containing the snake and current coin. */
    private GraphicsContext actorGraphics;

    /** Title of the overlay shown after a loss. */
    private Label gameOverLabel;

    /** Overlay shown when the player reaches the level's goal. */
    private Label gameWonLabel;

    /** Displays points and, in Sprint Maze, progress toward the coin target. */
    private Label scoreLabel;
    /** Displays the remaining steps in a move-limited round. */
    private Label movesRemainingLabel;

    /** Panel above the board containing the level goal and score. */
    private VBox hud;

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
    /** Obstacle layout owner used for the last background repaint. */
    private Obstacle paintedObstacle;
    /** Layout revision used for the last background repaint. */
    private long paintedLayoutRevision;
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
        gridCanvas = new Canvas(boardWidth, boardHeight);
        actors = new Canvas(boardWidth, boardHeight);
        actorGraphics = actors.getGraphicsContext2D();
        paintedObstacle = null;
        drawGrid(coin, snake, obstacle);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        gameOverLabel.setVisible(false);

        Label lossControls = new Label("Tab to RESTART\nEsc to EXIT");
        lossControls.setId("lossControls");
        lossControls.setTextAlignment(TextAlignment.CENTER);
        lossControls.setLineSpacing(3);
        VBox gameOverPanel = new VBox(8, gameOverLabel, lossControls);
        gameOverPanel.setId("gameOverPanel");
        gameOverPanel.setAlignment(Pos.CENTER);
        gameOverPanel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        gameOverPanel.visibleProperty().bind(gameOverLabel.visibleProperty());
        gameOverPanel.managedProperty().bind(gameOverPanel.visibleProperty());

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.setVisible(false);

        Label levelGoalLabel = new Label(game.getLevel() + "  |  Goal: " + game.getLevel().goalText());
        levelGoalLabel.setId("levelGoalLabel");
        scoreLabel = new Label();
        scoreLabel.setId("scoreLabel");

        Label versionLabel = new Label(Main.versionLabel());
        versionLabel.setId("buildVersionLabel");
        HBox levelBar = new HBox(10, levelGoalLabel, versionLabel);
        levelBar.setAlignment(Pos.CENTER);
        hud = new VBox(6, levelBar, scoreLabel);
        hud.setId("gameHud");
        hud.setAlignment(Pos.CENTER);
        if (game.getLevel().hasMoveLimit()) {
            movesRemainingLabel = new Label();
            movesRemainingLabel.setId("movesRemainingLabel");
            hud.getChildren().add(movesRemainingLabel);
        }
        updateScoreLabel();
        return new StackPane(gridCanvas, actors, gameOverPanel, gameWonLabel);
    }

    /** {@return the level goal and score panel created by {@link #makeBoard}} */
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

        actors.setWidth(gridCanvas.getWidth());
        actors.setHeight(gridCanvas.getHeight());
        gameOverLabel.setFont(new Font("Arial", 25 * fullScale));
        gameWonLabel.setFont(new Font("Arial", 25 * fullScale));
        String resultStyle = fullScreen ? "-fx-font-size: 50;" : "-fx-font-size: 15;";
        gameOverLabel.setStyle(resultStyle);
        gameWonLabel.setStyle(resultStyle);
        drawGrid(coin, snek, obstacle);
    }

    /**
     * Clears and repaints the board with the current coin, snake, and obstacles.
     *
     * @param coin current coin, or {@code null} when all cells are occupied
     * @param snek snake and its current head and body positions
     * @param obstacle obstacle cells to draw
     */
    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle) {
        drawGrid(coin, snek, obstacle, null, null, 0);
    }

    /**
     * Draws the current board with the snake partially advanced along its next step.
     *
     * @param coin current coin, or {@code null} when all cells are occupied
     * @param snek snake and its last committed positions
     * @param obstacle obstacle cells to draw
     * @param nextHead next legal landing cell, or {@code null} to draw the committed positions
     * @param nextDirection direction of the next step
     * @param progress fraction of the step to draw, between zero inclusive and one exclusive
     */
    void drawGrid(Coin coin, Snake snek, Obstacle obstacle, Point nextHead, Direction nextDirection, double progress) {
        double cellSize = game.getMultiplier() * fullScale;
        long layoutRevision = obstacle.getLayoutRevision();
        if (paintedObstacle != obstacle || paintedLayoutRevision != layoutRevision || paintedSize != cellSize) {
            var board = gridCanvas.getGraphicsContext2D();
            BoardArtwork.drawBackground(board, game.getWidth(), game.getHeight(), cellSize, appearance.floor());
            BoardArtwork.drawWalls(board, obstacle.getObstacles(), cellSize, appearance.walls());
            paintedObstacle = obstacle;
            paintedLayoutRevision = layoutRevision;
            paintedSize = cellSize;
        }
        actorGraphics.clearRect(0, 0, actors.getWidth(), actors.getHeight());

        Point coinPosition = coin == null ? null : coin.getPos();
        if (coinPosition != null) {
            double coinX = coinPosition.x * cellSize;
            double coinY = coinPosition.y * cellSize;
            actorGraphics.setFill(COIN_HALO);
            actorGraphics.fillOval(coinX + 0.04 * cellSize, coinY + 0.04 * cellSize, 0.92 * cellSize, 0.92 * cellSize);
            double inset = 0.075 * cellSize;
            double coinSize = cellSize - 2 * inset;
            actorGraphics.drawImage(coin.getImage(), coinX + inset, coinY + inset, coinSize, coinSize);
        }

        boolean moving = nextHead != null && progress > 0;
        boolean grows = moving && nextHead.equals(coinPosition);
        snakeArtwork.draw(actorGraphics, snek, nextDirection, moving ? progress : 0, grows, cellSize);
    }

    /**
     * Updates the game over overlay after a collision or when the move budget runs out.
     *
     * @param snek snake whose state determines overlay visibility
     */
    public void gameOver(Snake snek) {
        boolean ranOutOfMoves = game.movesExhausted();
        gameOverLabel.setText(ranOutOfMoves ? "OUT OF MOVES" : "GAME OVER");
        gameOverLabel.setVisible(snek.getDead() || ranOutOfMoves);
    }

    /** Updates the victory overlay to reflect whether the level goal has been reached. */
    public void gameWon() {
        gameWonLabel.setVisible(game.gameWon());
    }

    /** Refreshes points, coin progress and the move budget where applicable. */
    public void updateScoreLabel() {
        String score = "Score: " + game.getScorePoints();
        if (game.getLevel().hasFixedCoinGoal()) {
            score += "    Coins: " + game.getCoinsCollected() + "/" + game.getCoinGoal();
        }
        scoreLabel.setText(score);
        if (movesRemainingLabel != null) {
            movesRemainingLabel.setText("Moves left: " + game.getMovesRemaining());
        }
    }

}
