package com.comp2042;

import java.awt.Point;

/** One-cell movement along a board axis. */
enum Direction {
    /** Moves toward the top row. */
    UP(0, -1),
    /** Moves toward the bottom row. */
    DOWN(0, 1),
    /** Moves toward the leftmost column. */
    LEFT(-1, 0),
    /** Moves toward the rightmost column. */
    RIGHT(1, 0);

    /** Signed horizontal change in cells. */
    private final int dx;
    /** Signed vertical change in cells. */
    private final int dy;

    /**
     * Defines how a step changes the board coordinates.
     *
     * @param dx horizontal change in cells
     * @param dy vertical change in cells
     */
    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Calculates a new cell one step from the given cell.
     *
     * @param origin starting cell
     * @return the adjacent cell in this direction, before any wrapping
     */
    Point stepFrom(Point origin) {
        return new Point(origin.x + dx, origin.y + dy);
    }

    /**
     * Checks whether another direction moves along the same axis in reverse.
     *
     * @param other direction to compare, which may be {@code null}
     * @return whether the offsets are opposite
     */
    boolean isOpposite(Direction other) {
        return other != null && dx + other.dx == 0 && dy + other.dy == 0;
    }
}
