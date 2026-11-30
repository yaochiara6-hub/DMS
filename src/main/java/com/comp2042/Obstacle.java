package com.comp2042;

import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Holds the occupied obstacle cells for one game board. */
public class Obstacle {
    /** Maximum total number of obstacle cells allowed during random placement. */
    private static final int MAX_OBSTACLES = 50;
    /** Fill color used to render each obstacle cell. */
    private Color color = Color.BLACK;
    /** Current obstacle positions in board coordinates. */
    private ArrayList<Point> obstacles = new ArrayList<>();
    /** Board width in cells. */
    private int x;
    /** Board height in cells. */
    private int y;

    /**
     * Creates an initially empty obstacle layout for the given board size.
     *
     * @param x board width in cells
     * @param y board height in cells
     */
    public Obstacle(int x, int y) {
       this.x = x;
       this.y = y;
    }

    /**
     * Adds random obstacles to free cells, up to the requested count and the placement cap.
     *
     * @param snek snake whose head and body must be avoided
     * @param coin coin whose cell must be avoided
     * @param amount requested number of new obstacles
     */
    public void newObstacles(Snake snek, Coin coin, int amount) {
        int availableSlots = Math.max(0, MAX_OBSTACLES - obstacles.size());
        if (amount <= 0 || availableSlots == 0) {
            return;
        }

        List<Point> available = GridPositionPicker.availablePositions(
                x, y, snek.getHead(), snek.getBody(), obstacles, coin.getPos());
        Collections.shuffle(available, new Random());
        int placementCount = Math.min(amount, Math.min(availableSlots, available.size()));
        obstacles.addAll(available.subList(0, placementCount));
    }

    /** {@return the fill color for obstacle cells} */
    public Color getColor() {
        return color;
    }

    /** {@return the mutable list backing the current obstacle layout} */
    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    /**
     * Clears the current obstacles and restores the starting positions for a level.
     *
     * @param level level whose starting layout to restore
     */
    void reset(Level level) {
        obstacles.clear();
        obstacles.addAll(level.startingObstacles());
    }
}
