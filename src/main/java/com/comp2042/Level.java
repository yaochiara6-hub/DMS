package com.comp2042;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/** Starting layout and win condition for a selectable game level. */
enum Level {
    CLASSIC("Classic", 0),
    MAZE("Maze", 10);

    private final String name;
    private final int fixedCoinGoal;

    Level(String name, int fixedCoinGoal) {
        this.name = name;
        this.fixedCoinGoal = fixedCoinGoal;
    }

    boolean hasFixedCoinGoal() {
        return fixedCoinGoal > 0;
    }

    int initialCoinGoal(int freeCells) {
        return hasFixedCoinGoal() ? fixedCoinGoal : freeCells;
    }

    String goalText() {
        return hasFixedCoinGoal() ? "Collect " + fixedCoinGoal + " coins" : "Fill the board";
    }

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

    private static void addVerticalWall(List<Point> walls, int x, int firstY, int lastY) {
        for (int y = firstY; y <= lastY; y++) {
            walls.add(new Point(x, y));
        }
    }

    @Override
    public String toString() {
        return name;
    }
}
