package com.comp2042;

/**
 * Independent drawing choices for a round.
 * @param snake snake artwork
 * @param walls obstacle artwork
 * @param floor board surface
 */
record Appearance(SnakeStyle snake, WallStyle walls, FloorStyle floor) {
    /** Original artwork, selected when the menu first opens. */
    static final Appearance DEFAULT = new Appearance(SnakeStyle.JADE, WallStyle.SLATE, FloorStyle.TEAL);

    /** Snake silhouettes and markings available in both levels. */
    enum SnakeStyle {
        /** Textured snake with gold-edged scales. */
        JADE,
        /** Chunky pixel-art snake. */
        PIXEL,
        /** Flat, banded coral snake. */
        CORAL;

        @Override public String toString() {
            return switch (this) {
                case JADE -> "Jade scales";
                case PIXEL -> "Pixel";
                case CORAL -> "Coral bands";
            };
        }
    }

    /** Wall tiles used for fixed and spawned obstacles. */
    enum WallStyle {
        /** Raised blue-green tile. */
        SLATE,
        /** Clay bricks with mortar. */
        BRICK,
        /** Leafy hedge. */
        HEDGE;

        @Override public String toString() {
            return switch (this) {
                case SLATE -> "Slate";
                case BRICK -> "Brick";
                case HEDGE -> "Hedge";
            };
        }
    }

    /** Floor patterns drawn underneath all objects. */
    enum FloorStyle {
        /** Teal grid. */
        TEAL,
        /** Alternating checkerboard tiles. */
        CHECKER,
        /** Pale dotted paper. */
        PAPER;

        @Override public String toString() {
            return switch (this) {
                case TEAL -> "Teal grid";
                case CHECKER -> "Checkerboard";
                case PAPER -> "Dot paper";
            };
        }
    }
}
