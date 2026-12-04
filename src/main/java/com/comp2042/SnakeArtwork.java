package com.comp2042;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

import java.awt.Point;
import java.util.Arrays;
import java.util.List;

/** Draws a continuous, cell-scaled snake on the board canvas. */
final class SnakeArtwork {
    /** Largest distance from the head center to its silhouette along either axis. */
    private static final double HEAD_EXTENT = 0.53;

    /** Deep green used for the head rim and facial markings. */
    private static final Color INK = Color.web("#095340");
    /** Golden iris and crown marking. */
    private static final Color GOLD = Color.web("#F6C96B");
    /** Forest-green shield at the top of the head. */
    private static final Color CROWN = Color.web("#17644E");
    /** Dark pupil color. */
    private static final Color PUPIL = Color.web("#102C28");
    /** Shading painted into the head's local coordinate system. */
    private static final LinearGradient HEAD_COLOR = new LinearGradient(-0.37, -0.39, 0.38, 0.40,
            false, CycleMethod.NO_CYCLE, new Stop(0, Color.web("#C2E593")),
            new Stop(0.43, Color.web("#5FBF81")), new Stop(1, Color.web("#207057")));

    /** Board width in cells. */
    private final int width;
    /** Board height in cells. */
    private final int height;
    /** Selected appearance for the current round or preview. */
    private final Appearance.SnakeStyle style;
    /** Texture mapper used only by the Jade artwork. */
    private final SnakeSkin skin;
    /** Reusable horizontal coordinates of the unwrapped centerline. */
    private double[] x = new double[16];
    /** Reusable vertical coordinates of the unwrapped centerline. */
    private double[] y = new double[16];

    /**
     * Creates artwork sized to wrap across the board edges.
     *
     * @param width board width in cells
     * @param height board height in cells
     */
    SnakeArtwork(int width, int height) {
        this(width, height, Appearance.SnakeStyle.JADE);
    }

    /**
     * Creates the renderer for the selected skin.
     * @param width horizontal wrap period in cells
     * @param height vertical wrap period in cells
     * @param style selected snake artwork
     */
    SnakeArtwork(int width, int height, Appearance.SnakeStyle style) {
        this.width = width;
        this.height = height;
        this.style = style;
        skin = style == Appearance.SnakeStyle.JADE ? new SnakeSkin(width, height) : null;
    }

    /**
     * Draws the current pose or advances both ends by a fraction of a cell.
     *
     * @param context board canvas drawing context
     * @param snake snake at its last committed position
     * @param nextDirection facing direction of the next legal step, when animating
     * @param progress fraction of that step to draw
     * @param grows whether this step keeps the tail in place
     * @param cellSize width and height of a board cell in pixels
     */
    void draw(GraphicsContext context, Snake snake, Direction nextDirection, double progress,
              boolean grows, double cellSize) {
        progress = Math.min(progress, 1);
        Point head = snake.getHead();
        Direction direction = snake.getDirection();
        Direction facing = progress > 0 ? nextDirection : direction;
        Point ahead = facing.stepFrom(head);
        double tailTravel = grows ? 0 : progress;
        int headIndex = buildCenterline(snake.getBody(), head, direction, ahead, progress, tailTravel);

        if (skin != null) {
            skin.draw(context, x, y, headIndex, cellSize);
        }
        context.save();
        context.scale(cellSize, cellSize);
        if (skin == null) {
            drawFlatBody(context, headIndex);
        }
        double angle = Math.toDegrees(Math.atan2(ahead.y - head.y, ahead.x - head.x));
        drawHead(context, x[headIndex], y[headIndex], angle);
        context.restore();
    }

    /**
     * Connects adjacent cell centers by the shortest wrapped steps and advances the endpoints.
     *
     * @param body current body cells from tail to neck
     * @param head current head cell
     * @param direction direction of the last committed step
     * @param ahead next cell before wrapping
     * @param progress amount to advance the head in cells
     * @param tailTravel amount to advance the tail in cells
     * @return index of the final point in the visible centerline
     */
    private int buildCenterline(List<Point> body, Point head, Direction direction, Point ahead,
                                double progress, double tailTravel) {
        int neck = body.size() - 1;
        int headIndex = neck + 1;
        if (headIndex + 2 > x.length) {
            int capacity = Math.max(headIndex + 2, x.length * 2);
            x = Arrays.copyOf(x, capacity);
            y = Arrays.copyOf(y, capacity);
        }

        Point previous = body.get(0);
        x[0] = previous.x + 0.5;
        y[0] = previous.y + 0.5;
        for (int index = 1; index <= neck; index++) {
            Point cell = body.get(index);
            x[index] = x[index - 1] + wrappedDelta(cell.x - previous.x, width);
            y[index] = y[index - 1] + wrappedDelta(cell.y - previous.y, height);
            previous = cell;
        }

        Point lastStep = direction.stepFrom(previous);
        x[headIndex] = x[neck] + lastStep.x - previous.x;
        y[headIndex] = y[neck] + lastStep.y - previous.y;
        if (progress > 0) {
            x[headIndex + 1] = x[headIndex] + (ahead.x - head.x) * progress;
            y[headIndex + 1] = y[headIndex] + (ahead.y - head.y) * progress;
            headIndex++;
        }

        x[0] = interpolate(x[0], x[1], tailTravel);
        y[0] = interpolate(y[0], y[1], tailTravel);
        return headIndex;
    }

