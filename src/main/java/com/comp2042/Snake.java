package com.comp2042;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;

/** Tracks the snake's position, growth, collisions, and sprites for one round. */
public class Snake {
    /** Configured color for the head. */
    private Color headColor = Color.web("2eb872");
    /** Configured color for the body. */
    private Color bodyColor = Color.web("a3de83");
    /** Whether a collision has ended the snake's movement. */
    private boolean dead = false;
    /** Current head position in board coordinates. */
    private final Point head = new Point();
    /** Body cells in order from the tail to the segment closest to the head. */
    private final ArrayList<Point> body = new ArrayList<>();
    /** Board width in cells. */
    private final int gx;
    /** Board height in cells. */
    private final int gy;
    /** Whether the active power-up permits wrapping across board edges. */
    private boolean ignoreBorders = false;
    /** Whether the level permits wrapping without a power-up. */
    private boolean noBorder;
    /** Current obstacle layout used for collision checks. */
    private Obstacle obstacle;
    /** Source sprite for the head. */
    private Image imgInputHead = new Image("resources/views/res/snakehead.png");
    /** View used to rotate the head sprite before drawing. */
    private ImageView imageHead = new ImageView(imgInputHead);
    /** Source sprite for a straight body segment. */
    private Image imgInputBody = new Image("resources/views/res/snakebody.png");
    /** View used to rotate the straight body sprite before drawing. */
    private ImageView imageBody = new ImageView(imgInputBody);
    /** Source sprite for a corner segment. */
    private Image imgInputTurn = new Image("resources/views/res/snaketurnleft.png");
    /** View used to rotate the corner sprite before drawing. */
    private ImageView imageTurn = new ImageView(imgInputTurn);
    /** Source sprite for the tail. */
    private Image imgInputTail = new Image("resources/views/res/snaketail.png");
    /** View used to rotate the tail sprite before drawing. */
    private ImageView imageTail = new ImageView(imgInputTail);
    /** Head sprite rotation in degrees, measured clockwise from up. */
    private int snakeDir = 270;

    /**
     * Starts the snake at the center of the board, with one body segment to its right.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param noBorder whether crossing an edge wraps to the opposite edge
     * @param obstacle obstacle layout used for collisions
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

    /**
     * Attempts one step and adds the former head position to the body.
     * Hitting a blocking edge or obstacle marks the snake dead and restores its head position.
     * Once the body has more than four segments, moving into the body except its oldest cell
     * also marks it dead.
     *
     * @param dir one of {@code 'U'}, {@code 'D'}, {@code 'L'}, or {@code 'R'}
     */
    public void move(char dir) {
        body.add(new Point(head));
        switch (dir) {
            case 'U':
                snakeDir = 0;
                head.translate(0, -1);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(0, 1);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(head.getX(), gy - 1);
                }
                break;

            case 'D':
                snakeDir = 180;
                head.translate(0, 1);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(0, -1);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(head.getX(), 0);
                }
                break;

            case 'L':
                snakeDir = 270;
                head.translate(-1, 0);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(1, 0);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(gx - 1, head.getY());
                }
                break;

            case 'R':
                snakeDir = 90;
                head.translate(1, 0);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(-1, 0);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(0, head.getY());
                }
                break;
        }

        if (body.size() > 4 && hitSelf() && !body.get(0).equals(head)) {
            dead = true;
        }
    }

    /**
     * Finds the sprite rotation for a straight body segment from its position relative to the
     * preceding segment.
     *
     * @param bodyCount index in the body list, counting from the tail at zero
     * @return {@code 270} degrees for horizontal alignment, otherwise {@code 0}
     */
    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

    /**
     * Checks whether the head reached the coin after a move. Removes the oldest body segment
     * when no coin was collected, keeping the snake's length unchanged.
     *
     * @param coin coin currently on the board
     * @return whether the head occupies the coin's cell
     */
    public boolean ateCoin(Coin coin) {
        if (!head.equals(coin.getPos())) {
            body.remove(0);
        }
        return head.equals(coin.getPos());
    }

    /** {@return whether the current head position lies outside the board} */
    private boolean borderControl() {
        return head.getX() < 0 || head.getY() < 0 || head.getX() >= gx || head.getY() >= gy;
    }

    /** {@return whether the head shares a cell with any body segment, including the tail} */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /** {@return a new list of the current body points in tail to head order} */
    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    /** {@return a copy of the current head position in board coordinates} */
    public Point getHead() {
        return new Point(head);
    }

    /** {@return the configured head color} */
    public Color getHeadColor() {
        return headColor;
    }

    /** {@return the configured body color} */
    public Color getBodyColor() {
        return bodyColor;
    }

    /** {@return whether a collision has marked the snake dead} */
    public boolean getDead() {
        return dead;
    }

    /**
     * Sets whether a power-up permits wrapping across an edge of the board.
     *
     * @param ign whether the border power-up is active
     */
    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    /** {@return the sprite view used to rotate and draw the head} */
    public ImageView getImageViewHead() {
        return imageHead;
    }

    /** {@return the sprite view used to rotate and draw a straight body segment} */
    public ImageView getImageViewBody() {
        return imageBody;
    }

    /** {@return the sprite view used to rotate and draw a corner segment} */
    public ImageView getImageViewTurn() {
        return imageTurn;
    }

    /** {@return the head sprite rotation in degrees clockwise from up} */
    public int getSnakeDir() {
        return snakeDir;
    }

    /** {@return the sprite view used to rotate and draw the tail} */
    public ImageView getImageViewTail() {
        return imageTail;
    }
}
