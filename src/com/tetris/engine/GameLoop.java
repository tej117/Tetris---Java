/**
 * File:        GameLoop.java
 *
 * Author:      Simran Cheema
 * Date:        Winter 2026
 * Updated:     Winter 2026
 *
 * Summary of File:
 *      This file contains code which runs the game loop. The GameLoop class uses a Swing Timer so that
 *      every game tick (gravity, locking blocks, scoring) runs on the same thread as the GUI and the
 *      keyboard controls. This means that no two things can change the game at the same time.
 *
 */

package com.tetris.engine;

import com.tetris.engine.gui.*;
import com.tetris.engine.logic.BlockController;
import com.tetris.engine.logic.MarathonController;

import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** GameLoop Class -- Timer which runs the game loop */
public class GameLoop {

    //Initialize Variables
    private final GameScreen gs;
    private final MarathonController mc;
    private final BlockController bc;
    private final GameData gd;
    private final Timer timer;

    private int linesClearedTimer = 1;
    private boolean gameOver = false;

    /** Constructor - Grab Game Objects and create the Timer (the Timer calls tick() every gameSpeed) */
    public GameLoop(MarathonController mc, GameScreen gs, BlockController bc, GameData gd) {
        this.mc = mc;
        this.bc = bc;
        this.gs = gs;
        this.gd = gd;

        this.timer = new Timer(gd.getGameSpeed(), new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tick();
            }
        });
    }

    /** GETTER METHODS */
    public boolean isGameOver() {
        return gameOver;
    }

    /** Description: Spawn the first block and start the timer */
    public void start() {
        bc.spawnBlock();
        timer.start();
    }

    /** Description: Stop / continue the timer when the game gets paused / un-paused */
    public void pause() {
        timer.stop();
    }
    public void resume() {
        if (!gameOver) timer.start();
    }

    /** Description: One step of the game (runs every time the Timer fires). Move the block down one row,
     *               or lock it if it has reached the bottom */
    private void tick() {
        if (!bc.checkBottom()) {
            bc.moveBlockDown();

            if (linesClearedTimer == 0) mc.updateLinesCleared("");
            else linesClearedTimer--;
        } else {
            lockBlock();
        }
    }

    /** Description: Lock the current block in place, update the score and level, then spawn the next block.
     *               Also called by the hard drop so that the block locks instantly. */
    public void lockBlock() {
        if (gameOver) return;

        //Game is over if the block landed (partly) above the top of the board
        if(bc.isBlockOutOfBounds()) {
            endGame();
            return;
        }

        mc.moveBlockToBackground();

        //Update Score
        int linesCleared = mc.clearLines();
        linesClearedTimer = 1;

        String clearType = gd.addClearedLines(linesCleared, mc.isBoardEmpty());
        if (!clearType.equals("")) {
            mc.updateLinesCleared(clearType);
            System.out.println(clearType);
        }

        mc.updateScore(gd.getScore());

        //Update Level
        if (gd.checkLevelUp()) {
            mc.updateLevel(gd.getLevel());
            timer.setDelay(gd.getGameSpeed());
        }

        //Spawn the next block. Game is over if there is no room for it on the board
        if (!bc.spawnBlock()) {
            endGame();
            return;
        }

        //Give the new block a full tick before it starts falling
        timer.restart();
    }

    /** Description: Stop the game and show the game over screen */
    private void endGame() {
        gameOver = true;
        timer.stop();
        gs.displayGameOverScreen();
        System.out.println("Game Over");
    }
}
