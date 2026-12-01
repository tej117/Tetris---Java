/**
 * File:        GameData.java
 *
 * Author:      Simran Cheema
 * Date:        Summer 2024
 * Updated:     Winter 2026
 *
 * Summary of File:
 *      This file contains code which tracks current game data and the rules for scoring and levelling up.
 *      The GameData object is created everytime a new game is started, which happens in the MarathonController.
 *
 */

package com.tetris.engine;

public class GameData {

    //Initialize Variables
    private int score;
    private int level;
    private int currentLines;
    private int combo;
    private final int levelCounter = 10;

    //Initialize Static Variables - Points for each type of clear (multiplied by the level)
    private final static int SINGLE_SCORE = 80;
    private final static int DOUBLE_SCORE = 200;
    private final static int TRIPLE_SCORE = 600;
    private final static int TETRIS_SCORE = 2400;
    private final static int PERFECT_CLEAR_SCORE = 7600;

    private int gameSpeed = 1000;
    private final int speedupPerLevel = 20; //5%

    /** Constructor - Initialize Game Data */
    public GameData() {
        this.score = 0;
        this.level = 1;
        this.currentLines = 0;
        this.combo = 0;
    }

    /**  GETTER METHODS */
    public int getScore() {
        return this.score;
    }
    public int getLevel() {
        return this.level;
    }
    public int getGameSpeed() {
        return this.gameSpeed;
    }

    /** Description: Add the score for the lines that were just cleared.
     *  Parameters:  int linesCleared ---------- Number of lines cleared by the block that just landed
     *               boolean perfectClear ------ True if the board is completely empty after clearing
     *  Return:      Name of the clear ("Single", "Double", ...) or an empty String if no lines were cleared
     */
    public String addClearedLines(int linesCleared, boolean perfectClear) {
        currentLines += linesCleared;

        if (linesCleared > 0 && perfectClear) {
            score += PERFECT_CLEAR_SCORE*(level+combo);
            return "Perfect Clear";
        }

        switch(linesCleared) {
            case 1: { // Single
                score += SINGLE_SCORE*(level+combo);
                return "Single";
            }
            case 2: { // Double
                score += DOUBLE_SCORE*(level+combo);
                return "Double";
            }
            case 3: { // Triple
                score += TRIPLE_SCORE*(level+combo);
                return "Triple";
            }
            case 4: { //Tetris
                score += TETRIS_SCORE*(level+combo);
                return "Tetris!";
            }
        }

        //Calculate Combo -- Try to Improve this by looking at other games
//            if (linesCleared > 0) {
//                combo++;
//            } else {
//                combo = 0;
//            }

        return "";
    }

    /** Description: Level up (and speed up the game) if enough lines have been cleared.
     *  Return:      True if the level went up
     */
    public boolean checkLevelUp() {
        if (currentLines >= levelCounter) {
            level++;
            gameSpeed -= gameSpeed/speedupPerLevel; //Speedup by 5%
            currentLines -= levelCounter; //Carry over any extra lines
            return true;
        }

        return false;
    }
}
