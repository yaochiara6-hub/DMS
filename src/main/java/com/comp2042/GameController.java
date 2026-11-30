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

public class GameController {
    enum PowerUpKind { GOLD, RAINBOW, BLUE, SILVER, NORMAL }

    private Snake snek;
    private Coin coin;
    private final GameView gameView;
    private final Game game;
    private final Stage stage;
    private String coinSoundPath = "resources/views/res/coinSound.wav";
    private final Obstacle obstacle;

    private KeyCode direction = KeyCode.LEFT;
    private boolean keyPressed = false;

    private int legacyScoreMultiplier = 2;

    private void calculateBonusScore() {
        int bonus = game.getScorePoints() * legacyScoreMultiplier;
        System.out.println("Bonus score: " + bonus);
    }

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

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> advanceRound()));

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

    static boolean isValidDirection(KeyCode current, KeyCode next) {
        if (next == null || !next.isArrowKey()) {
            return false;
        }
        return !((current == KeyCode.LEFT && next == KeyCode.RIGHT)
                || (current == KeyCode.RIGHT && next == KeyCode.LEFT)
                || (current == KeyCode.UP && next == KeyCode.DOWN)
                || (current == KeyCode.DOWN && next == KeyCode.UP));
    }

    void stopAnimation() {
        animation.stop();
    }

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
