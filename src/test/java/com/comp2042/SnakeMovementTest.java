package com.comp2042;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SnakeMovementTest {
    private static final List<Point> NO_WALLS = List.of();

    @Test
    void ordinaryMovementReleasesTheTailAndCoinCollectionRetainsIt() {
        Snake snake = new Snake(6, 6, false);

        assertFalse(snake.move(Direction.LEFT, new Point(1, 3), NO_WALLS));
        assertEquals(new Point(2, 3), snake.getHead());
        assertEquals(List.of(new Point(3, 3)), snake.getBody());

        assertTrue(snake.move(Direction.LEFT, new Point(1, 3), NO_WALLS));
        assertEquals(new Point(1, 3), snake.getHead());
        assertEquals(List.of(new Point(3, 3), new Point(2, 3)), snake.getBody());
        assertFalse(snake.getDead());
    }

    @Test
    void hittingTheOuterWallLeavesTheSnakeInItsLastValidPosition() {
        Snake snake = new Snake(6, 6, false);
        travel(snake, Direction.LEFT, 3, NO_WALLS);
        List<Point> body = snake.getBody();

        assertFalse(snake.move(Direction.LEFT, null, NO_WALLS));
        assertTrue(snake.getDead());
        assertEquals(new Point(0, 3), snake.getHead());
        assertEquals(body, snake.getBody());

        assertFalse(snake.move(Direction.UP, null, NO_WALLS));
        assertEquals(Direction.LEFT, snake.getDirection());
        assertEquals(new Point(0, 3), snake.getHead());
    }

    @Test
    void hittingAMazeWallStopsBeforeEnteringItsCell() {
        Snake snake = new Snake(20, 20, false);
        List<Point> walls = Level.MAZE.startingObstacles();
        travel(snake, Direction.UP, 4, walls);
        assertTrue(walls.contains(new Point(10, 5)));

        assertFalse(snake.move(Direction.UP, null, walls));
        assertTrue(snake.getDead());
        assertEquals(new Point(10, 6), snake.getHead());
        assertEquals(List.of(new Point(10, 7)), snake.getBody());
    }

    @Test
    void aWrappingLevelCrossesTheHorizontalEdge() {
        Snake snake = new Snake(6, 6, true);
        travel(snake, Direction.LEFT, 4, NO_WALLS);

        assertFalse(snake.getDead());
        assertEquals(new Point(5, 3), snake.getHead());
        assertEquals(List.of(new Point(0, 3)), snake.getBody());
    }

    @Test
    void temporaryWrappingCrossesTheVerticalEdgeUntilItIsCleared() {
        Snake snake = new Snake(6, 6, false);
        snake.ignoreBorders(true);
        travel(snake, Direction.UP, 4, NO_WALLS);
        assertEquals(new Point(3, 5), snake.getHead());
        assertFalse(snake.getDead());

        snake.ignoreBorders(false);
        travel(snake, Direction.UP, 5, NO_WALLS);
        assertFalse(snake.move(Direction.UP, null, NO_WALLS));
        assertTrue(snake.getDead());
        assertEquals(new Point(3, 0), snake.getHead());
    }

    @Test
    void anObstacleOnTheWrappedDestinationBlocksTheMove() {
        Snake snake = new Snake(6, 6, true);
        List<Point> walls = List.of(new Point(5, 3));
        travel(snake, Direction.LEFT, 3, walls);

        assertFalse(snake.move(Direction.LEFT, null, walls));
        assertTrue(snake.getDead());
        assertEquals(new Point(0, 3), snake.getHead());
        assertEquals(List.of(new Point(1, 3)), snake.getBody());
    }

    @Test
    void previewShowsTheWrappedLandingCellWithoutMovingOrGrowingTheSnake() {
        Snake snake = new Snake(6, 6, true);
        travel(snake, Direction.LEFT, 3, NO_WALLS);
        Point coin = new Point(5, 3);

        assertEquals(coin, snake.previewDestination(Direction.LEFT, coin, NO_WALLS));
        assertEquals(new Point(0, 3), snake.getHead());
        assertEquals(List.of(new Point(1, 3)), snake.getBody());
        assertFalse(snake.getDead());

        assertTrue(snake.move(Direction.LEFT, coin, NO_WALLS));
        assertEquals(coin, snake.getHead());
        assertEquals(2, snake.getBody().size());
    }

    @Test
    void previewDoesNotEndTheRoundWhenTheDestinationIsBlocked() {
        Snake snake = new Snake(6, 6, true);
        travel(snake, Direction.LEFT, 3, NO_WALLS);
        List<Point> walls = List.of(new Point(5, 3));

        assertNull(snake.previewDestination(Direction.LEFT, null, walls));
        assertFalse(snake.getDead());
        assertEquals(new Point(0, 3), snake.getHead());

        assertFalse(snake.move(Direction.LEFT, null, walls));
        assertTrue(snake.getDead());
        assertEquals(new Point(0, 3), snake.getHead());
    }

    @Test
    void aStepIntoABodySegmentThatWillRemainIsACollision() {
        Snake snake = turnAfterTwoPickups();
        assertTrue(snake.move(Direction.RIGHT, new Point(3, 4), NO_WALLS));
        List<Point> body = snake.getBody();

        assertFalse(snake.move(Direction.UP, null, NO_WALLS));
        assertTrue(snake.getDead());
        assertEquals(new Point(3, 4), snake.getHead());
        assertEquals(body, snake.getBody());
    }

    @Test
    void aNormalMoveCanEnterTheTailCellAsItLeaves() {
        Snake snake = turnAfterTwoPickups();
        assertFalse(snake.move(Direction.RIGHT, null, NO_WALLS));
        assertEquals(new Point(3, 3), snake.getBody().getFirst());

        assertFalse(snake.move(Direction.UP, null, NO_WALLS));
        assertFalse(snake.getDead());
        assertEquals(new Point(3, 3), snake.getHead());
        assertEquals(List.of(new Point(2, 3), new Point(2, 4), new Point(3, 4)), snake.getBody());
    }

    @Test
    void aGrowingMoveCannotUseATailCellThatWouldBeRetained() {
        Snake snake = turnAfterTwoPickups();
        assertFalse(snake.move(Direction.RIGHT, null, NO_WALLS));

        assertFalse(snake.move(Direction.UP, new Point(3, 3), NO_WALLS));
        assertTrue(snake.getDead());
        assertEquals(new Point(3, 4), snake.getHead());
    }

    @Test
    void changingTheReturnedPointsDoesNotChangeTheBoardState() {
        Snake snake = new Snake(6, 6, false);
        snake.getHead().setLocation(0, 0);
        snake.getBody().getFirst().setLocation(0, 0);

        assertEquals(new Point(3, 3), snake.getHead());
        assertEquals(List.of(new Point(4, 3)), snake.getBody());
    }

    private static Snake turnAfterTwoPickups() {
        Snake snake = new Snake(6, 6, false);
        assertTrue(snake.move(Direction.LEFT, new Point(2, 3), NO_WALLS));
        assertTrue(snake.move(Direction.DOWN, new Point(2, 4), NO_WALLS));
        return snake;
    }

    private static void travel(Snake snake, Direction direction, int steps, List<Point> walls) {
        for (int step = 0; step < steps; step++) {
            assertFalse(snake.move(direction, null, walls));
            assertFalse(snake.getDead());
        }
    }
}
