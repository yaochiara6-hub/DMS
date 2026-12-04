package com.comp2042;

import javafx.scene.image.Image;

/** Loads every coin color once when the first coin is created. */
final class CoinSprites {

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
     * Loads a pre-sized, transparent sprite from the packaged resources.
     *
     * @param filename the coin sprite filename
     * @return the scaled sprite with its aspect ratio preserved
     */
    private static Image load(String filename) {
        return new Image("resources/views/res/" + filename);
    }
}
