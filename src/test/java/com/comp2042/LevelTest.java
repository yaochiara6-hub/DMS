package com.comp2042;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelTest {
    @Test
    void mazeWinsAtTenCoinsRegardlessOfPoints() {
        Game game = new Game(Level.MAZE);

        assertEquals(10, game.getCoinGoal());
        game.addPoints(100);
        for (int i = 0; i < 9; i++) {
            game.incScore();
        }
        assertEquals(9, game.getCoinsCollected());
        assertFalse(game.gameWon());

        game.incScore();
        assertEquals(10, game.getCoinsCollected());
        assertTrue(game.gameWon());

        game.resetScore();
        assertEquals(Level.MAZE, game.getLevel());
        assertEquals(10, game.getCoinGoal());
        assertEquals(0, game.getCoinsCollected());
        assertEquals(0, game.getScorePoints());
        assertFalse(game.gameWon());
    }

    @Test
    void classicResetRestoresTheOriginalCoinGoal() {
        Game game = new Game(Level.CLASSIC);
        int originalGoal = game.getCoinGoal();

        assertEquals(20 * 20 - 2, originalGoal);
        game.decMaxScore(4);
        game.incScore();
        assertEquals(originalGoal - 4, game.getCoinGoal());

        game.resetScore();
        assertEquals(originalGoal, game.getCoinGoal());
        assertEquals(0, game.getCoinsCollected());
    }

    @Test
    void obstacleResetRestoresTheSelectedLevelsStartingLayout() {
        Obstacle obstacles = new Obstacle(20, 20);
        List<Point> mazeLayout = Level.MAZE.startingObstacles();

        assertFalse(mazeLayout.isEmpty());
        obstacles.reset(Level.MAZE);
        assertEquals(mazeLayout, obstacles.getObstacles());

        obstacles.reset(Level.CLASSIC);
        assertTrue(obstacles.getObstacles().isEmpty());

        obstacles.reset(Level.MAZE);
        assertEquals(mazeLayout, obstacles.getObstacles());
    }

    @Test
    void mazeLeavesAllOpenCellsConnectedToTheStartingPosition() {
        List<Point> layout = Level.MAZE.startingObstacles();
        Set<Point> walls = new HashSet<>(layout);
        Point start = new Point(10, 10);
        assertEquals(layout.size(), walls.size());
        assertTrue(walls.stream().allMatch(LevelTest::isOnBoard));
        assertFalse(walls.contains(start));
        assertFalse(walls.contains(new Point(11, 10)));
        assertFalse(walls.contains(new Point(9, 10)));

        Set<Point> reachable = new HashSet<>();
        ArrayDeque<Point> remaining = new ArrayDeque<>();
        reachable.add(start);
        remaining.add(start);
        while (!remaining.isEmpty()) {
            Point cell = remaining.remove();
            for (Point neighbor : adjacentCells(cell)) {
                if (isOnBoard(neighbor) && !walls.contains(neighbor) && reachable.add(neighbor)) {
                    remaining.add(neighbor);
                }
            }
        }
        assertEquals(20 * 20 - walls.size(), reachable.size());
    }

    private static boolean isOnBoard(Point point) {
        return point.x >= 0 && point.x < 20 && point.y >= 0 && point.y < 20;
    }

    private static List<Point> adjacentCells(Point cell) {
        return List.of(new Point(cell.x - 1, cell.y), new Point(cell.x + 1, cell.y),
                new Point(cell.x, cell.y - 1), new Point(cell.x, cell.y + 1));
    }
}
