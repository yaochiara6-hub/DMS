package com.comp2042;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.List;

/** Tracks a snake's board positions, direction, growth, and collisions independently of the renderer. */
public class Snake {
    /** Board width in cells. */
    private final int width;
    /** Board height in cells. */
    private final int height;
    /** Whether the level permits crossing a board edge without a power-up. */
    private final boolean wrapAtEdges;
    /** Body cells from the oldest tail segment to the segment nearest the head. */
    private final ArrayDeque<Point> body = new ArrayDeque<>();
    /** Head position after the last successful step. */
    private Point head;
    /** Direction of the last successful step, used to orient the head sprite. */
    private Direction direction = Direction.LEFT;
    /** Whether a collision has ended the round for this snake. */
    private boolean dead;
    /** Whether a temporary effect permits wrapping across the board edge. */
    private boolean ignoreBorders;

    /**
     * Places the head near the center and the first tail segment one cell to its right.
     *
     * @param width board width in cells
     * @param height board height in cells
     * @param wrapAtEdges whether the level allows wrapping by default
     * @throws IllegalArgumentException if the board cannot fit the starting snake
     */
    public Snake(int width, int height, boolean wrapAtEdges) {
        if (width < 2 || height < 1) {
            throw new IllegalArgumentException("The board must fit a two-cell starting snake.");
        }
        this.width = width;
        this.height = height;
        this.wrapAtEdges = wrapAtEdges;
        head = new Point(Math.min(width / 2, width - 2), height / 2);
        body.addLast(new Point(head.x + 1, head.y));
    }

    /**
     * Attempts one move. Wrapping determines the actual landing cell before obstacles and
     * body collisions are checked. A normal move releases the tail cell, while collecting
     * a coin retains it. Rejected moves keep the last valid head and body positions.
     *
     * @param nextDirection direction for this step
     * @param coinPosition the collectible cell, or {@code null} when the board has no coin
     * @param walls occupied obstacle cells for this step
     * @return whether a successful move collected the coin
     */
    boolean move(Direction nextDirection, Point coinPosition, List<Point> walls) {
        Point destination = previewDestination(nextDirection, coinPosition, walls);
        if (destination == null) {
            dead = true;
            return false;
        }

        boolean collectsCoin = destination.equals(coinPosition);
        if (!collectsCoin) {
            body.removeFirst();
        }
        body.addLast(head);
        head = destination;
        direction = nextDirection;
        return collectsCoin;
    }

    /**
     * Calculates the same legal destination as a move without changing the snake.
     * The view uses this to draw between steps.
     *
     * @param nextDirection direction for this step
     * @param coinPosition the collectible cell, or {@code null} when no coin is present
     * @param walls occupied obstacle cells for this step
     * @return the landing cell, or {@code null} when the move would collide
     */
    Point previewDestination(Direction nextDirection, Point coinPosition, List<Point> walls) {
        if (dead) {
            return null;
        }

        Point destination = nextDirection.stepFrom(head);
        if (!containsCell(destination)) {
            if (!wrapAtEdges && !ignoreBorders) {
                return null;
            }
            destination.setLocation(Math.floorMod(destination.x, width), Math.floorMod(destination.y, height));
        }

        if (walls.contains(destination) || hitsBody(destination, destination.equals(coinPosition))) {
            return null;
        }
        return destination;
    }

    /**
     * Checks whether a cell lies within both board axes.
     *
     * @param cell cell to check
     * @return whether the cell lies inside the board
     */
    private boolean containsCell(Point cell) {
        return cell.x >= 0 && cell.x < width && cell.y >= 0 && cell.y < height;
    }

    /**
     * Checks the body segments that would remain after this move.
     *
     * @param destination proposed landing cell
     * @param grows whether the move would retain the tail to grow the snake
     * @return whether an occupied body cell blocks the move
     */
    private boolean hitsBody(Point destination, boolean grows) {
        var segments = body.iterator();
        if (!grows) {
            segments.next();
        }
        while (segments.hasNext()) {
            if (segments.next().equals(destination)) {
                return true;
            }
        }
        return false;
    }

    /** {@return the number of occupied cells, including the head} */
    int occupiedCellCount() {
        return body.size() + 1;
    }

    /** {@return copied body positions in tail-to-head order} */
    public List<Point> getBody() {
        return body.stream().map(Point::new).toList();
    }

    /** {@return a copy of the current head position} */
    public Point getHead() {
        return new Point(head);
    }

    /** {@return the current direction of the head} */
    Direction getDirection() {
        return direction;
    }

    /** {@return whether the snake collided and can no longer move} */
    public boolean getDead() {
        return dead;
    }

    /**
     * Sets whether a coin effect permits crossing a board edge.
     *
     * @param active whether the wrapping effect is active
     */
    public void ignoreBorders(boolean active) {
        ignoreBorders = active;
    }
}
