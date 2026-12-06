package com.comp2042;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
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
     * Adds random obstacles to free cells while keeping the board connected from the snake's head.
     * The requested count and the placement cap are upper limits.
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

        Point head = snake.getHead();
        List<Point> available = GridPositionPicker.availablePositions(
                width, height, head, snake.getBody(), obstacles, coinPosition);
        if (available.isEmpty()) {
            return 0;
        }
        Collections.shuffle(available, random);

        boolean[] blocked = new boolean[width * height];
        for (Point wall : obstacles) {
            blocked[cellIndex(wall)] = true;
        }
        // Only walls are permanent. The body still rules out placement through the free-cell scan.
        int[] queue = new int[blocked.length];
        boolean[] visited = new boolean[blocked.length];
        int start = cellIndex(head);
        int openCells = blocked.length - obstacles.size();
        int limit = Math.min(amount, availableSlots);
        int added = 0;
        for (Point candidate : available) {
            int index = cellIndex(candidate);
            blocked[index] = true;
            if (countReachableCells(start, blocked, queue, visited) == openCells - 1) {
                obstacles.add(candidate);
                openCells--;
                added++;
                if (added == limit) {
                    break;
                }
            } else {
                blocked[index] = false;
            }
        }
        if (added > 0) {
            layoutRevision++;
        }
        return added;
    }

    /**
     * Counts the open cells connected by ordinary moves within the board.
     * @param start index of the snake's head
     * @param blocked obstacle flags in row-major order
     * @param queue reusable breadth-first search queue
     * @param visited reusable flags for cells added to the queue
     * @return count including the starting cell
     */
    private int countReachableCells(int start, boolean[] blocked, int[] queue, boolean[] visited) {
        Arrays.fill(visited, false);
        queue[0] = start;
        visited[start] = true;
        int size = 1;
        for (int next = 0; next < size; next++) {
            int cell = queue[next];
            int column = cell % width;
            if (column > 0) {
                size = enqueue(cell - 1, blocked, queue, visited, size);
            }
            if (column < width - 1) {
                size = enqueue(cell + 1, blocked, queue, visited, size);
            }
            if (cell >= width) {
                size = enqueue(cell - width, blocked, queue, visited, size);
            }
            if (cell < blocked.length - width) {
                size = enqueue(cell + width, blocked, queue, visited, size);
            }
        }
        return size;
    }

    /**
     * Queues an unseen open neighbor.
     * @param neighbor index of the neighboring cell
     * @param blocked obstacle flags
     * @param queue cells found so far
     * @param visited flags for cells added to the queue
     * @param size current number of cells in the queue
     * @return updated queue size
     */
    private static int enqueue(int neighbor, boolean[] blocked, int[] queue, boolean[] visited, int size) {
        if (blocked[neighbor] || visited[neighbor]) {
            return size;
        }
        visited[neighbor] = true;
        queue[size] = neighbor;
        return size + 1;
    }

    /**
     * Finds the row-major index of a board position.
     * @param cell board position
     * @return index in a flat board array
     */
    private int cellIndex(Point cell) {
        return cell.y * width + cell.x;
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
