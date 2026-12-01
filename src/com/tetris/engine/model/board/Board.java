/**
 * File:        Board.java
 *
 * Author:      Simran Cheema
 * Date:        Summer 2023
 * Updated:     Winter 2026
 *
 * Summary of File:
 *      This file contains information regarding the Tetris grid (the playing field). Collisions, background blocks,
 *      and clearing lines are executed here.
 *
 */

package com.tetris.engine.model.board;

import com.tetris.engine.model.tetrominoes.Rotation;
import com.tetris.engine.model.tetrominoes.Tetromino;
import com.tetris.engine.model.tetrominoes.Tetromino.ShapeType;
import com.tetris.engine.model.tetrominoes.TetrominoProperties;

/** Board Class -- The Tetris grid (playing field) which keeps track of the blocks that have landed */
public class Board {

    //Initialize Variables
    private final int gridColumns = 10;
    private final int gridRows = 20;
    private final ShapeType[][] background;

    /** CONSTRUCTOR */
    public Board () {
        this.background = new ShapeType[gridRows][gridColumns];
    }

    /** GETTER METHODS */
    public int getGridRows() {
        return this.gridRows;
    }
    public int getGridColumns() {
        return this.gridColumns;
    }
    public ShapeType getBackgroundShape(int row, int column) {
        return this.background[row][column];
    }

    /** SETTER METHODS */
    public void setBackgroundShape(ShapeType shape, int row, int column) {
        background[row][column] = shape;
    }

    /** Description: Detect collision when moving to new coordinates. Return True if Collision. */
    public boolean checkBlockCollision(TetrominoProperties tp, int newX, int newY) {

        //Check to see if the block would collide with the walls, the floor or other blocks at the new position
        int [][] coords = tp.getCoords();
        int h = tp.getPointY()+tp.getHeight();
        int w = tp.getPointX()+tp.getWidth();

        int xPos = newX;
        int yPos = newY;

        for (int r = tp.getPointY(); r < h; r++) {
            for (int c = tp.getPointX(); c < w; c++) {
                if (coords[r][c] == 1) {
                    //Block Collision
                    if ((xPos + c >= 0 && xPos + c < this.getGridColumns()) &&
                            yPos + r >= 0 && yPos + r < this.getGridRows()) {
                        if (this.getBackgroundShape(r + yPos, c + xPos)!= null) {
                            //System.out.println("Block Collision");
                            return true;
                        }
                    //Side Wall Collision
                    } else if (xPos + c < 0 || xPos + c >= this.getGridColumns()) {
                        //System.out.println("Side Wall Collision");
                        return true;
                    }
                    //Vertical Wall Collision
                    else if (yPos + r >= this.getGridRows()) {
                        //System.out.println("Vertical Wall Collision");
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /** Description: Try to rotate a block. The basic rotation is tried first, then each of the wall kick offsets
     *               (the block can get moved a little if a wall kick is used).
     *  Return: True  - If the block was rotated
     *          False - If there is no room to rotate
     */
    public boolean tryRotate(Tetromino block, Rotation direction) {
        int nextRotation = block.getNextRotation(direction);

        //Grab the block properties of the nextRotation without having to rotate the block
        TetrominoProperties rotatedBlock = block.getTP(nextRotation);

        //Check collision for basic rotation
        if (!checkBlockCollision(rotatedBlock, block.getX(), block.getY())) {
            block.setRotation(nextRotation);
            return true;
        }

        //Run Offset checks
        for (int[] offset : block.getKickOffsets(direction)) {
            //Apply offsets (the offsets are written with +y going UP, so y is subtracted)
            int newX = block.getX() + offset[0];
            int newY = block.getY() - offset[1];

            if (!checkBlockCollision(rotatedBlock, newX, newY)) {
                block.setRotation(nextRotation);
                block.setPosition(newX, newY);
                return true;
            }
        }

        return false;
    }

    /** Description: Check if any square of the block is above the top of the board */
    public boolean isAboveBoard(Tetromino t) {
        int [][] coords = t.getCoords();
        int h = t.getPointY()+t.getHeight();
        int w = t.getPointX()+t.getWidth();

        for (int r = t.getPointY(); r < h; r++) {
            for (int c = t.getPointX(); c < w; c++) {
                if (coords[r][c] == 1 && t.getY() + r < 0) {
                    return true;
                }
            }
        }

        return false;
    }

    /** Description: When the block reaches the bottom, push block to the background of the grid */
    public void moveBlockToBackground(Tetromino t) {
        int [][] coords = t.getCoords();
        int h = t.getPointY()+t.getHeight();
        int w = t.getPointX()+t.getWidth();

        int xPos = t.getX();
        int yPos = t.getY();

        ShapeType shape = t.getShapeType();

        for (int r = t.getPointY(); r < h; r++) {
            for (int c = t.getPointX(); c < w; c++) {
                if (coords[r][c] == 1) {
                    if ((xPos + c >= 0 && xPos + c < gridColumns) &&
                            yPos + r >= 0 && yPos + r < gridRows) {
                        this.setBackgroundShape(shape, r + yPos, c + xPos);
                    }
                }
            }
        }
    }

    /** Description: Clear every completed line on the board.
     *  Return: The number of lines that were cleared
     */
    public int clearLines() {
        boolean lineFilled;
        int linesCleared = 0;

        for (int r = gridRows - 1; r >= 0; r--) {
            lineFilled = true;
            for (int c = 0; c < gridColumns; c++) {
                if (getBackgroundShape(r, c) == null) {
                    lineFilled = false;
                    break;
                }
            }
            if (lineFilled) {
                linesCleared++;
                clearLine(r);
                shiftDown(r);
                clearLine(0); //Make sure top row is cleared when shifting down
                r++;
            }
        }

        return linesCleared;
    }

    /** Description: Check if there are no blocks left on the board (used for a Perfect Clear) */
    public boolean isEmpty() {
        for (int r = 0; r < gridRows; r++) {
            for (int c = 0; c < gridColumns; c++) {
                if (getBackgroundShape(r, c) != null) {
                    return false;
                }
            }
        }

        return true;
    }

    /** CLEARING THE LINES */
    private void clearLine(int r) {
        for (int i = 0; i < this.gridColumns; i++) {
            this.setBackgroundShape(null, r, i);
        }
    }
    private void shiftDown(int r) {
        for (int row = r; row > 0; row--) {
            for (int col = 0; col < this.gridColumns; col++) {
                this.setBackgroundShape(getBackgroundShape(row-1, col), row, col);
            }
        }
    }
}
