package com.comp2042;

import javafx.scene.image.Image;

import java.awt.Point;
import java.util.List;
import java.util.Random;

/** A collectible in a free board cell that awards points and grows the snake. */
public class Coin {
    /** Chosen position in board coordinates. */
    private final Point pos;
    /** Shared sprite for this coin's color. */
    private final Image image;
    /** Gameplay rule applied when the snake collects this coin. */
    private final CoinEffect effect;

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
        this(x, y, snek, obstacle, CoinSprites.RED, CoinEffect.NORMAL);
    }

    /**
     * Places a coin with the given sprite and effect in a randomly selected free cell.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake whose head and body must be avoided
     * @param obstacle obstacle cells that must be avoided
     * @param image shared sprite for the coin's color
     * @param effect rule applied when this coin is collected
     * @throws IllegalStateException if the board has no free cell
     */
    Coin(int x, int y, Snake snek, Obstacle obstacle, Image image, CoinEffect effect) {
        List<Point> available = GridPositionPicker.availablePositions(
                x, y, snek.getHead(), snek.getBody(), obstacle.getObstacles(), null);
        if (available.isEmpty()) {
            throw new IllegalStateException("No free grid cell is available for a coin.");
        }
        pos = available.get(new Random().nextInt(available.size()));
        this.image = image;
        this.effect = effect;
    }

    /** {@return a copy of the coin's board coordinates} */
    public Point getPos() {
        return new Point(pos);
    }

    /** {@return the score points awarded for collecting this coin} */
    public int getPoints() {
        return effect.points();
    }

    /**
     * Applies this pickup's rule to the active round.
     * @param game round rules and score
     * @param snake snake that collected the coin
     * @param obstacle board obstacles
     * @param random source for any random part of the effect
     * @return movement rate until the next pickup
     */
    double collect(Game game, Snake snake, Obstacle obstacle, Random random) {
        return effect.collect(game, snake, obstacle, pos, random);
    }

    /** {@return the sprite used to draw this coin on the board} */
    public Image getImage() {
        return image;
    }
}
