package com.comp2042;

import javafx.scene.image.Image;

import java.awt.*;
import java.util.List;
import java.util.Random;

/** A collectible in a free board cell that awards points and grows the snake. */
public class Coin {
    /** Chosen position in board coordinates. */
    private Point pos;
    /** Sprite for a normal coin. */
    private Image image = new Image("resources/views/res/redcoin.png");

    /**
     * Places a coin in a randomly selected cell clear of the snake and obstacles.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake whose head and body must be avoided
     * @param obstacle obstacle cells that must be avoided
     * @throws IllegalStateException if the board has no free cell
     */
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        List<Point> available = GridPositionPicker.availablePositions(
                x, y, snek.getHead(), snek.getBody(), obstacle.getObstacles(), null);
        if (available.isEmpty()) {
            throw new IllegalStateException("No free grid cell is available for a coin.");
        }
        pos = available.get(new Random().nextInt(available.size()));
    }

    /** {@return a copy of the coin's board coordinates} */
    public Point getPos() {
        return new Point(pos);
    }

    /** {@return the five points awarded for collecting a normal coin} */
    public int getPoints() {
        int points = 5;
        return points;
    }

    /** {@return the sprite used to draw this coin on the board} */
    public Image getImage() {
        return image;
    }
}
