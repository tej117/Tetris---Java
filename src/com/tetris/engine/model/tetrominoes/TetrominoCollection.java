/**
 * File:        TetrominoCollection.java
 *
 * Author:      Simran Cheema
 * Date:        Summer 2023
 * Updated:     Winter 2026
 *
 * Summary of File:
 *      This file stores all the tetromino properties that remain static. It creates an EnumMap,
 *      that keeps track of all the rotation coordinates for each block, alongside the width, height, x and y
 *      coordinates, which are needed for collision detection.
 *
 */

package com.tetris.engine.model.tetrominoes;

import java.util.EnumMap;

/** TetrominoCollection Class -- Stores all STATIC tetromino properties */
public class TetrominoCollection {

    //Initialize Static Variables
    private final static int[][] ICOORDS =     {{0, 0, 0, 0},
                                                {1, 1, 1, 1},
                                                {0, 0, 0, 0},
                                                {0, 0, 0, 0}};
    private final static int[][] JCOORDS =     {{1, 0, 0},
                                                {1, 1, 1},
                                                {0, 0, 0}};
    private final static int[][] LCOORDS =     {{0, 0, 1},
                                                {1, 1, 1},
                                                {0, 0, 0}};
    private final static int[][] OCOORDS =     {{1, 1},
                                                {1, 1}};
    private final static int[][] SCOORDS =      {{0, 1, 1},
                                                {1, 1, 0},
                                                {0, 0, 0}};
    private final static int[][] TCOORDS =     {{0, 1, 0},
                                                {1, 1, 1},
                                                {0, 0, 0}};
    private final static int[][] ZCOORDS =      {{1, 1, 0},
                                                {0, 1, 1},
                                                {0, 0, 0} };

    //J, L, T, S, Z Wall Kick Offset Table
    public final static int[][][][] OFFSETS1 = {
            {   //FIRST: 0>>1 (Clockwise)     SECOND: 0>>3 (Counter-Clockwise)
                {{-1, 0}, {-1, 1}, {0, -2}, {-1, -2}},
                {{1, 0}, {1, 1}, {0, -2}, {1, -2}}
            },
            {   //FIRST: 1>>2 (Clockwise)     SECOND: 1>>0 (Counter-Clockwise)
                {{1, 0}, {1, -1}, {0, 2}, {1, 2}},
                {{1, 0}, {1, -1}, {0, 2}, {1, 2}}
            },
            {   //FIRST: 2>>3 (Clockwise)     SECOND: 2>>1 (Counter-Clockwise)
                {{1, 0}, {1, 1}, {0, -2}, {1, -2}},
                {{-1, 0}, {-1, 1}, {0, -2}, {-1, -2}}
            },
            {   //FIRST: 3>>0 (Clockwise)     SECOND: 3>>2 (Counter-Clockwise)
                {{-1, 0}, {-1, -1}, {0, 2}, {-1, 2}},
                {{-1, 0}, {-1, -1}, {0, 2}, {-1, 2}}
            }};

    //I Wall Kick Offset Table
    public final static int[][][][] OFFSETS2 = {
            {   //FIRST: 0>>1 (Clockwise)     SECOND: 0>>3 (Counter-Clockwise)
                    {{-2, 0}, {1, 0}, {1, 2}, {-2, -1}},
                    {{2, 0}, {-1, 0}, {-1, 2}, {2, -1}}
            },
            {   //FIRST: 1>>2 (Clockwise)     SECOND: 1>>0 (Counter-Clockwise)
                    {{-1, 0}, {2, 0}, {-1, 2}, {2, -1}},
                    {{2, 0}, {-1, 0}, {2, 1}, {-1, -2}}
            },
            {   //FIRST: 2>>3 (Clockwise)     SECOND: 2>>1 (Counter-Clockwise)
                    {{2, 0}, {-1, 0}, {2, 1}, {-1, -1}},
                    {{-2, 0}, {1, 0}, {-2, 1}, {1, -1}}
            },
            {   //FIRST: 3>>0 (Clockwise)     SECOND: 3>>2 (Counter-Clockwise)
                    {{-2, 0}, {1, 0}, {-2, 1}, {1, -2}},
                    {{1, 0}, {-2, 0}, {1, 2}, {-2, -1}}
            }};

    //Map that stores all tetromino properties for each block type. The array holds the 4 rotations (index = rotation)
    //NOTE: This must stay BELOW the coords arrays above, since static variables are set up in the order they are written
    public static final EnumMap<Tetromino.ShapeType, TetrominoProperties[]>
                          TETROMINOES_PROPERTIES  = initTetrisBlockProperties();

    /** CONSTRUCTOR - CANNOT BE INSTANTIATED */
    private TetrominoCollection() {
        throw new AssertionError("TetrominoCollection cannot be instantiated");
    }

