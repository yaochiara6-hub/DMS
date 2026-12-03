package com.comp2042;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

import java.util.Arrays;
import java.util.Objects;

/** Maps a repeating scale texture along a tapered ribbon with circular bends. */
final class SnakeSkin {
    /** Half-width of the full body in grid cells. */
    private static final double RADIUS = 0.39;
    /** Maximum centerline radius of a quarter turn. */
    private static final double BEND = 0.44;
    /** Distance from the tail tip to the full-width body. */
    private static final double TAPER = 0.76;
    /** Radians in one right-angle bend. */
    private static final double HALF_PI = Math.PI / 2;
    /** Side length of each reusable pixel surface. */
    private static final int BLOCK = 32;
    /** Skin artwork shared by both levels and all rounds. */
    private static final Texture TEXTURE = new Texture();

    /** Horizontal wrap period in cells. */
    private final int boardWidth;
    /** Vertical wrap period in cells. */
    private final int boardHeight;
    /** Raster width for the current window size. */
    private int pixelWidth;
    /** Raster height for the current window size. */
    private int pixelHeight;
    /** Number of block columns on the board. */
    private int columns;
    /** Lazily allocated pixel surfaces indexed in board order. */
    private Block[] blocks;
    /** Indices of the blocks covered by the current pose. */
    private int[] touched;
    /** Number of valid entries in the touched list. */
    private int touchedCount;
    /** Current number of canvas pixels per grid cell. */
    private double scale;

    /**
     * Constructs a mapper that wraps on the supplied board.
     * @param boardWidth horizontal cell count
     * @param boardHeight vertical cell count
     */
    SnakeSkin(int boardWidth, int boardHeight) {
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;
    }

    /**
     * Draws the visible centerline in board coordinates. U counts cell lengths from
     * the moving tail. V runs from one edge of the ribbon to the other.
     * @param gc unscaled board canvas context
     * @param x unwrapped horizontal cell coordinates, ordered tail to head
     * @param y matching vertical cell coordinates
     * @param last index of the head in both arrays
     * @param cellSize width of a cell in canvas pixels
     */
    void draw(GraphicsContext gc, double[] x, double[] y, int last, double cellSize) {
        prepare(cellSize);
        int first = 0;
        while (first < last && x[first] == x[first + 1] && y[first] == y[first + 1]) {
            first++;
        }
        double startX = x[first];
        double startY = y[first];
        double startU = 0;
        double u = 0;
        for (int i = first + 1; i < last; i++) {
            double dx = x[i] - x[i - 1];
            double dy = y[i] - y[i - 1];
            double dxNext = x[i + 1] - x[i];
            double dyNext = y[i + 1] - y[i];
            double length = Math.abs(dx) + Math.abs(dy);
            u += length;
            if (dx * dyNext == dy * dxNext) {
                continue;
            }
            double inX = Math.signum(dx);
            double inY = Math.signum(dy);
            double outX = Math.signum(dxNext);
            double outY = Math.signum(dyNext);
            double trim = Math.min(BEND, Math.min(length, Math.abs(dxNext) + Math.abs(dyNext)) / 2);
            double entryX = x[i] - inX * trim;
            double entryY = y[i] - inY * trim;
            straight(startX, startY, entryX, entryY, startU);
            bend(entryX + outX * trim, entryY + outY * trim, inX, inY, outX, outY, trim, u);
            startX = x[i] + outX * trim;
            startY = y[i] + outY * trim;
            startU = u + trim;
        }
        straight(startX, startY, x[last], y[last], startU);
        for (int i = 0; i < touchedCount; i++) {
            int id = touched[i];
            Block block = blocks[id];
            block.image.getPixelWriter().setPixels(0, 0, BLOCK, BLOCK,
                    PixelFormat.getIntArgbInstance(), block.colors, 0, BLOCK);
            gc.drawImage(block.image, (id % columns) * BLOCK, (id / columns) * BLOCK);
            block.active = false;
        }
    }

    /**
     * Allocates drawing blocks on demand and retains them across animation frames.
     * @param cellSize side of a cell in canvas pixels
     */
    private void prepare(double cellSize) {
        scale = cellSize;
        touchedCount = 0;
        int width = (int) Math.ceil(boardWidth * scale);
        int height = (int) Math.ceil(boardHeight * scale);
        if (width != pixelWidth || height != pixelHeight) {
            pixelWidth = width;
            pixelHeight = height;
            columns = (width + BLOCK - 1) / BLOCK;
            blocks = new Block[columns * ((height + BLOCK - 1) / BLOCK)];
            touched = new int[blocks.length];
        }
    }

