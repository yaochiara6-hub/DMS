package com.comp2042;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;

import java.awt.Point;
import java.util.List;

/** Paints the playing field and the raised tiles that mark blocked cells. */
final class BoardArtwork {
    /** Soft teal light fading into deep blue-green toward the board edges. */
    private static final RadialGradient BOARD_FILL = new RadialGradient(
            0, 0, 0.35, 0.28, 0.85, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#173437")),
            new Stop(0.52, Color.web("#142A2E")),
            new Stop(1, Color.web("#101F25")));

    /** Translucent grid lines that remain visible through the change in background color. */
    private static final Color GRID_LINE = Color.web("#9DDFD4", 0.15);

    /** Dark sides visible around the face of a wall tile. */
    private static final Color WALL_BASE = Color.web("#294851");

    /** Slate face with a narrow highlight along its upper bevel. */
    private static final LinearGradient WALL_FACE = new LinearGradient(
            0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#83A4A5")),
            new Stop(0.16, Color.web("#5C7E81")),
            new Stop(1, Color.web("#3A5B62")));

    /** Prevents instantiation of this drawing utility. */
    private BoardArtwork() {
    }

    /**
     * Fills the board and draws the boundaries between its cells in a single stroke.
     *
     * @param context board canvas drawing context
     * @param width number of columns
     * @param height number of rows
     * @param cellSize width and height of one cell in canvas pixels
     */
    static void drawBackground(GraphicsContext context, int width, int height, double cellSize) {
        double boardWidth = width * cellSize;
        double boardHeight = height * cellSize;

        context.save();
        context.setFill(BOARD_FILL);
        context.fillRect(0, 0, boardWidth, boardHeight);

        context.setStroke(GRID_LINE);
        context.setLineWidth(Math.clamp(cellSize * 0.05, 0.65, 1));
        context.setLineCap(StrokeLineCap.BUTT);
        context.beginPath();
        for (int column = 1; column < width; column++) {
            double x = column * cellSize;
            context.moveTo(x, 0);
            context.lineTo(x, boardHeight);
        }
        for (int row = 1; row < height; row++) {
            double y = row * cellSize;
            context.moveTo(0, y);
            context.lineTo(boardWidth, y);
        }
        context.stroke();
        context.beginPath();
        context.restore();
    }

    /**
     * Draws individual wall tiles with a narrow seam between neighboring obstacles.
     *
     * @param context board canvas drawing context
     * @param walls blocked cells in grid coordinates
     * @param cellSize width and height of one cell in canvas pixels
     */
    static void drawWalls(GraphicsContext context, List<Point> walls, double cellSize) {
        double baseInset = cellSize * 0.035;
        double baseSize = cellSize - 2 * baseInset;
        double baseCorner = cellSize * 0.20;
        double faceSideInset = cellSize * 0.09;
        double faceTopInset = cellSize * 0.07;
        double faceWidth = cellSize - 2 * faceSideInset;
        double faceHeight = cellSize * 0.76;
        double faceCorner = cellSize * 0.14;

        context.save();
        context.setFill(WALL_BASE);
        for (Point wall : walls) {
            context.fillRoundRect(wall.x * cellSize + baseInset, wall.y * cellSize + baseInset,
                    baseSize, baseSize, baseCorner, baseCorner);
        }

        context.setFill(WALL_FACE);
        for (Point wall : walls) {
            context.fillRoundRect(wall.x * cellSize + faceSideInset, wall.y * cellSize + faceTopInset,
                    faceWidth, faceHeight, faceCorner, faceCorner);
        }
        context.restore();
    }
}
