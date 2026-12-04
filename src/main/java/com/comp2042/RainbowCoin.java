package com.comp2042;

/** A coin that increases the movement rate until the next pickup. */
public class RainbowCoin extends Coin {
    /**
     * Places a rainbow coin in a randomly selected free cell.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake whose head and body must be avoided
     * @param obstacle obstacle cells that must be avoided
     * @throws IllegalStateException if the board has no free cell
     */
    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, CoinSprites.RAINBOW, CoinEffect.RAINBOW);
    }

    /** {@return the increase in movement rate, in steps per second} */
    public double getSpeedBonus() {
        return CoinEffect.RAINBOW_SPEED_BONUS;
    }
}
