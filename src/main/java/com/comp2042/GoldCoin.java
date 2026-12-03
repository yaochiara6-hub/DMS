package com.comp2042;

/** A coin that awards fifteen points when collected. */
public class GoldCoin extends Coin {
    /**
     * Places a gold coin in a randomly selected free cell.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake whose head and body must be avoided
     * @param obstacle obstacle cells that must be avoided
     * @throws IllegalStateException if the board has no free cell
     */
    public GoldCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, CoinSprites.GOLD);
    }

    /** {@return the fifteen points awarded for collecting this coin} */
    public int getPoints() {
        int points = 15;
        return points;
    }
}
