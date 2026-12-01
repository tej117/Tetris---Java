/**
 * File:        Tetromino.java
 *
 * Author:      Simran Cheema
 * Date:        Summer 2023
 * Updated:     Winter 2026
 *
 * Summary of File:
 *      This file contains code for the Tetromino object. A Tetromino is only data: which shape it is,
 *      where it is and how it is rotated. It does not know about the Board. Anything that needs to know
 *      if a move is allowed (collisions, wall kicks) is done by the Board.
 *
 */

package com.tetris.engine.model.tetrominoes;

import java.util.Objects;

/** Tetromino Class -- Create a Tetris Block */
public class Tetromino {

    //Initialized Variables
    private int x, y;
    private int currentRotation;
    private final ShapeType shapeType;

    /** CONSTRUCTOR */
    public Tetromino(ShapeType shapeType) {
        this.shapeType = Objects.requireNonNull(shapeType, "A Tetromino needs a ShapeType");

        currentRotation = 0;
    }

    /** Description: Spawn block in the center of the top of the board. The top row of the block's squares
     *               is placed on the top row of the board (rotation is not changed, since a new
     *               Tetromino is created for every block)
     *  Parameters:  int boardColumns ---- Number of columns on the board, used to find the center
     */
    public void spawn(int boardColumns) {
        int matrixSize = getTP().getCoords().length;

        y = -getTP().getPointY();                       //Top row of the block is on the top row of the board
        x = boardColumns/2 - (matrixSize/2);            //Spawn in the center
    }

    /** GETTER METHODS */
    public int[][] getCoords() {
        return getTP().getCoords();
    }
    public TetrominoProperties getTP() {
        return getTP(currentRotation);
    }
    /** Description: Grab the block properties of any rotation without having to create a block */
    public TetrominoProperties getTP(int rotation) {
        return TetrominoCollection.TETROMINOES_PROPERTIES.get(shapeType)[rotation];
    }
    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
    public int getHeight() {
        return getTP().getHeight();
    }
    public int getWidth() {
        return getTP().getWidth();
    }
    public int getPointX() {
        return getTP().getPointX();
    }
    public int getPointY() {
        return getTP().getPointY();
    }
    public ShapeType getShapeType() {
        return shapeType;
    }

    /** SETTER METHODS */
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    public void setRotation(int rotation) {
        this.currentRotation = rotation;
    }

    /** MOVE BLOCK */
    public void moveDown() {
        this.y++;
    }
    public void moveLeft() {
        this.x--;
    }
    public void moveRight() {
        this.x++;
    }

    /** ROTATION INFORMATION (The Board uses these to decide if a rotation is allowed) */
    /** Description: Find the rotation number (0-3) that the block would have after rotating */
    public int getNextRotation(Rotation direction) {
        if (direction == Rotation.CLOCKWISE) {
            return (currentRotation + 1) % 4;
        }

        return (currentRotation + 3) % 4;
    }
    /** Description: Grab the wall kick offsets to try if the basic rotation collides */
    public int[][] getKickOffsets(Rotation direction) {
        if (this.shapeType == ShapeType.I_SHAPE) {
            return TetrominoCollection.OFFSETS2[currentRotation][direction.getIndex()];
        }

        return TetrominoCollection.OFFSETS1[currentRotation][direction.getIndex()];
    }

    /** ShapeType Enum - Defines each type of tetris block (the GUI decides what colour each one is) */
    public enum ShapeType {
        S_SHAPE,
        Z_SHAPE,
        I_SHAPE,
        L_SHAPE,
        J_SHAPE,
        O_SHAPE,
        T_SHAPE
    }
}
