/**
 * File:        ShapeColours.java
 *
 * Author:      Simran Cheema
 * Date:        Winter 2026
 *
 * Summary of File:
 *      This file decides what colour each type of block is drawn in. How a block looks is the job of the GUI,
 *      so the model classes (Tetromino, Board) only know the type of a block and never its colour.
 *
 */

package com.tetris.engine.gui;

import com.tetris.engine.model.tetrominoes.Tetromino.ShapeType;

import java.awt.Color;

/** ShapeColours Class -- Gives each ShapeType its colour */
class ShapeColours {

    /** CONSTRUCTOR - CANNOT BE INSTANTIATED */
    private ShapeColours() {
        throw new AssertionError("ShapeColours cannot be instantiated");
    }

    /** Description: Get the colour that a type of block is drawn in */
    static Color get(ShapeType shapeType) {
        switch (shapeType) {
            case S_SHAPE: return Color.GREEN;
            case Z_SHAPE: return Color.RED;
            case I_SHAPE: return Color.CYAN;
            case L_SHAPE: return Color.ORANGE;
            case J_SHAPE: return Color.BLUE;
            case O_SHAPE: return Color.YELLOW;
            case T_SHAPE: return new Color(192, 0, 255);
            default: throw new IllegalArgumentException("There is no colour for the shape " + shapeType);
        }
    }
}
