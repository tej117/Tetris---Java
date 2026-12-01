/**
 * File:        Rotation.java
 *
 * Author:      Simran Cheema
 * Date:        Winter 2026
 * Updated:     Winter 2026
 *
 * Summary of File:
 *      This file contains the two directions a Tetromino can be rotated in. It replaces passing
 *      around the numbers 0 and 1, so that rotateBlock(Rotation.CLOCKWISE) explains itself.
 *
 */

package com.tetris.engine.model.tetrominoes;

/** Rotation Enum -- Direction of a rotation */
public enum Rotation {
    //The index is the column used to look up the wall kick offsets in TetrominoCollection
    CLOCKWISE(0),
    COUNTER_CLOCKWISE(1);

    private final int index;

    Rotation(final int index) {
        this.index = index;
    }

    public int getIndex() {
        return this.index;
    }
}
