package com.comp2042;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoinEffectTest {
    @Test
    void normalAndGoldCoinsAddTheirOwnPointsAtTheBaseSpeed() {
        Game game = new Game(Level.CLASSIC);
        Snake snake = new Snake(20, 20, false);
        Obstacle obstacle = new Obstacle(20, 20);
        Random random = new Random(1);

        assertEquals(game.getSpeed(), CoinEffect.NORMAL.collect(game, snake, obstacle, snake.getHead(), random));
        assertEquals(5, game.getScorePoints());
        assertEquals(game.getSpeed(), CoinEffect.GOLD.collect(game, snake, obstacle, snake.getHead(), random));
        assertEquals(20, game.getScorePoints());
        assertEquals(0, obstacle.getObstacleCount());
    }

    @Test
    void rainbowAddsFiveStepsPerSecondUntilTheNextPickup() {
        Game game = new Game(Level.CLASSIC);
        Snake snake = new Snake(20, 20, false);
        Obstacle obstacle = new Obstacle(20, 20);
        Random random = new Random(2);

        assertEquals(game.getSpeed() + 5, CoinEffect.RAINBOW.collect(game, snake, obstacle, snake.getHead(), random));
        assertEquals(5, game.getScorePoints());
        assertEquals(game.getSpeed(), CoinEffect.NORMAL.collect(game, snake, obstacle, snake.getHead(), random));
        assertEquals(10, game.getScorePoints());
    }

    @Test
    void blueAllowsARealWrappedMoveUntilTheNextPickup() {
        Game game = new Game(4, 3, true, 'N');
        Snake snake = new Snake(4, 3, false);
        Obstacle obstacle = new Obstacle(4, 3);
        Random random = new Random(3);
        Point firstCoin = Direction.LEFT.stepFrom(snake.getHead());

        assertTrue(snake.move(Direction.LEFT, firstCoin, List.of()));
        assertEquals(game.getSpeed(), CoinEffect.BLUE.collect(game, snake, obstacle, firstCoin, random));
        assertEquals(5, game.getScorePoints());
        snake.move(Direction.LEFT, null, List.of());
        assertEquals(new Point(0, 1), snake.getHead());
        snake.move(Direction.LEFT, null, List.of());
        assertEquals(new Point(3, 1), snake.getHead());
        assertFalse(snake.getDead());

        Point secondCoin = Direction.LEFT.stepFrom(snake.getHead());
        assertTrue(snake.move(Direction.LEFT, secondCoin, List.of()));
        CoinEffect.NORMAL.collect(game, snake, obstacle, secondCoin, random);
        snake.move(Direction.LEFT, null, List.of());
        snake.move(Direction.LEFT, null, List.of());
        assertEquals(new Point(0, 1), snake.getHead());
        assertNull(snake.previewDestination(Direction.LEFT, null, List.of()));
    }

    @Test
    void aNewPickupPreservesWrappingFromTheDifficultySetting() {
        Game game = new Game(4, 3, true, 'E');
        Snake snake = new Snake(4, 3, game.isNoBorder());
        Obstacle obstacle = new Obstacle(4, 3);
        Random random = new Random(4);

        CoinEffect.BLUE.collect(game, snake, obstacle, snake.getHead(), random);
        CoinEffect.NORMAL.collect(game, snake, obstacle, snake.getHead(), random);
        snake.move(Direction.LEFT, null, List.of());
        snake.move(Direction.LEFT, null, List.of());
        assertEquals(new Point(3, 1), snake.previewDestination(Direction.LEFT, null, List.of()));
    }

    @Test
    void silverCreatesUniqueWallsAwayFromTheSnakeAndLowersTheClassicGoal() {
        Game game = new Game(Level.CLASSIC);
        Snake snake = new Snake(20, 20, false);
        Obstacle obstacle = new Obstacle(20, 20);
        Point coin = Direction.LEFT.stepFrom(snake.getHead());
        assertTrue(snake.move(Direction.LEFT, coin, List.of()));
        int initialGoal = game.getCoinGoal();
        int expectedWalls = new Random(42).nextInt(20) + 3;

        assertEquals(game.getSpeed(), CoinEffect.SILVER.collect(game, snake, obstacle, coin, new Random(42)));

        List<Point> walls = obstacle.getObstacles();
        assertEquals(expectedWalls, walls.size());
        assertEquals(walls.size(), new HashSet<>(walls).size());
        assertTrue(walls.stream().allMatch(point -> point.x >= 0 && point.x < 20 && point.y >= 0 && point.y < 20));
        assertFalse(walls.contains(coin));
        assertTrue(snake.getBody().stream().noneMatch(walls::contains));
        assertEquals(initialGoal - expectedWalls, game.getCoinGoal());
        assertEquals(5, game.getScorePoints());
    }

    @Test
    void silverPickupKeepsEveryOpenCellReachableFromTheHead() {
        Game game = new Game(Level.CLASSIC);
        Snake snake = new Snake(20, 20, false);
        Obstacle obstacle = new Obstacle(20, 20);
        Point coin = Direction.LEFT.stepFrom(snake.getHead());
        assertTrue(snake.move(Direction.LEFT, coin, List.of()));

        // In 1.4.3 this seed puts four walls around the open cell at (18, 16).
        CoinEffect.SILVER.collect(game, snake, obstacle, coin, new Random(256));

        var walls = new HashSet<>(obstacle.getObstacles());
        assertFalse(walls.isEmpty());
        var reachable = new HashSet<Point>();
        var pending = new ArrayDeque<Point>();
        Point head = snake.getHead();
        reachable.add(head);
        pending.add(head);
        while (!pending.isEmpty()) {
            Point cell = pending.remove();
            for (Direction direction : Direction.values()) {
                Point next = direction.stepFrom(cell);
                if (next.x >= 0 && next.x < game.getWidth() && next.y >= 0 && next.y < game.getHeight()
                        && !walls.contains(next) && reachable.add(next)) {
                    pending.add(next);
                }
            }
        }
        assertEquals(game.getWidth() * game.getHeight() - walls.size(), reachable.size());
    }

    @Test
    void silverCountsOnlyNewWallsWhenTheBoardIsNearlyFull() {
        Game game = new Game(3, 2, true, 'N');
        Snake snake = new Snake(3, 2, false);
        Obstacle obstacle = new Obstacle(3, 2);
        Random random = new Random(6);
        Point coin = Direction.LEFT.stepFrom(snake.getHead());
        assertTrue(snake.move(Direction.LEFT, coin, List.of()));
        int previousWalls = obstacle.addRandomWalls(snake, coin, 2, random);
        game.decMaxScore(previousWalls);
        int previousGoal = game.getCoinGoal();
        List<Point> previousLayout = obstacle.getObstacles();

        CoinEffect.SILVER.collect(game, snake, obstacle, coin, random);

        assertEquals(previousWalls + 1, obstacle.getObstacleCount());
        assertTrue(obstacle.getObstacles().containsAll(previousLayout));
        assertEquals(previousGoal - 1, game.getCoinGoal());
    }
}
