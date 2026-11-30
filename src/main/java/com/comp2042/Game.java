package com.comp2042;

import javafx.scene.paint.Color;

public class Game {
    private static final int STANDARD_BOARD_SIZE = 20;

    private Color color = Color.web("feffe4");
    private int width;
    private int height;
    private int coinsCollected;
    private int coinGoal;
    private final Level level;
    private final int initialCoinGoal;
    private double multiplier;
    private int scorePoints;
    private double speed;
    private boolean powerUp;
    private boolean noBorder;

    public Game(int x, int y, boolean powerUp, char difficulty) {
        this(x, y, powerUp, difficulty, Level.CLASSIC);
    }

    Game(Level level) {
        this(STANDARD_BOARD_SIZE, STANDARD_BOARD_SIZE, true, 'N', level);
    }

    private Game(int x, int y, boolean powerUp, char difficulty, Level level) {
        if (difficulty == 'E') {
            speed = 8.5;
            noBorder = true;
        } else if (difficulty == 'N') {
            speed = 8.5;
            noBorder = false;
        } else if (difficulty == 'H') {
            speed = 13;
            noBorder = false;
        }
        this.powerUp = powerUp;
        width = x;
        height = y;
        this.level = level;
        initialCoinGoal = level.initialCoinGoal(x * y - 2);
        coinGoal = initialCoinGoal;
        if (height > 50) {
            multiplier = 10;
        } else {
            multiplier = 20;
        }
    }

    public boolean gameWon() {
        return coinsCollected >= coinGoal;
    }

    public void incScore() {
        coinsCollected++;
    }

    public void decMaxScore(int num) {
        if (!level.hasFixedCoinGoal()) {
            coinGoal -= num;
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void resetScore() {
        coinsCollected = 0;
        scorePoints = 0;
        coinGoal = initialCoinGoal;
    }

    Level getLevel() {
        return level;
    }

    int getCoinsCollected() {
        return coinsCollected;
    }

    int getCoinGoal() {
        return coinGoal;
    }

    public Color getColor() {
        return color;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void addPoints(int n) {
        scorePoints += n;
    }

    public int getScorePoints() {
        return scorePoints;
    }

    public boolean isPowerUp() {
        return powerUp;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isNoBorder() {
        return noBorder;
    }
}
