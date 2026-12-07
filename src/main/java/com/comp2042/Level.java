package com.comp2042;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/** Starting layout and win condition for a selectable game level. */
enum Level {
    /** The original game, starting without walls and with a goal to fill the board. */
    CLASSIC("Classic", 0, 0),
    /** A survival mode played on a fixed maze. */
    MAZE("Maze", 0, 0),
    /** A route-planning challenge with five coins and a finite move budget. */
    SPRINT_MAZE("Sprint Maze", 5, 120);

    /** Name shown in the main menu and during play. */
    private final String name;
    /** Fixed number of coins needed to win, or zero when the level has no fixed target. */
    private final int fixedCoinGoal;
    /** Maximum successful steps in a round, or zero for unlimited movement. */
    private final int moveLimit;

    /**
     * Defines the display name, win target and move budget for a level.
     *
     * @param name label shown to the player
     * @param fixedCoinGoal coins required to win, or zero when the level has no fixed target
     * @param moveLimit maximum successful steps, or zero for unlimited movement
     */
    Level(String name, int fixedCoinGoal, int moveLimit) {
        this.name = name;
        this.fixedCoinGoal = fixedCoinGoal;
        this.moveLimit = moveLimit;
    }

    /** {@return whether a coin target ends the round} */
    boolean hasCoinGoal() {
        return this != MAZE;
    }

    /** {@return whether the level uses a fixed target and displays pickup progress} */
    boolean hasFixedCoinGoal() {
        return fixedCoinGoal > 0;
    }

    /** {@return whether this level has a finite move budget} */
    boolean hasMoveLimit() {
        return moveLimit > 0;
    }

    /** {@return the starting move budget, or zero for unlimited movement} */
    int moveLimit() {
        return moveLimit;
    }

    /**
     * Determines the win target before the round begins.
     *
     * @param freeCells starting board capacity after placing the snake
     * @return the board capacity for Classic, the fixed target for Sprint Maze, or zero for Maze
     */
    int initialCoinGoal(int freeCells) {
        return this == CLASSIC ? freeCells : fixedCoinGoal;
    }

    /** {@return the objective shown in the game display} */
    String goalText() {
        return switch (this) {
            case CLASSIC -> "Fill the board";
            case MAZE -> "Survive";
            case SPRINT_MAZE -> "Collect " + fixedCoinGoal + " coins";
        };
    }

    /**
     * Builds the starting walls to use on a new or restarted round.
     *
     * @return the cells blocked at the start of this level
     */
    List<Point> startingObstacles() {
        return switch (this) {
            case CLASSIC -> List.of();
            case MAZE -> mazeWalls();
            case SPRINT_MAZE -> sprintWalls();
        };
    }

    /** {@return the original Maze layout} */
    private static List<Point> mazeWalls() {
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

    /** {@return the staggered bars that shape routes in Sprint Maze} */
    private static List<Point> sprintWalls() {
        List<Point> walls = new ArrayList<>();
        addHorizontalWall(walls, 5, 3, 13);
        addHorizontalWall(walls, 14, 6, 16);
        addVerticalWall(walls, 4, 8, 12);
        addVerticalWall(walls, 15, 7, 11);
        return walls;
    }

    /**
     * Adds consecutive cells in one row to the wall layout.
     * @param walls list to append the wall cells to
     * @param y row occupied by the wall
     * @param firstX first column occupied by the wall, inclusive
     * @param lastX last column occupied by the wall, inclusive
     */
    private static void addHorizontalWall(List<Point> walls, int y, int firstX, int lastX) {
        for (int x = firstX; x <= lastX; x++) {
            walls.add(new Point(x, y));
        }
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