    /**
     * Draws the head at each visible wrapped position.
     *
     * @param context drawing context scaled to grid cells
     * @param centerX horizontal center of the head
     * @param centerY vertical center of the head
     * @param angle clockwise angle of the head from right in degrees
     */
    private void drawHead(GraphicsContext context, double centerX, double centerY, double angle) {
        for (int column = firstCopy(centerX + HEAD_EXTENT, width); column <= lastCopy(centerX - HEAD_EXTENT, width); column++) {
            for (int row = firstCopy(centerY + HEAD_EXTENT, height); row <= lastCopy(centerY - HEAD_EXTENT, height); row++) {
                context.save();
                context.translate(centerX + column * width, centerY + row * height);
                context.rotate(angle);
                switch (style) {
                    case JADE -> paintFace(context);
                    case PIXEL -> FlatSnakeArtwork.pixelFace(context);
                    case CORAL -> FlatSnakeArtwork.coralFace(context);
                }
                context.restore();
            }
        }
    }

    /**
     * Paints visible board copies using the same continuous coordinates as the textured skin.
     * @param context drawing context in grid units
     * @param last index of the visible head
     */
    private void drawFlatBody(GraphicsContext context, int last) {
        double minX = x[0], maxX = x[0], minY = y[0], maxY = y[0];
        for (int i = 1; i <= last; i++) {
            minX = Math.min(minX, x[i]);
            maxX = Math.max(maxX, x[i]);
            minY = Math.min(minY, y[i]);
            maxY = Math.max(maxY, y[i]);
        }
        for (int col = firstCopy(maxX + HEAD_EXTENT, width); col <= lastCopy(minX - HEAD_EXTENT, width); col++) {
            for (int row = firstCopy(maxY + HEAD_EXTENT, height); row <= lastCopy(minY - HEAD_EXTENT, height); row++) {
                context.save();
                context.translate((double) col * width, (double) row * height);
                FlatSnakeArtwork.body(context, x, y, last, style);
                context.restore();
            }
        }
    }

    /**
     * Paints the head silhouette and facial details facing right in local coordinates.
     *
     * @param context drawing context centered and rotated onto the head
     */
    private static void paintFace(GraphicsContext context) {
        context.beginPath();
        context.moveTo(-0.43, 0);
        context.bezierCurveTo(-0.44, -0.30, -0.24, -0.46, -0.05, -0.39);
        context.bezierCurveTo(0.16, -0.35, 0.44, -0.22, 0.49, -0.11);
        context.quadraticCurveTo(0.53, 0, 0.49, 0.11);
        context.bezierCurveTo(0.44, 0.22, 0.16, 0.35, -0.05, 0.39);
        context.bezierCurveTo(-0.24, 0.46, -0.44, 0.30, -0.43, 0);
        context.closePath();
        context.setFill(HEAD_COLOR);
        context.fill();
        context.setStroke(INK);
        context.setLineWidth(0.043);
        context.stroke();

        context.beginPath();
        context.moveTo(-0.36, 0);
        context.lineTo(-0.19, -0.15);
        context.quadraticCurveTo(0.01, -0.12, 0.23, 0);
        context.quadraticCurveTo(0.01, 0.12, -0.19, 0.15);
        context.closePath();
        context.setFill(CROWN);
        context.fill();
        context.setLineWidth(0.035);
        context.setStroke(GOLD);
        context.stroke();

        context.setFill(INK);
        fillDisk(context, 0.389, -0.063, 0.025);
        fillDisk(context, 0.389, 0.063, 0.025);
        paintEye(context, -0.205);
        paintEye(context, 0.205);
    }

    /**
     * Paints an eye and shifts the pupil toward the snout.
     *
     * @param context drawing context in the head's local coordinate system
     * @param centerY vertical center of the eye in cells
     */
    private static void paintEye(GraphicsContext context, double centerY) {
        context.setFill(INK);
        fillDisk(context, 0.105, centerY, 0.128);
        context.setFill(GOLD);
        fillDisk(context, 0.105, centerY, 0.106);
        context.setFill(PUPIL);
        context.fillOval(0.091, centerY - 0.084, 0.047, 0.168);
        context.setFill(Color.WHITE);
        fillDisk(context, 0.142, centerY - 0.045, 0.021);
    }

    /**
     * Fills a circle specified by its center and radius.
     *
     * @param context drawing context with the desired color selected
     * @param centerX horizontal center
     * @param centerY vertical center
     * @param radius distance from the center to the edge
     */
    private static void fillDisk(GraphicsContext context, double centerX, double centerY, double radius) {
        context.fillOval(centerX - radius, centerY - radius, 2 * radius, 2 * radius);
    }

    /**
     * Calculates the signed shortest step between adjacent cells along one axis.
     *
     * @param delta difference between the cells' board coordinates
     * @param period board dimension along this axis
     * @return signed distance along the unwrapped centerline
     */
    private static int wrappedDelta(int delta, int period) {
        return Math.abs(delta) <= 1 ? delta : delta - Integer.signum(delta) * period;
    }

    /**
     * Locates a point partway between two coordinates.
     *
     * @param start initial coordinate
     * @param end final coordinate
     * @param fraction proportion of the distance to travel
     * @return interpolated coordinate
     */
    private static double interpolate(double start, double end, double fraction) {
        return start + (end - start) * fraction;
    }

    /**
     * Finds the first wrapped copy that reaches the low edge of an axis.
     *
     * @param max highest coordinate of the unwrapped shape
     * @param period board dimension along the axis
     * @return lowest visible wrap index
     */
    private static int firstCopy(double max, int period) {
        return (int) Math.ceil(-max / period);
    }

    /**
     * Finds the last wrapped copy that reaches the high edge of an axis.
     *
     * @param min lowest coordinate of the unwrapped shape
     * @param period board dimension along the axis
     * @return highest visible wrap index
     */
    private static int lastCopy(double min, int period) {
        return (int) Math.floor((period - min) / period);
    }
}