    /**
     * Projects each pixel onto the tangent and normal of an axis-aligned leg.
     * @param x0 start column in unwrapped board coordinates
     * @param y0 start row
     * @param x1 end column
     * @param y1 end row
     * @param startU longitudinal texture coordinate at the start
     */
    private void straight(double x0, double y0, double x1, double y1, double startU) {
        double dx = Math.signum(x1 - x0);
        double dy = Math.signum(y1 - y0);
        double length = Math.abs(x1 - x0) + Math.abs(y1 - y0);
        if (length == 0) {
            return;
        }
        paint(Math.min(x0, x1), Math.min(y0, y1), Math.max(x0, x1), Math.max(y0, y1), (x, y) -> {
            double along = (x - x0) * dx + (y - y0) * dy;
            if (along < 0 || along > length) {
                return 0;
            }
            return skin(startU + along, (y - y0) * dx - (x - x0) * dy);
        });
    }

    /**
     * Uses the polar angle around a corner for U, and radial distance for V.
     * @param cx center column of the circular arc
     * @param cy center row of the arc
     * @param inX horizontal component of the incoming unit tangent
     * @param inY vertical component of the incoming unit tangent
     * @param outX horizontal component of the outgoing unit tangent
     * @param outY vertical component of the outgoing unit tangent
     * @param radius radius after trimming the adjacent legs, in cells
     * @param cornerU texture coordinate at the midpoint of the bend
     */
    private void bend(double cx, double cy, double inX, double inY, double outX,
                      double outY, double radius, double cornerU) {
        double endX = cx + inX * radius;
        double endY = cy + inY * radius;
        double entryX = cx - outX * radius;
        double entryY = cy - outY * radius;
        double turn = inX * outY - inY * outX;
        paint(Math.min(entryX, endX), Math.min(entryY, endY), Math.max(entryX, endX),
                Math.max(entryY, endY), (x, y) -> {
                    double a = (x - cx) * inX + (y - cy) * inY;
                    double b = -((x - cx) * outX + (y - cy) * outY);
                    if (a < 0 || b < 0) {
                        return 0;
                    }
                    double across = turn * (radius - Math.sqrt(a * a + b * b));
                    if (Math.abs(across) > RADIUS + 0.5 / scale) {
                        return 0;
                    }
                    double u = cornerU + radius * (2 * Math.atan2(a, b) / HALF_PI - 1);
                    return skin(u, across);
                });
    }

    /**
     * Narrows the texture with the tail and antialiases its silhouette at device resolution.
     * @param u longitudinal position in cells from the tail
     * @param across signed distance from the centerline in cells
     * @return the sampled ARGB color, or zero outside the silhouette
     */
    private int skin(double u, double across) {
        double radius = 0.035 + (RADIUS - 0.035) * Math.min(1, u / TAPER);
        double coverage = (radius - Math.abs(across)) * scale + 0.5;
        if (coverage <= 0) {
            return 0;
        }
        double v = 0.5 + across / (2 * radius);
        int alpha = (int) (255 * Math.min(1, coverage) + 0.5);
        return alpha << 24 | TEXTURE.sample(u, v);
    }

    /**
     * Draws just the on-board portions of this piece, including its wrapped copies.
     * @param left minimum centerline column
     * @param top minimum centerline row
     * @param right maximum centerline column
     * @param bottom maximum centerline row
     * @param sampler mapping from board coordinates to the texture
     */
    private void paint(double left, double top, double right, double bottom, Sampler sampler) {
        double margin = RADIUS + 0.5 / scale;
        left -= margin;
        right += margin;
        top -= margin;
        bottom += margin;
        for (int col = (int) Math.ceil(-right / boardWidth); col <= Math.floor((boardWidth - left) / boardWidth); col++) {
            for (int row = (int) Math.ceil(-bottom / boardHeight); row <= Math.floor((boardHeight - top) / boardHeight); row++) {
                double offsetX = (double) col * boardWidth;
                double offsetY = (double) row * boardHeight;
                int x0 = Math.max(0, (int) Math.floor((left + offsetX) * scale));
                int y0 = Math.max(0, (int) Math.floor((top + offsetY) * scale));
                int x1 = Math.min(pixelWidth, (int) Math.ceil((right + offsetX) * scale));
                int y1 = Math.min(pixelHeight, (int) Math.ceil((bottom + offsetY) * scale));
                for (int py = y0; py < y1; py++) {
                    double y = (py + 0.5) / scale - offsetY;
                    for (int px = x0; px < x1; px++) {
                        int color = sampler.at((px + 0.5) / scale - offsetX, y);
                        if (color != 0) {
                            putPixel(px, py, color);
                        }
                    }
                }
            }
        }
    }

