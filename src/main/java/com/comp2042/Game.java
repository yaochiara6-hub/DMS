package com.comp2042;

/** Holds the rules, score, and progress for a round of Snake. */
public class Game {
    /** Width and height of the standard board, in cells. */
    private static final int STANDARD_BOARD_SIZE = 20;

    /** Number of columns in the playing field. */
    private int width;
    /** Number of rows in the playing field. */
    private int height;
    /** Number of coins picked up in the current round, regardless of their point values. */
    private int coinsCollected;
    /** Number of coins currently required to win the round, or zero in Maze. */
    private int coinGoal;
    /** Level selected when the round was created. */
    private final Level level;
    /** Coin target restored when the round restarts. */
    private final int initialCoinGoal;
    /** Successful steps left in the current move-limited round. */
    private int movesRemaining;
    /** Pixel size of each grid cell before full-screen scaling. */
    private double multiplier;
    /** Sum of the point values awarded for collected coins. */
    private int scorePoints;
    /** Base movement rate in cells per second. */
    private double speed;
    /** Whether the coin generator can spawn power-up coins. */
    private boolean powerUp;
    /** Whether the difficulty setting allows the snake to wrap around the board edges. */
    private boolean noBorder;

    /**
     * Creates a Classic game with custom board and difficulty settings.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param powerUp whether power-up coins can spawn
     * @param difficulty {@code 'E'} for Easy, {@code 'N'} for Normal, or {@code 'H'} for Hard
     */
    public Game(int x, int y, boolean powerUp, char difficulty) {
        this(x, y, powerUp, difficulty, Level.CLASSIC);
    }

    /**
     * Creates a game on the standard board with Normal difficulty and power-up coins enabled.
     *
     * @param level the level selected in the main menu
     */
    Game(Level level) {
        this(STANDARD_BOARD_SIZE, STANDARD_BOARD_SIZE, true, 'N', level);
    }

    /**
     * Configures the board and initializes the coin target for the selected level.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param powerUp whether power-up coins can spawn
     * @param difficulty code that controls the base movement rate and border behavior
     * @param level the source of the win condition
     */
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
        movesRemaining = level.moveLimit();
        if (height > 50) {
            multiplier = 10;
        } else {
            multiplier = 20;
        }
    }

    /**
     * Checks progress against the current coin target.
     *
     * @return whether the count of collected coins has reached the win target
     */
    public boolean gameWon() {
        return level.hasCoinGoal() && coinsCollected >= coinGoal;
    }

    /** Records one collected coin. */
    public void incScore() {
        coinsCollected++;
    }

    /**
     * Counts the cells occupied by new obstacles toward Classic's board-filling goal.
     *
     * @param num number of cells newly occupied by obstacles
     */
    public void decMaxScore(int num) {
        if (level == Level.CLASSIC) {
            coinGoal -= num;
        }
    }

    /** {@return the width of the playing field in cells} */
    public int getWidth() {
        return width;
    }

    /** {@return the height of the playing field in cells} */
    public int getHeight() {
        return height;
    }

    /** Clears round progress and restores the original coin target and move budget. */
    public void resetScore() {
        coinsCollected = 0;
        scorePoints = 0;
        coinGoal = initialCoinGoal;
        movesRemaining = level.moveLimit();
    }

    /** Counts one successful step toward the move limit, if any moves remain. */
    void recordMove() {
        if (movesRemaining > 0) {
            movesRemaining--;
        }
    }

    /** {@return the number of remaining moves, or zero for an unlimited level} */
    int getMovesRemaining() {
        return movesRemaining;
    }

    /** {@return whether the last allowed move was used without reaching the coin goal} */
    boolean movesExhausted() {
        return level.hasMoveLimit() && movesRemaining == 0 && !gameWon();
    }

    /** {@return the level associated with the current round} */
    Level getLevel() {
        return level;
    }

    /** {@return the number of coins collected this round, regardless of their point values} */
    int getCoinsCollected() {
        return coinsCollected;
    }

    /** {@return the current number of coins required to win, or zero in Maze} */
    int getCoinGoal() {
        return coinGoal;
    }

    /** {@return the pixel size of a grid cell before full-screen scaling} */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Updates the points shown on the scoreboard.
     *
     * @param n number of points awarded by the collected coin
     */
    public void addPoints(int n) {
        scorePoints += n;
    }

    /** {@return the total points earned in the current round} */
    public int getScorePoints() {
        return scorePoints;
    }

    /** {@return whether the coin generator can spawn power-up coins} */
    public boolean isPowerUp() {
        return powerUp;
    }

    /** {@return the base movement rate in cells per second} */
    public double getSpeed() {
        return speed;
    }

    /** {@return whether the difficulty permits wrapping around the board edges} */
    public boolean isNoBorder() {
        return noBorder;
    }
}
