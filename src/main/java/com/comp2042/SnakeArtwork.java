package com.comp2042;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.awt.Point;
import java.util.Arrays;
import java.util.List;

/** Draws a continuous, cell-scaled snake on the board canvas. */
final class SnakeArtwork {
    /** Radius of the body in cells. */
    private static final double BODY_RADIUS = 0.30;
    /** Radius of the rounded tip of the tail in cells. */
    private static final double TIP_RADIUS = 0.065;
    /** Distance along the centerline over which the tail reaches full width. */
    private static final double TAPER_LENGTH = 0.76;
    /** Small overlap between the tail fill and the full-width body stroke. */
    private static final double TAPER_OVERLAP = 0.06;
    /** Control point distance as a fraction of the radius for a circular quarter arc. */
    private static final double QUARTER_ARC = 0.55228475;
    /** Largest distance from the head center to its silhouette along either axis. */
    private static final double HEAD_EXTENT = 0.53;

    /** Emerald color shared by the body stroke and tapered tail. */
    private static final Color BODY = Color.web("#25BA80");
    /** Soft sheen traced along the center of the body. */
    private static final Color SHEEN = Color.web("#62E6A7");
    /** Deep green used for the head rim and facial markings. */
    private static final Color INK = Color.web("#095340");
    /** Pale green of the eyes. */
    private static final Color EYE = Color.web("#E7FFD6");
    /** Dark pupil color. */
    private static final Color PUPIL = Color.web("#102C28");
    /** Shading painted into the head's local coordinate system. */
    private static final LinearGradient HEAD_COLOR = new LinearGradient(-0.37, -0.39, 0.38, 0.40,
            false, CycleMethod.NO_CYCLE, new Stop(0, Color.web("#9CF6A9")),
            new Stop(0.54, Color.web("#38D797")), new Stop(1, Color.web("#1B9E71")));

    /** Board width in cells. */
    private final int width;
    /** Board height in cells. */
    private final int height;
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
        this.width = width;
        this.height = height;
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

        double firstLength = 1 - tailTravel;
        int joinIndex = firstLength >= TAPER_LENGTH ? 1 : 2;
        double fraction = joinIndex == 1 ? TAPER_LENGTH / firstLength
                : (TAPER_LENGTH - firstLength) / segmentLength(2);
        double joinX = interpolate(x[joinIndex - 1], x[joinIndex], fraction);
        double joinY = interpolate(y[joinIndex - 1], y[joinIndex], fraction);

        context.save();
        context.scale(cellSize, cellSize);
        drawTail(context, firstLength);
        drawBody(context, joinIndex, headIndex, joinX, joinY);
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
     * Fills the taper along the first one or two legs of the centerline.
     *
     * @param context drawing context scaled to grid cells
     * @param firstLength length of the tail's first leg in cells
     */
    private void drawTail(GraphicsContext context, double firstLength) {
        double taperEnd = TAPER_LENGTH + TAPER_OVERLAP;
        double tailX = x[0];
        double tailY = y[0];
        double firstDistance = Math.min(firstLength, taperEnd);
        double cornerX = firstDistance == firstLength ? x[1] : interpolate(tailX, x[1], firstDistance / firstLength);
        double cornerY = firstDistance == firstLength ? y[1] : interpolate(tailY, y[1], firstDistance / firstLength);
        double cornerRadius = TIP_RADIUS + (BODY_RADIUS - TIP_RADIUS) * Math.min(firstDistance / TAPER_LENGTH, 1);
        double remaining = taperEnd - firstDistance;
        double endX = cornerX;
        double endY = cornerY;
        if (remaining > 0) {
            double fraction = remaining / segmentLength(2);
            endX = interpolate(cornerX, x[2], fraction);
            endY = interpolate(cornerY, y[2], fraction);
        }

        double minX = Math.min(Math.min(tailX, cornerX), endX) - BODY_RADIUS;
        double maxX = Math.max(Math.max(tailX, cornerX), endX) + BODY_RADIUS;
        double minY = Math.min(Math.min(tailY, cornerY), endY) - BODY_RADIUS;
        double maxY = Math.max(Math.max(tailY, cornerY), endY) + BODY_RADIUS;
        context.setFill(BODY);
        for (int column = firstCopy(maxX, width); column <= lastCopy(minX, width); column++) {
            for (int row = firstCopy(maxY, height); row <= lastCopy(minY, height); row++) {
                double offsetX = (double) column * width;
                double offsetY = (double) row * height;
                fillDisk(context, tailX + offsetX, tailY + offsetY, TIP_RADIUS);
                fillTaperSection(context, tailX + offsetX, tailY + offsetY, cornerX + offsetX, cornerY + offsetY,
                        TIP_RADIUS, cornerRadius);
                if (remaining > 0) {
                    fillTaperSection(context, cornerX + offsetX, cornerY + offsetY, endX + offsetX, endY + offsetY,
                            cornerRadius, BODY_RADIUS);
                    fillTailCorner(context, cornerX + offsetX, cornerY + offsetY, cornerRadius,
                            Math.signum(cornerX - tailX), Math.signum(cornerY - tailY),
                            Math.signum(endX - cornerX), Math.signum(endY - cornerY));
                }
            }
        }
    }