    /**
     * Combines adjoining pieces in a single pixel buffer to avoid transparent seams.
     * @param x canvas pixel column
     * @param y canvas pixel row
     * @param color nontransparent ARGB color
     */
    private void putPixel(int x, int y, int color) {
        int id = (y / BLOCK) * columns + x / BLOCK;
        Block block = blocks[id];
        if (block == null) {
            block = new Block();
            blocks[id] = block;
        }
        if (!block.active) {
            Arrays.fill(block.colors, 0);
            block.active = true;
            touched[touchedCount++] = id;
        }
        int index = (y % BLOCK) * BLOCK + (x % BLOCK);
        if ((color >>> 24) >= (block.colors[index] >>> 24)) {
            block.colors[index] = color;
        }
    }

    /** Maps a board-space point within one ribbon piece to its covered color. */
    @FunctionalInterface
    private interface Sampler {
        /**
         * Evaluates one point in unwrapped board coordinates.
         * @param x horizontal position in cells
         * @param y vertical position in cells
         * @return ARGB sample, or zero outside the ribbon
         */
        int at(double x, double y);
    }

    /** Small reusable upload surface for a portion of the board occupied by the snake. */
    private static final class Block {
        /** Pixel buffer written by the current frame. */
        final int[] colors;
        /** JavaFX surface uploaded when this block is visible. */
        final WritableImage image;
        /** Whether this block already appears in this frame's touched list. */
        boolean active;

        /** Allocates the backing pixels and their JavaFX upload surface together. */
        Block() {
            colors = new int[BLOCK * BLOCK];
            image = new WritableImage(BLOCK, BLOCK);
        }
    }

    /** Prefilters the artwork once, then bilinearly samples it with a repeating U and clamped V. */
    private static final class Texture {
        /** Horizontal samples per repeat. */
        private static final int WIDTH = 64;
        /** Vertical samples across the body. */
        private static final int HEIGHT = 48;
        /** RGB samples, stored in row order. */
        private final int[] colors = new int[WIDTH * HEIGHT];

        /** Loads the game resource at a resolution suitable for the board. */
        Texture() {
            String resource = "/resources/views/res/snake-skin.png";
            var url = Objects.requireNonNull(SnakeSkin.class.getResource(resource), resource);
            Image image = new Image(url.toExternalForm(), WIDTH, HEIGHT, false, true);
            image.getPixelReader().getPixels(0, 0, WIDTH, HEIGHT, PixelFormat.getIntArgbInstance(), colors, 0, WIDTH);
        }

        /**
         * Filters the four nearest texels and wraps the horizontal seam.
         * @param u distance in texture repeats
         * @param v position across the skin, from zero to one
         * @return packed RGB sample
         */
        int sample(double u, double v) {
            double x = (u - Math.floor(u)) * WIDTH;
            double y = Math.max(0, Math.min(1, v)) * (HEIGHT - 1);
            int column = (int) x;
            int next = (column + 1) % WIDTH;
            int row = (int) y * WIDTH;
            int below = Math.min(row + WIDTH, (HEIGHT - 1) * WIDTH);
            int fx = (int) ((x - column) * 256);
            int fy = (int) ((y - (int) y) * 256);
            return blend(blend(colors[row + column], colors[row + next], fx),
                    blend(colors[below + column], colors[below + next], fx), fy);
        }

        /**
         * Interpolates packed color channels using eight-bit fractional precision.
         * @param a first color
         * @param b second color
         * @param weight weight of the second color from 0 to 256
         * @return blended RGB
         */
        private static int blend(int a, int b, int weight) {
            int redBlue = ((a & 0xff00ff) * (256 - weight) + (b & 0xff00ff) * weight) >>> 8;
            int green = ((a & 0xff00) * (256 - weight) + (b & 0xff00) * weight) >>> 8;
            return (redBlue & 0xff00ff) | (green & 0xff00);
        }
    }
}
