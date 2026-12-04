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

/** Paints the selected floor and the wall tiles that mark blocked cells. */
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

    /** Midnight blue of the darker checker squares. */
    private static final Color MIDNIGHT = Color.web("#292944");
    /** Muted lavender of the lighter checker squares. */
    private static final Color LAVENDER = Color.web("#393953");
    /** Warm paper ground for the dot grid. */
    private static final Color PAPER = Color.web("#F2E9D8");
    /** Faded ink at each paper grid intersection. */
    private static final Color DOT = Color.web("#B4A48C");
    /** Dark grout that outlines the bricks. */
    private static final Color MORTAR = Color.web("#53332F");
    /** Fired terracotta of the long bricks. */
    private static final Color TERRACOTTA = Color.web("#CE7655");
    /** Lighter clay tone for the half bricks. */
    private static final Color CLAY = Color.web("#E79B73");
    /** Dark outlines around each clipped hedge. */
    private static final Color HEDGE_INK = Color.web("#304536");
    /** Muted olive foliage. */
    private static final Color FOLIAGE = Color.web("#8CA86B");
    /** Light tips of the leaves. */
    private static final Color LEAF = Color.web("#D5DB9C");

    /** Prevents instantiation of this drawing utility. */
    private BoardArtwork() {
    }

    /**
     * Paints the chosen floor across the complete board.
     *
     * @param context board canvas drawing context
     * @param width number of columns
     * @param height number of rows
     * @param cellSize width and height of one cell in pixels
     * @param style floor chosen in the menu
     */
    static void drawBackground(GraphicsContext context, int width, int height, double cellSize,
                               Appearance.FloorStyle style) {
        if (style == Appearance.FloorStyle.TEAL) {
            drawBackground(context, width, height, cellSize);
            return;
        }
        context.save();
        context.scale(cellSize, cellSize);
        switch (style) {
            case CHECKER -> {
                context.setFill(MIDNIGHT);
                context.fillRect(0, 0, width, height);
                context.setFill(LAVENDER);
                for (int row = 0; row < height; row++) {
                    for (int column = row % 2; column < width; column += 2) {
                        context.fillRect(column, row, 1, 1);
                    }
                }
            }
            case PAPER -> {
                context.setFill(PAPER);
                context.fillRect(0, 0, width, height);
                context.setFill(DOT);
                for (int row = 1; row < height; row++) {
                    for (int column = 1; column < width; column++) {
                        context.fillOval(column - 0.045, row - 0.045, 0.09, 0.09);
                    }
                }
            }
        }
        context.restore();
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

    /**
     * Draws the selected artwork over each occupied wall cell.
     *
     * @param context board canvas drawing context
     * @param walls blocked cells in grid coordinates
     * @param cellSize width and height of one cell in pixels
     * @param style wall artwork chosen in the menu
     */
    static void drawWalls(GraphicsContext context, List<Point> walls, double cellSize, Appearance.WallStyle style) {
        if (style == Appearance.WallStyle.SLATE) {
            drawWalls(context, walls, cellSize);
            return;
        }
        context.save();
        context.scale(cellSize, cellSize);
        for (Point wall : walls) {
            context.save();
            context.translate(wall.x, wall.y);
            switch (style) {
                case BRICK -> drawBrick(context);
                case HEDGE -> drawHedge(context);
            }
            context.restore();
        }
        context.restore();
    }

    /**
     * Paints two offset courses of brick inside a dark mortar outline.
     *
     * @param context drawing context translated and scaled to one wall cell
     */
    private static void drawBrick(GraphicsContext context) {
        context.setFill(MORTAR);
        context.fillRoundRect(0.015, 0.035, 0.97, 0.93, 0.12, 0.12);
        context.setFill(TERRACOTTA);
        context.fillRoundRect(0.075, 0.10, 0.85, 0.36, 0.08, 0.08);
        context.setFill(CLAY);
        context.fillRoundRect(0.075, 0.54, 0.39, 0.36, 0.08, 0.08);
        context.fillRoundRect(0.535, 0.54, 0.39, 0.36, 0.08, 0.08);
    }

    /**
     * Paints a scalloped hedge with a pair of leaves in its canopy.
     *
     * @param context drawing context translated and scaled to one wall cell
     */
    private static void drawHedge(GraphicsContext context) {
        context.beginPath();
        context.moveTo(0.07, 0.32);
        context.quadraticCurveTo(0.04, 0.07, 0.29, 0.09);
        context.quadraticCurveTo(0.48, -0.02, 0.64, 0.09);
        context.quadraticCurveTo(0.94, 0.03, 0.91, 0.31);
        context.quadraticCurveTo(1.02, 0.51, 0.90, 0.67);
        context.quadraticCurveTo(0.97, 0.95, 0.69, 0.91);
        context.quadraticCurveTo(0.51, 1.02, 0.33, 0.90);
        context.quadraticCurveTo(0.06, 0.97, 0.09, 0.69);
        context.quadraticCurveTo(-0.02, 0.51, 0.07, 0.32);
        context.closePath();
        context.setFill(FOLIAGE);
        context.fill();
        context.setStroke(HEDGE_INK);
        context.setLineWidth(0.075);
        context.stroke();

        context.beginPath();
        context.moveTo(0.43, 0.67);
        context.quadraticCurveTo(0.40, 0.35, 0.76, 0.27);
        context.quadraticCurveTo(0.78, 0.58, 0.43, 0.67);
        context.closePath();
        context.setFill(LEAF);
        context.fill();
        context.beginPath();
        context.moveTo(0.36, 0.68);
        context.quadraticCurveTo(0.18, 0.62, 0.21, 0.39);
        context.quadraticCurveTo(0.45, 0.44, 0.36, 0.68);
        context.closePath();
        context.setFill(HEDGE_INK);
        context.fill();
        context.beginPath();
    }
}