    /** Description: Creates and returns a map which contains all rotation properties
     *               for every single block.
     */
    private static EnumMap<Tetromino.ShapeType, TetrominoProperties[]>
                    initTetrisBlockProperties() {
        final EnumMap<Tetromino.ShapeType, TetrominoProperties[]>
                tetrominoesProperties = new EnumMap<>(Tetromino.ShapeType.class);

        tetrominoesProperties.put(Tetromino.ShapeType.I_SHAPE, initRotationProperties(ICOORDS));
        tetrominoesProperties.put(Tetromino.ShapeType.J_SHAPE, initRotationProperties(JCOORDS));
        tetrominoesProperties.put(Tetromino.ShapeType.L_SHAPE, initRotationProperties(LCOORDS));
        tetrominoesProperties.put(Tetromino.ShapeType.O_SHAPE, initRotationProperties(OCOORDS));
        tetrominoesProperties.put(Tetromino.ShapeType.S_SHAPE, initRotationProperties(SCOORDS));
        tetrominoesProperties.put(Tetromino.ShapeType.T_SHAPE, initRotationProperties(TCOORDS));
        tetrominoesProperties.put(Tetromino.ShapeType.Z_SHAPE, initRotationProperties(ZCOORDS));

        return tetrominoesProperties;
    }

    /** Description: Grabs Rotation properties (coords, maxWidth, maxHeight, leftMostX, topMostY) for each rotation
     *               which are four in total. Returns an array where the index is the rotation.
     */
    private static TetrominoProperties[] initRotationProperties(int[][] coords) {
        // Array index - The rotation number starting from 0 and going clockwise (0-1-2-3)
        // TetrominoProperties - Wrapper function that contains matrix information of the rotation.
        final TetrominoProperties[] rotationProperties = new TetrominoProperties[4];

        int matrixSize = coords.length;

        // Clone coords into temp coords to manipulate
        int[][] tempCoords = new int[matrixSize][matrixSize];
        clone2DSquareArray(matrixSize, coords,tempCoords);

        // Put properties of each rotation into the array
        // NOTE: rotateMatrix turns tempCoords 90 degrees ANTI-clockwise each time it is called, which is why
        //       the rotations get filled in backwards (3, then 2, then 1)
        rotationProperties[0] = new TetrominoProperties(tempCoords, getMaxWidth(tempCoords), getMaxHeight(tempCoords),
                                                            getLeftMostX(tempCoords), getTopMostY(tempCoords));
        rotationProperties[3] = rotateMatrix(tempCoords);
        rotationProperties[2] = rotateMatrix(tempCoords);
        rotationProperties[1] = rotateMatrix(tempCoords);

        return rotationProperties;
    }

    /** Description: Rotates matrix, grabs the matrix properties and returns it using the
     *               wrapper class TetrominoProperties.
     */
    private static TetrominoProperties rotateMatrix(int[][] coords) {
        int matrixSize = coords.length;

        //Reverse every row
        for (int i = 0; i < matrixSize; i++) {
            int start = 0;
            int end = matrixSize - 1;
            while (start < end) {
                int temp = coords[i][start];
                coords[i][start] = coords[i][end];
                coords[i][end] = temp;

                start++;
                end--;
            }
        }
        //Transpose Matrix
        for (int i = 0; i < matrixSize; i++) {
            for (int j = i; j < matrixSize; j++) {
                int temp = coords[i][j];
                coords[i][j] = coords[j][i];
                coords[j][i] = temp;
            }
        }

        return new TetrominoProperties(coords, getMaxWidth(coords), getMaxHeight(coords),
                                        getLeftMostX(coords), getTopMostY(coords));
    }

    /** HELPER FUNCTIONS */
    private static int getMaxWidth(int[][] matrix) {
        int maxWidth = 0;

        //array that tracks to see which columns contain a 1
        int[] cellColumns = new int[matrix.length];

        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix.length; j++) {
                if(matrix[i][j] != 0) {
                    if (cellColumns[j] == 0) {
                        cellColumns[j] = 1;
                        maxWidth += matrix[i][j];
                    }

                }
            }
        }

        return maxWidth;
    }
    private static int getMaxHeight(int[][] matrix) {
        int maxHeight = 0;

        //array that tracks to see which rows contain a 1
        int[] cellRows = new int[matrix.length];

        for (int j = 0; j < matrix.length; j++) {
            for (int i = 0; i < matrix.length; i++) {
                if(matrix[i][j] != 0) {
                    if (cellRows[i] == 0) {
                        cellRows[i] = 1;
                        maxHeight += matrix[i][j];
                    }
                }
            }
        }

        return maxHeight;
    }
    private static int getLeftMostX(int[][] matrix) {
        for (int j = 0; j < matrix.length; j++) {
            for (int i = 0; i < matrix.length; i++) {
                if (matrix[i][j] == 1) {
                    return j;
                }
            }
        }

        return -1;
    }
    private static int getTopMostY(int[][] matrix) {
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix.length; j++) {
                if (matrix[i][j] == 1) {
                    return i;
                }
            }
        }

        return -1;
    }
    public static void clone2DSquareArray(int length, int[][] src, int[][] dest) {
        for (int i = 0; i < length; i++) {
            System.arraycopy(src[i], 0, dest[i], 0, length);
        }
    }
}

