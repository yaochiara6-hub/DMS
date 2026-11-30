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

public class GameView {

    public Canvas gridCanvas;
    public GraphicsContext gc;

    public Label gameOverLabel;
    public Label gameWonLabel;
    private Label scoreLabel;
    private VBox hud;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;

    private final Game game;
    private final double boardWidth;
    private final double boardHeight;
    private double fullScale = 1;
    private boolean fullsize = false;
    private final int[][] turnArray;

    public GameView(Game game) {
        this.game = game;
        boardWidth = game.getWidth() * game.getMultiplier();
        boardHeight = game.getHeight() * game.getMultiplier();
        turnArray = new int[game.getWidth()][game.getHeight()];
    }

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

    VBox getHud() {
        return hud;
    }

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

    private void drawHead(Snake snek) {
        snek.getImageViewHead().setRotate(snek.getSnakeDir());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = snek.getImageViewHead().snapshot(params, null);
        Point head = snek.getHead();
        double cellSize = game.getMultiplier() * fullScale;
        gc.drawImage(rotatedImage, head.x * cellSize, head.y * cellSize, cellSize, cellSize);
    }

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

    void clearTurns() {
        for (int[] column : turnArray) {
            Arrays.fill(column, 0);
        }
    }

    public void gameOver(Snake snek) {
        if (snek.getDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
        } else if (!snek.getDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverVis = false;
        }
    }

    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

    public void updateScoreLabel() {
        String score = "Score: " + game.getScorePoints();
        if (game.getLevel().hasFixedCoinGoal()) {
            score += "    Coins: " + game.getCoinsCollected() + "/" + game.getCoinGoal();
        }
        scoreLabel.setText(score);
    }

}
