package com.comp2042;

import java.awt.Point;
import java.util.Random;

/** Score and gameplay rules for each collectible, independent of its artwork. */
enum CoinEffect {
    /** Awards the gold coin's higher point value. */
    GOLD(15),
    /** Increases the movement rate until the next pickup. */
    RAINBOW(5) {
        @Override
        double apply(Game game, Snake snake, Obstacle obstacle, Point position, Random random) {
            return game.getSpeed() + RAINBOW_SPEED_BONUS;
        }
    },
    /** Allows wrapping until the next pickup. */
    BLUE(5) {
        @Override
        double apply(Game game, Snake snake, Obstacle obstacle, Point position, Random random) {
            snake.ignoreBorders(true);
            return game.getSpeed();
        }
    },
    /** Adds obstacles and adjusts the Classic coin target. */
    SILVER(5) {
        @Override
        double apply(Game game, Snake snake, Obstacle obstacle, Point position, Random random) {
            int randomRange = Math.max(1, game.getWidth() * game.getHeight() / 20);
            int added = obstacle.addRandomWalls(snake, position, random.nextInt(randomRange) + 3, random);
            game.decMaxScore(added);
            return game.getSpeed();
        }
    },
    /** Awards standard points without an additional effect. */
    NORMAL(5);

    /** Additional steps per second awarded by a rainbow pickup. */
    static final double RAINBOW_SPEED_BONUS = 5;

    /** Score points granted by the pickup. */
    private final int points;

    /**
     * Sets the score for a collectible type.
     * @param points score points awarded when collected
     */
    CoinEffect(int points) {
        this.points = points;
    }

    /** {@return score points awarded by the pickup} */
    int points() {
        return points;
    }

    /**
     * Replaces any temporary effect, applies the current effect, and records its points.
     * @param game round rules and score
     * @param snake snake that collected the coin
     * @param obstacle board obstacles
     * @param position collected coin's grid position
     * @param random source for random wall placement
     * @return movement rate until the next pickup
     */
    double collect(Game game, Snake snake, Obstacle obstacle, Point position, Random random) {
        snake.ignoreBorders(false);
        double rate = apply(game, snake, obstacle, position, random);
        game.addPoints(points);
        return rate;
    }

    /**
     * Applies this coin's extra effect after the previous pickup has expired.
     * @param game round rules and score
     * @param snake snake that collected the coin
     * @param obstacle board obstacles
     * @param position collected coin's grid position
     * @param random source for random wall placement
     * @return movement rate for this effect, or the base rate for an ordinary pickup
     */
    double apply(Game game, Snake snake, Obstacle obstacle, Point position, Random random) {
        return game.getSpeed();
    }
}
