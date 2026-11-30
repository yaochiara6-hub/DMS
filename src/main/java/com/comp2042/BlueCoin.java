package com.comp2042;

import javafx.scene.image.Image;

/** A coin that lets the snake wrap across board edges until the next pickup. */
public class BlueCoin extends Coin {
    /** Sprite shown for this coin on the board. */
    private Image image = new Image("resources/views/res/bluecoin.png");

    /**
     * Places a blue coin in a randomly selected free cell.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake whose head and body must be avoided
     * @param obstacle obstacle cells that must be avoided
     * @throws IllegalStateException if the board has no free cell
     */
    public BlueCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /** {@return the five points awarded for collecting this coin} */
    public int getPoints() {
        int points = 5;
        return points;
    }

    /** {@return the blue coin sprite used to draw this pickup} */
    public Image getImage() {
        return image;
    }
}
