package com.comp2042;

import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.VBox;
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

    /** Head sprites in clockwise quarter-turn order. */
    private final Image[] headSprites = loadRotations("snakehead.png");
    /** Straight body sprites in clockwise quarter-turn order. */
    private final Image[] bodySprites = loadRotations("snakebody.png");
    /** Corner body sprites in clockwise quarter-turn order. */
    private final Image[] turnSprites = loadRotations("snaketurnleft.png");
    /** Tail sprites in clockwise quarter-turn order. */
    private final Image[] tailSprites = loadRotations("snaketail.png");

    /**
     * Creates a board view sized for the game model.
     *
     * @param game game model that supplies the board size, level, and score
     */
    public GameView(Game game) {
        this.game = game;
        boardWidth = game.getWidth() * game.getMultiplier();
        boardHeight = game.getHeight() * game.getMultiplier();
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
        gc.setFill(game.getColor());
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        double cellSize = game.getMultiplier() * fullScale;
        Point coinPosition = coin.getPos();
        double coinSize = cellSize - 3 * fullScale;
        gc.drawImage(coin.getImage(), coinPosition.x * cellSize, coinPosition.y * cellSize, coinSize, coinSize);

        boolean moving = nextHead != null && progress > 0;
        boolean grows = moving && nextHead.equals(coinPosition);
        drawSnake(snek, nextDirection, moving ? progress : 0, grows, cellSize);

        gc.setFill(obstacle.getColor());
        for (Point point : obstacle.getObstacles()) {
            gc.fillRect(point.x * cellSize, point.y * cellSize, cellSize, cellSize);
        }
    }

    /**
     * Draws stationary body cells and moves the head and tail along the board edges between cells.
     *
     * @param snek snake and its last committed positions
     * @param nextDirection direction of the next step when movement is visible
     * @param progress fraction of the step to draw
     * @param grows whether the step retains the current tail cell
     * @param cellSize grid cell size in pixels
     */
    private void drawSnake(Snake snek, Direction nextDirection, double progress, boolean grows, double cellSize) {
        List<Point> body = snek.getBody();
        Point head = snek.getHead();
        Direction headDirection = snek.getDirection();
        Point tail = body.getFirst();
        Point nextTail = body.size() > 1 ? body.get(1) : head;
        Direction tailDirection = neighborDirection(tail, nextTail);
        double tailProgress = grows ? 0 : progress;

        for (int index = 1; index < body.size(); index++) {
            Point cell = body.get(index);
            Point ahead = index + 1 < body.size() ? body.get(index + 1) : head;
            Direction towardTail = neighborDirection(cell, body.get(index - 1));
            Direction towardHead = neighborDirection(cell, ahead);
            drawSegment(bodySprite(towardHead, towardTail), cell,
                    towardTail, index == 1 ? tailProgress : 0, null, 0, cellSize);
        }

        if (progress > 0) {
            Direction towardTail = neighborDirection(head, body.getLast());
            double visible = towardTail.isOpposite(nextDirection) ? progress : Math.min(1, 0.5 + progress);
            drawSegment(bodySprite(nextDirection, towardTail), head,
                    towardTail, body.size() == 1 ? tailProgress : 0, nextDirection, 1 - visible, cellSize);
            headDirection = nextDirection;
        }

        int tailRotation = rotation(tailDirection);
        double tailTurn = 0;
        if (tailProgress > 0) {
            Point ahead = body.size() > 2 ? body.get(2) : head;
            Direction tailFacing = body.size() == 1 ? nextDirection : neighborDirection(nextTail, ahead);
            int quarterTurns = Math.floorMod(rotation(tailFacing) - tailRotation + 2, 4) - 2;
            tailTurn = 90 * quarterTurns * tailProgress;
        }
        drawMovingSprite(tailSprites[tailRotation], tail, tailDirection, tailProgress, tailTurn, cellSize);
        drawMovingSprite(headSprites[rotation(headDirection)], head, headDirection, progress, 0, cellSize);
    }

    /**
     * Chooses a straight or corner sprite that connects the neighboring body cells.
     *
     * @param towardHead direction toward the head neighbor
     * @param towardTail direction toward the tail neighbor
     * @return the correctly oriented sprite
     */
    private Image bodySprite(Direction towardHead, Direction towardTail) {
        if (towardTail.isOpposite(towardHead)) {
            boolean horizontal = towardHead == Direction.RIGHT || towardHead == Direction.LEFT;
            return bodySprites[horizontal ? 3 : 0];
        }
        return turnSprites[cornerRotation(towardHead, towardTail)];
    }

    /**
     * Draws a body cell with edges trimmed where the moving head or tail overlaps it.
     *
     * @param sprite oriented body sprite
     * @param cell cell containing the sprite
     * @param tailEdge edge from which the tail is moving into the cell
     * @param tailTrim fraction to trim from the tail edge
     * @param headEdge edge toward which the head is moving
     * @param headTrim fraction to trim from the head edge
     * @param cellSize grid cell size in pixels
     */
    private void drawSegment(Image sprite, Point cell, Direction tailEdge, double tailTrim,
                             Direction headEdge, double headTrim, double cellSize) {
        if (tailTrim == 0 && headTrim == 0) {
            gc.drawImage(sprite, cell.x * cellSize, cell.y * cellSize, cellSize, cellSize);
            return;
        }
        double left = Math.max(tailEdge == Direction.LEFT ? tailTrim : 0, headEdge == Direction.LEFT ? headTrim : 0);
        double top = Math.max(tailEdge == Direction.UP ? tailTrim : 0, headEdge == Direction.UP ? headTrim : 0);
        double right = Math.max(tailEdge == Direction.RIGHT ? tailTrim : 0, headEdge == Direction.RIGHT ? headTrim : 0);
        double bottom = Math.max(tailEdge == Direction.DOWN ? tailTrim : 0, headEdge == Direction.DOWN ? headTrim : 0);
        double width = 1 - left - right;
        double height = 1 - top - bottom;
        if (width > 0 && height > 0) {
            gc.drawImage(sprite, left * sprite.getWidth(), top * sprite.getHeight(),
                    width * sprite.getWidth(), height * sprite.getHeight(),
                    (cell.x + left) * cellSize, (cell.y + top) * cellSize, width * cellSize, height * cellSize);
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
     * @return clockwise rotation in quarter-turns
     */
    private static int rotation(Direction direction) {
        return switch (direction) {
            case UP -> 0;
            case RIGHT -> 1;
            case DOWN -> 2;
            case LEFT -> 3;
        };
    }

    /**
     * Finds the corner sprite rotation that connects two orthogonal neighbors.
     *
     * @param first direction toward one neighbor
     * @param second direction toward the other neighbor
     * @return clockwise quarter-turns from the default down-and-left corner
     */
    private static int cornerRotation(Direction first, Direction second) {
        boolean reachesUp = first == Direction.UP || second == Direction.UP;
        boolean reachesLeft = first == Direction.LEFT || second == Direction.LEFT;
        if (reachesUp) {
            return reachesLeft ? 1 : 2;
        }
        return reachesLeft ? 0 : 3;
    }

    /**
     * Draws a sprite at a fractional cell position, copying it across a crossed edge.
     *
     * @param sprite oriented sprite to draw
     * @param cell starting board coordinates
     * @param direction direction in which to advance
     * @param progress fraction of a cell to advance
     * @param turn additional clockwise rotation as the tail enters a corner
     * @param cellSize width and height of a grid cell in pixels
     */
    private void drawMovingSprite(Image sprite, Point cell, Direction direction,
                                  double progress, double turn, double cellSize) {
        Point adjacent = direction.stepFrom(cell);
        double x = cell.x + (adjacent.x - cell.x) * progress;
        double y = cell.y + (adjacent.y - cell.y) * progress;
        drawSprite(sprite, x * cellSize, y * cellSize, cellSize, turn);

        if (x < 0 || x > game.getWidth() - 1) {
            double wrappedX = x < 0 ? x + game.getWidth() : x - game.getWidth();
            drawSprite(sprite, wrappedX * cellSize, y * cellSize, cellSize, turn);
        } else if (y < 0 || y > game.getHeight() - 1) {
            double wrappedY = y < 0 ? y + game.getHeight() : y - game.getHeight();
            drawSprite(sprite, x * cellSize, wrappedY * cellSize, cellSize, turn);
        }
    }

    /**
     * Draws a cached sprite and optionally turns it around the center of its cell.
     *
     * @param sprite cached sprite to draw
     * @param x left edge in pixels
     * @param y top edge in pixels
     * @param size grid cell size in pixels
     * @param turn additional clockwise rotation in degrees
     */
    private void drawSprite(Image sprite, double x, double y, double size, double turn) {
        if (turn == 0) {
            gc.drawImage(sprite, x, y, size, size);
            return;
        }
        double half = size / 2;
        gc.save();
        gc.translate(x + half, y + half);
        gc.rotate(turn);
        gc.drawImage(sprite, -half, -half, size, size);
        gc.restore();
    }

    /**
     * Loads a square sprite and caches its four cardinal orientations.
     *
     * @param filename sprite filename relative to the game assets directory
     * @return images in clockwise quarter-turn order
     */
    private static Image[] loadRotations(String filename) {
        Image[] rotations = new Image[4];
        rotations[0] = new Image("resources/views/res/" + filename);
        int size = (int) rotations[0].getWidth();
        for (int turn = 1; turn < rotations.length; turn++) {
            var previous = rotations[turn - 1].getPixelReader();
            WritableImage rotated = new WritableImage(size, size);
            var pixels = rotated.getPixelWriter();
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    pixels.setArgb(size - 1 - y, x, previous.getArgb(x, y));
                }
            }
            rotations[turn] = rotated;
        }
        return rotations;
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