    /**
     * Strokes the connected body and its sheen, keeping each visible wrap on the same canvas path.
     *
     * @param context drawing context scaled to grid cells
     * @param joinIndex index of the vertex immediately after the taper joins the body
     * @param headIndex index of the final vertex
     * @param joinX horizontal center of the taper-to-body join
     * @param joinY vertical center of the taper-to-body join
     */
    private void drawBody(GraphicsContext context, int joinIndex, int headIndex, double joinX, double joinY) {
        double minX = joinX;
        double maxX = joinX;
        double minY = joinY;
        double maxY = joinY;
        for (int index = joinIndex; index <= headIndex; index++) {
            minX = Math.min(minX, x[index]);
            maxX = Math.max(maxX, x[index]);
            minY = Math.min(minY, y[index]);
            maxY = Math.max(maxY, y[index]);
        }

        context.beginPath();
        for (int column = firstCopy(maxX + BODY_RADIUS, width); column <= lastCopy(minX - BODY_RADIUS, width); column++) {
            for (int row = firstCopy(maxY + BODY_RADIUS, height); row <= lastCopy(minY - BODY_RADIUS, height); row++) {
                double offsetX = (double) column * width;
                double offsetY = (double) row * height;
                context.moveTo(joinX + offsetX, joinY + offsetY);
                for (int index = joinIndex; index <= headIndex; index++) {
                    context.lineTo(x[index] + offsetX, y[index] + offsetY);
                }
            }
        }
        context.setLineJoin(StrokeLineJoin.ROUND);
        context.setLineCap(StrokeLineCap.BUTT);
        context.setLineWidth(2 * BODY_RADIUS);
        context.setStroke(BODY);
        context.stroke();

        context.setLineCap(StrokeLineCap.ROUND);
        context.setLineWidth(0.075);
        context.setStroke(SHEEN);
        context.stroke();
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
                paintFace(context);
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
        context.moveTo(-0.40, 0);
        context.bezierCurveTo(-0.40, -0.30, -0.23, -0.40, 0.05, -0.40);
        context.bezierCurveTo(0.23, -0.40, 0.43, -0.30, 0.48, -0.14);
        context.quadraticCurveTo(0.53, 0, 0.48, 0.14);
        context.bezierCurveTo(0.43, 0.30, 0.23, 0.40, 0.05, 0.40);
        context.bezierCurveTo(-0.23, 0.40, -0.40, 0.30, -0.40, 0);
        context.closePath();
        context.setFill(HEAD_COLOR);
        context.fill();
        context.setStroke(INK);
        context.setLineWidth(0.043);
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
        context.setFill(EYE);
        fillDisk(context, 0.105, centerY, 0.106);
        context.setFill(PUPIL);
        fillDisk(context, 0.143, centerY, 0.057);
        context.setFill(Color.WHITE);
        fillDisk(context, 0.158, centerY - 0.021, 0.019);
    }

    /**
     * Fills one straight section of a changing-width tail along the segment normal.
     *
     * @param context drawing context with the tail fill selected
     * @param startX starting horizontal coordinate
     * @param startY starting vertical coordinate
     * @param endX ending horizontal coordinate
     * @param endY ending vertical coordinate
     * @param startRadius radius at the beginning of this section
     * @param endRadius radius at the end of this section
     */
    private static void fillTaperSection(GraphicsContext context, double startX, double startY,
                                         double endX, double endY, double startRadius, double endRadius) {
        double normalX = Math.signum(startY - endY);
        double normalY = Math.signum(endX - startX);
        context.beginPath();
        context.moveTo(startX + normalX * startRadius, startY + normalY * startRadius);
        context.lineTo(endX + normalX * endRadius, endY + normalY * endRadius);
        context.lineTo(endX - normalX * endRadius, endY - normalY * endRadius);
        context.lineTo(startX - normalX * startRadius, startY - normalY * startRadius);
        context.closePath();
        context.fill();
    }

    /**
     * Rounds the outside of a tail turn where two taper sections meet.
     *
     * @param context drawing context with the tail fill selected
     * @param centerX horizontal center of the corner
     * @param centerY vertical center of the corner
     * @param radius half-width of the tail at the corner
     * @param inX horizontal direction of the incoming section
     * @param inY vertical direction of the incoming section
     * @param outX horizontal direction of the outgoing section
     * @param outY vertical direction of the outgoing section
     */
    private static void fillTailCorner(GraphicsContext context, double centerX, double centerY, double radius,
                                       double inX, double inY, double outX, double outY) {
        if (inX * outY == inY * outX) {
            return;
        }
        double startX = centerX + inX * radius;
        double startY = centerY + inY * radius;
        double endX = centerX - outX * radius;
        double endY = centerY - outY * radius;
        double control = QUARTER_ARC * radius;
        double overlap = radius * 0.10;
        context.beginPath();
        context.moveTo(centerX + (outX - inX) * overlap, centerY + (outY - inY) * overlap);
        context.lineTo(startX, startY);
        context.bezierCurveTo(startX - outX * control, startY - outY * control,
                endX + inX * control, endY + inY * control, endX, endY);
        context.closePath();
        context.fill();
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
     * Measures an axis-aligned centerline segment in cells.
     *
     * @param index index of the segment's final point
     * @return length of the segment
     */
    private double segmentLength(int index) {
        return Math.abs(x[index] - x[index - 1]) + Math.abs(y[index] - y[index - 1]);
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
