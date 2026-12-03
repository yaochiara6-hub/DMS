package com.comp2042;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Finds unoccupied cells on the game's rectangular grid. */
final class GridPositionPicker {
    /** Prevents instantiation of this utility class. */
    private GridPositionPicker() {
    }

    /**
     * Lists the unoccupied cells of a rectangular board in row order.
     *
     * @param width number of columns in the board
     * @param height number of rows in the board
     * @param head the snake's head position, or {@code null} if absent
     * @param body positions occupied by the snake's body
     * @param obstacles positions occupied by obstacles
     * @param coin an existing coin position to exclude, or {@code null} if absent
     * @return the free cells, or an empty list if the board has no free cells or a nonpositive dimension
     */
    static List<Point> availablePositions(int width, int height, Point head,
                                          List<Point> body, List<Point> obstacles, Point coin) {
        List<Point> available = new ArrayList<>();
        if (width <= 0 || height <= 0) {
            return available;
        }

        Set<Point> occupied = new HashSet<>(body);
        occupied.addAll(obstacles);
        occupied.add(head);
        occupied.add(coin);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Point candidate = new Point(x, y);
                if (!occupied.contains(candidate)) {
                    available.add(candidate);
                }
            }
        }
        return available;
    }
}
