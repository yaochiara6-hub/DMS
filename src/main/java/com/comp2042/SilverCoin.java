package com.comp2042;

import javafx.scene.image.Image;

/** A Classic coin that adds random obstacles when collected. */
public class SilverCoin extends Coin {
    /** Sprite shown for this coin on the board. */
    private Image image = new Image("resources/views/res/silvercoin.png");

    /**
     * Places a silver coin in a randomly selected free cell.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake whose head and body must be avoided
     * @param obstacle obstacle cells that must be avoided
     * @throws IllegalStateException if the board has no free cell
     */
    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /** {@return the silver coin sprite used to draw this pickup} */
    public Image getImage() {
        return image;
    }

    /** {@return the five points awarded for collecting this coin} */
    public int getPoints() {
        int points = 5;
        return points;
    }
}
