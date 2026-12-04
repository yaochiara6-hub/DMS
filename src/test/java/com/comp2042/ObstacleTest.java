package com.comp2042;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObstacleTest {
    @Test
    void returnedLayoutCannotMutateBoardOrTrackSubsequentChanges() {
        Obstacle obstacle = new Obstacle(20, 20);
        obstacle.reset(Level.MAZE);
        List<Point> original = Level.MAZE.startingObstacles();
        List<Point> snapshot = obstacle.getObstacles();

        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        snapshot.getFirst().translate(1, 1);
        assertEquals(original, obstacle.getObstacles());

        obstacle.reset(Level.CLASSIC);
        assertEquals(original.size(), snapshot.size());
        assertTrue(obstacle.getObstacles().isEmpty());
    }

    @Test
    void placementStopsAtTheCapAndInvalidatesLayoutOnlyWhenWallsChange() {
        Obstacle obstacle = new Obstacle(20, 20);
        Snake snake = new Snake(20, 20, false);
        Point coin = new Point(7, 8);
        Random random = new Random(12);
        long emptyRevision = obstacle.getLayoutRevision();

        assertEquals(0, obstacle.addRandomWalls(snake, coin, 0, random));
        assertEquals(emptyRevision, obstacle.getLayoutRevision());
        assertEquals(48, obstacle.addRandomWalls(snake, coin, 48, random));
        long firstRevision = obstacle.getLayoutRevision();
        assertTrue(firstRevision > emptyRevision);

        assertEquals(2, obstacle.addRandomWalls(snake, coin, 5, random));
        long cappedRevision = obstacle.getLayoutRevision();
        assertTrue(cappedRevision > firstRevision);
        assertEquals(0, obstacle.addRandomWalls(snake, coin, 1, random));
        assertEquals(cappedRevision, obstacle.getLayoutRevision());

        List<Point> walls = obstacle.getObstacles();
        assertEquals(50, obstacle.getObstacleCount());
        assertEquals(walls.size(), new HashSet<>(walls).size());
        assertTrue(walls.stream().allMatch(p -> p.x >= 0 && p.x < 20 && p.y >= 0 && p.y < 20));
        assertFalse(walls.contains(coin));
        assertFalse(walls.contains(snake.getHead()));
        assertTrue(snake.getBody().stream().noneMatch(walls::contains));

        obstacle.reset(Level.CLASSIC);
        assertTrue(obstacle.getLayoutRevision() > cappedRevision);
        assertEquals(0, obstacle.getObstacleCount());
    }
}
