package com.comp2042;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/** Canvas artwork for the two flat snake styles, in cell units. */
final class FlatSnakeArtwork {
    /** Dark outline of the handheld-style sprite. */
    private static final Color PIXEL_INK = Color.web("#26392E");
    /** Green phosphor of the handheld-style sprite. */
    private static final Color PIXEL_GREEN = Color.web("#99CE5C");
    /** Bright square pixels on the back and face. */
    private static final Color PIXEL_LIGHT = Color.web("#E3F6A2");
    /** Plum outlines and dark bands of the coral snake. */
    private static final Color CORAL_INK = Color.web("#482B42");
    /** Flat vermilion body color. */
    private static final Color CORAL_RED = Color.web("#FF7869");
    /** Warm ivory rings and eyes. */
    private static final Color CORAL_CREAM = Color.web("#FFDFAB");

    /** Prevents construction of the drawing utility. */
    private FlatSnakeArtwork() {
    }

    /**
     * Paints a connected body with a narrower tail and a pattern measured from the moving tip.
     * @param g canvas context in cells
     * @param x horizontal centerline coordinates, tail first
     * @param y vertical centerline coordinates
     * @param last index of the head
     * @param style selected flat artwork
     */
    static void body(GraphicsContext g, double[] x, double[] y, int last, Appearance.SnakeStyle style) {
        boolean pixel = style == Appearance.SnakeStyle.PIXEL;
        Color ink = pixel ? PIXEL_INK : CORAL_INK;
        Color fill = pixel ? PIXEL_GREEN : CORAL_RED;
        g.setLineJoin(pixel ? StrokeLineJoin.MITER : StrokeLineJoin.ROUND);
        g.setLineCap(pixel ? StrokeLineCap.SQUARE : StrokeLineCap.ROUND);
        path(g, x, y, last, 0, 0.79);
        stroke(g, ink, 0.31);
        stroke(g, fill, 0.20);

        path(g, x, y, last, 0.57, Double.POSITIVE_INFINITY);
        stroke(g, ink, 0.78);
        stroke(g, fill, 0.64);
        g.setLineCap(StrokeLineCap.BUTT);
        if (pixel) {
            g.setLineDashes(0.16, 0.58);
            stroke(g, PIXEL_LIGHT, 0.16);
        } else {
            g.setLineDashes(0.42, 0.83);
            stroke(g, ink, 0.64);
            // Center an ivory ring inside each broad plum band.
            g.setLineDashes(0.20, 1.05);
            g.setLineDashOffset(-0.11);
            stroke(g, CORAL_CREAM, 0.64);
        }
    }

    /**
     * Traces an interval along the polyline, including any corner inside that interval.
     * @param g canvas context
     * @param x horizontal path coordinates
     * @param y vertical path coordinates
     * @param last index of the final vertex
     * @param from distance from the moving tail to the start of the interval
     * @param to distance from the moving tail to the end of the interval
     */
    private static void path(GraphicsContext g, double[] x, double[] y, int last, double from, double to) {
        g.beginPath();
        double distance = 0;
        boolean started = false;
        for (int i = 1; i <= last && distance < to; i++) {
            double dx = x[i] - x[i - 1];
            double dy = y[i] - y[i - 1];
            double length = Math.abs(dx) + Math.abs(dy);
            double end = distance + length;
            if (length > 0 && end > from) {
                if (!started) {
                    double fraction = Math.max(0, from - distance) / length;
                    g.moveTo(x[i - 1] + dx * fraction, y[i - 1] + dy * fraction);
                    started = true;
                }
                double fraction = Math.min(1, (to - distance) / length);
                g.lineTo(x[i - 1] + dx * fraction, y[i - 1] + dy * fraction);
            }
            distance = end;
        }
    }

    /**
     * Strokes the current path without discarding it.
     * @param g canvas context
     * @param color selected paint
     * @param width line width in cells
     */
    private static void stroke(GraphicsContext g, Color color, double width) {
        g.setStroke(color);
        g.setLineWidth(width);
        g.stroke();
    }

    /**
     * Paints a stepped sprite with square eyes and an LCD highlight.
     * @param g canvas context centered on a right-facing head
     */
    static void pixelFace(GraphicsContext g) {
        g.setFill(PIXEL_INK);
        g.fillRect(-0.43, -0.27, 0.94, 0.54);
        g.fillRect(-0.34, -0.36, 0.75, 0.72);
        g.fillRect(-0.23, -0.44, 0.51, 0.88);
        g.setFill(PIXEL_GREEN);
        g.fillRect(-0.37, -0.20, 0.81, 0.40);
        g.fillRect(-0.27, -0.29, 0.61, 0.58);
        g.fillRect(-0.16, -0.36, 0.38, 0.72);
        g.setFill(PIXEL_LIGHT);
        g.fillRect(-0.23, -0.07, 0.15, 0.14);
        for (int side = -1; side <= 1; side += 2) {
            double eyeY = side * 0.22 - 0.075;
            g.setFill(PIXEL_LIGHT);
            g.fillRect(0.04, eyeY, 0.20, 0.15);
            g.setFill(PIXEL_INK);
            g.fillRect(0.15, eyeY, 0.10, 0.15);
        }
    }

    /**
     * Paints a rounded coral snake face with contrasting cheek and eye markings.
     * @param g canvas context centered on a right-facing head
     */
    static void coralFace(GraphicsContext g) {
        g.setFill(CORAL_INK);
        g.fillOval(-0.49, -0.43, 1.00, 0.86);
        g.setFill(CORAL_RED);
        g.fillOval(-0.43, -0.37, 0.88, 0.74);
        g.setFill(CORAL_INK);
        g.fillOval(0.26, -0.16, 0.20, 0.32);
        for (int side = -1; side <= 1; side += 2) {
            double eyeY = side * 0.225;
            g.setFill(CORAL_CREAM);
            g.fillOval(-0.09, eyeY - 0.10, 0.29, 0.20);
            g.setFill(CORAL_INK);
            g.fillOval(0.045, eyeY - 0.067, 0.105, 0.134);
        }
    }
}
