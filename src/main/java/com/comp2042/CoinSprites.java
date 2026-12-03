package com.comp2042;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

import java.util.ArrayDeque;

/** Loads every coin color once when the first coin is created. */
final class CoinSprites {
    /** Maximum loaded width and height of a sprite in pixels. */
    private static final int SPRITE_SIZE = 128;

    /** Sprite for normal coins. */
    static final Image RED = load("redcoin.png");
    /** Sprite for blue coins. */
    static final Image BLUE = load("bluecoin.png");
    /** Sprite for gold coins. */
    static final Image GOLD = load("goldcoin.png");
    /** Sprite for rainbow coins. */
    static final Image RAINBOW = load("rainbowcoin.png");
    /** Sprite for silver coins. */
    static final Image SILVER = load("silvercoin.png");

    /** Prevents instantiation of this utility class. */
    private CoinSprites() {
    }

    /**
     * Loads a scaled sprite from the packaged resources.
     *
     * @param filename the coin sprite filename
     * @return the scaled sprite with its aspect ratio preserved
     */
    private static Image load(String filename) {
        Image sprite = new Image("resources/views/res/" + filename, SPRITE_SIZE, SPRITE_SIZE, true, true);
        return removeMatte(sprite);
    }

    /**
     * Makes the light backing transparent while keeping highlights enclosed by the coin outline.
     * This runs once per coin color, before gameplay.
     *
     * @param sprite loaded coin image
     * @return coin sprite with the edge-connected backing removed
     */
    private static Image removeMatte(Image sprite) {
        var reader = sprite.getPixelReader();
        if (reader == null) {
            return sprite;
        }
        int width = (int) sprite.getWidth();
        int height = (int) sprite.getHeight();
        WritableImage result = new WritableImage(reader, width, height);
        var writer = result.getPixelWriter();
        boolean[] visited = new boolean[width * height];
        var edges = new ArrayDeque<Integer>();
        for (int x = 0; x < width; x++) {
            edges.add(x);
            edges.add((height - 1) * width + x);
        }
        for (int y = 1; y < height - 1; y++) {
            edges.add(y * width);
            edges.add(y * width + width - 1);
        }

        while (!edges.isEmpty()) {
            int index = edges.removeFirst();
            if (visited[index]) {
                continue;
            }
            visited[index] = true;
            int x = index % width;
            int y = index / width;
            int pixel = reader.getArgb(x, y);
            int red = (pixel >>> 16) & 0xff;
            int green = (pixel >>> 8) & 0xff;
            int blue = pixel & 0xff;
            int lightest = Math.max(red, Math.max(green, blue));
            int darkest = Math.min(red, Math.min(green, blue));
            if (darkest < 215 || lightest - darkest > 25) {
                continue;
            }
            writer.setArgb(x, y, 0);
            if (x > 0) edges.add(index - 1);
            if (x + 1 < width) edges.add(index + 1);
            if (y > 0) edges.add(index - width);
            if (y + 1 < height) edges.add(index + width);
        }
        return result;
    }
}
