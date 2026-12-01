/**
 * File:        BlockSnapshot.java
 *
 * Author:      Simran Cheema
 * Date:        Winter 2026
 *
 * Summary of File:
 *      This file is a read-only copy of a Tetromino at one moment in time. The events carry a BlockSnapshot
 *      instead of the real Tetromino, so the GUI classes can draw the block but can never move or change it.
 *
 */

package com.tetris.engine.event;

import com.tetris.engine.model.tetrominoes.Tetromino;
import com.tetris.engine.model.tetrominoes.Tetromino.ShapeType;

/** BlockSnapshot Class -- Immutable copy of a Tetromino */
public class BlockSnapshot {

    //Initialize Variables
    private final ShapeType shapeType;
    private final int[][] coords;
    private final int x, y;
    private final int pointX, pointY;
    private final int width, height;

    /** CONSTRUCTOR -- Copy everything the GUI needs from the block */
    public BlockSnapshot(Tetromino block) {
        this.shapeType = block.getShapeType();
        this.x = block.getX();
        this.y = block.getY();
        this.pointX = block.getPointX();
        this.pointY = block.getPointY();
        this.width = block.getWidth();
        this.height = block.getHeight();

        //Copy the coords so that later rotations of the real block don't change this snapshot
        int[][] original = block.getCoords();
        this.coords = new int[original.length][];
        for (int i = 0; i < original.length; i++) {
            this.coords[i] = original[i].clone();
        }
    }

    /** GETTER METHODS */
    public ShapeType getShapeType() {
        return shapeType;
    }
    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
    public int getPointX() {
        return pointX;
    }
    public int getPointY() {
        return pointY;
    }
    public int getWidth() {
        return width;
    }
    public int getHeight() {
        return height;
    }

    /** Description: Check if a square of the block's matrix is filled in (coords are not handed out) */
    public boolean isFilled(int row, int col) {
        return coords[row][col] == 1;
    }
}
