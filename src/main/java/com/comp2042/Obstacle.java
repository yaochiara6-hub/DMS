package com.comp2042;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Holds the occupied obstacle cells for one game board. */
public class Obstacle {
    /** Maximum total number of obstacle cells allowed during random placement. */
    private static final int MAX_OBSTACLES = 50;
    /** Current obstacle positions in board coordinates. */
    private final List<Point> obstacles = new ArrayList<>();
    /** Board width in cells. */
    private final int width;
    /** Board height in cells. */
    private final int height;
    /** Increases whenever an operation invalidates the drawn wall layout. */
    private long layoutRevision;

    /**
     * Creates an initially empty obstacle layout for the given board size.
     *
     * @param width board width in cells
     * @param height board height in cells
     */
    public Obstacle(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Adds random obstacles to free cells, up to the requested count and the placement cap.
     *
     * @param snake snake whose head and body must be avoided
     * @param coinPosition cell of the collected coin
     * @param amount requested number of new obstacles
     * @param random source of randomness for wall placement
     * @return actual number of obstacles added
     */
    int addRandomWalls(Snake snake, Point coinPosition, int amount, Random random) {
        int availableSlots = Math.max(0, MAX_OBSTACLES - obstacles.size());
        if (amount <= 0 || availableSlots == 0) {
            return 0;
        }

        List<Point> available = GridPositionPicker.availablePositions(
                width, height, snake.getHead(), snake.getBody(), obstacles, coinPosition);
        Collections.shuffle(available, random);
        int placementCount = Math.min(amount, Math.min(availableSlots, available.size()));
        if (placementCount > 0) {
            obstacles.addAll(available.subList(0, placementCount));
            layoutRevision++;
        }
        return placementCount;
    }

    /** {@return the number of blocked cells} */
    int getObstacleCount() {
        return obstacles.size();
    }

    /** {@return a snapshot with copied coordinates, in layout order} */
    public List<Point> getObstacles() {
        return obstacles.stream().map(Point::new).toList();
    }

    /** {@return the revision used to invalidate the drawn wall layer} */
    long getLayoutRevision() {
        return layoutRevision;
    }

    /**
     * Clears the current obstacles and restores the starting positions for a level.
     *
     * @param level level whose starting layout to restore
     */
    void reset(Level level) {
        obstacles.clear();
        obstacles.addAll(level.startingObstacles());
        layoutRevision++;
    }
}
