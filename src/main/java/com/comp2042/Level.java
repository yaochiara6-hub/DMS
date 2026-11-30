package com.comp2042;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/** Starting layout and win condition for a selectable game level. */
enum Level {
    /** The original game, starting without walls and with a goal to fill the board. */
    CLASSIC("Classic", 0),
    /** A fixed maze with a goal to collect ten coins. */
    MAZE("Maze", 10);

    /** Name shown in the main menu and during play. */
    private final String name;
    /** Fixed number of coins needed to win, or zero for a target based on available cells. */
    private final int fixedCoinGoal;

    /**
     * Defines the display name and win target for a level.
     *
     * @param name label shown to the player
     * @param fixedCoinGoal coins required to win, or zero to use the available cell count
     */
    Level(String name, int fixedCoinGoal) {
        this.name = name;
        this.fixedCoinGoal = fixedCoinGoal;
    }

    /** {@return whether the win target is independent of the number of available cells} */
    boolean hasFixedCoinGoal() {
        return fixedCoinGoal > 0;
    }

    /**
     * Determines the win target before the round begins.
     *
     * @param freeCells starting board capacity after placing the snake
     * @return the fixed target for Maze or the starting capacity for Classic
     */
    int initialCoinGoal(int freeCells) {
        return hasFixedCoinGoal() ? fixedCoinGoal : freeCells;
    }

    /** {@return the win condition as text for the game display} */
    String goalText() {
        return hasFixedCoinGoal() ? "Collect " + fixedCoinGoal + " coins" : "Fill the board";
    }

    /**
     * Builds the starting walls to use on a new or restarted round.
     *
     * @return an empty list for Classic or the fixed wall positions for Maze
     */
    List<Point> startingObstacles() {
        if (this == CLASSIC) {
            return List.of();
        }
        List<Point> walls = new ArrayList<>();
        addVerticalWall(walls, 5, 3, 8);
        addVerticalWall(walls, 5, 11, 16);
        addVerticalWall(walls, 14, 3, 7);
        addVerticalWall(walls, 14, 10, 16);
        for (int x = 8; x <= 11; x++) {
            walls.add(new Point(x, 5));
            walls.add(new Point(x, 14));
        }
        return walls;
    }

    /**
     * Adds consecutive cells in one column to the wall layout.
     *
     * @param walls list to append the wall cells to
     * @param x column occupied by the wall
     * @param firstY first row occupied by the wall, inclusive
     * @param lastY last row occupied by the wall, inclusive
     */
    private static void addVerticalWall(List<Point> walls, int x, int firstY, int lastY) {
        for (int y = firstY; y <= lastY; y++) {
            walls.add(new Point(x, y));
        }
    }

    /** {@return the name shown to the player for this level} */
    @Override
    public String toString() {
        return name;
    }
}
