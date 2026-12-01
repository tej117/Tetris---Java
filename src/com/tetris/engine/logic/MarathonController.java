/**
 * File:        MarathonController.java
 *
 * Author:      Simran Cheema
 * Date:        Summer 2024
 * Updated:     Winter 2026
 *
 * Summary of File:
 *      This file is a controller specifically for the Marathon mode. It essentially creates everything
 *      that is required for the game to start. -- GameScreen, BlockController, EventDispatcher, etc.
 *
 */

package com.tetris.engine.logic;

import com.tetris.engine.GameData;
import com.tetris.engine.GameLoop;
import com.tetris.engine.event.GameEventDispatcher;
import com.tetris.engine.gui.GameArea;
import com.tetris.engine.gui.GameScreen;
import com.tetris.engine.gui.HoldArea;
import com.tetris.engine.gui.QueueArea;
import com.tetris.engine.model.board.Board;
import com.tetris.engine.model.tetrominoes.Rotation;

import javax.swing.*;
import java.awt.event.ActionEvent;

/** MarathonController Class -- Game Mode Controller which sets up everything and then starts the game */
public class MarathonController {

    //Initialize Variables - JPanels
    private final GameScreen gameScreen;
    private final GameArea gameArea;
    private final HoldArea holdArea;
    private final QueueArea queueArea;

    //Initialize Variables - Game Data
    private final GameData gameData;

    //Initialize Variables - Other Controllers
    private final BlockController blockController;

    //Initialize Variables - Game Loop
    private GameLoop gameLoop;

    //Initialize Variables - Event Dispatcher
    private final GameEventDispatcher gameEventDispatcher;

    //Initialize Variables - Tetris Grid
    private Board tetrisGrid;

    //Initialize Variables - Game States
    private boolean pauseState = false;

    /** CONSTRUCTOR -- Sets up Game and starts the game */
    public MarathonController () {
        //Create the Event Dispatcher
        gameEventDispatcher = new GameEventDispatcher();

        //Set up game screen
        this.gameScreen = new GameScreen();
        this.gameArea = gameScreen.getGameArea();
        this.holdArea = gameScreen.getHoldArea();
        this.queueArea = gameScreen.getQueueArea();

        //GameData
        this.gameData = new GameData();

        //Default InputMap in GameArea only works if gameArea JPanel has focus
        this.gameArea.setFocusable(true);
        this.gameArea.requestFocusInWindow();
        //Set up buttons for the game
        initControls();

        //Construct initial state of Tetris Grid
        this.initTetrisGrid();

        //Create a Block Controller
        this.blockController = new BlockController(gameEventDispatcher, tetrisGrid);

        //Register event listeners
        gameEventDispatcher.addListener(gameArea);
        gameEventDispatcher.addListener(holdArea);
        gameEventDispatcher.addListener(queueArea);

        //Begin game loop
        this.startGame(this.gameScreen);
    }

    /** Description: The block controls should do nothing while the game is paused or after it is over */
    private boolean isInputBlocked() {
        return pauseState || gameLoop.isGameOver();
    }

    /** Description: Set up keyboard buttons by defining certain buttons with actions */
    private void initControls() {
        //LOOK INTO inputMap and ActionMap
        InputMap im = this.gameArea.getInputMap();
        ActionMap am = this.gameArea.getActionMap();

        im.put(KeyStroke.getKeyStroke("RIGHT"), "right");
        im.put(KeyStroke.getKeyStroke("LEFT"), "left");
        im.put(KeyStroke.getKeyStroke("SPACE"), "space");
        im.put(KeyStroke.getKeyStroke("Z"), "z");
        im.put(KeyStroke.getKeyStroke("X"), "x");
        im.put(KeyStroke.getKeyStroke("C"), "c");
        im.put(KeyStroke.getKeyStroke("DOWN"), "down");
        im.put(KeyStroke.getKeyStroke("P"), "p");

        am.put("right", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isInputBlocked()) return;
                blockController.moveBlockRight();
            }
        });
        am.put("left", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isInputBlocked()) return;
                blockController.moveBlockLeft();
            }
        });
        am.put("space", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isInputBlocked()) return;
                blockController.hardDrop();
                gameLoop.lockBlock(); //Lock the block instantly instead of waiting for the next tick
            }
        });
        am.put("z", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isInputBlocked()) return;
                blockController.rotateBlock(Rotation.COUNTER_CLOCKWISE);
            }
        });
        am.put("x", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isInputBlocked()) return;
                blockController.rotateBlock(Rotation.CLOCKWISE);
            }
        });
        am.put("c", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isInputBlocked()) return;
                blockController.holdBlock();
            }
        });
        am.put("down", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isInputBlocked()) return;
                blockController.softDrop();
            }
        });
        am.put("p", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (gameLoop.isGameOver()) return;

                if (!pauseState) {
                    pauseState = true;
                    gameLoop.pause();
                } else {
                    pauseState = false;
                    gameLoop.resume();
                }
                gameArea.setPauseScreen(pauseState);
            }
        });
    }

    /** Description: Initialize variables related to Tetris grid */
    public void initTetrisGrid() {
        tetrisGrid = new Board();
        gameArea.setBoardProperties(tetrisGrid);
    }

    /**
     * Description: Create the game loop (a Swing Timer) and start it
     * Parameters:  GameScreen gs ---- Gets passed into GameLoop
     */
    public void startGame(GameScreen gs) {
        gameLoop = new GameLoop(this, gs, this.blockController, this.gameData);
        gameLoop.start();
    }

    /** UPDATE GAMESCREEN (The numbers themselves are tracked in GameData by the GameLoop) */
    public void updateScore(int score) {
        this.gameScreen.updateScore(score);
    }
    public void updateLevel(int level) {
        this.gameScreen.updateLevel(level);
    }
    public void updateLinesCleared(String type) {
        this.gameScreen.updateLinesCleared(type);
    }

    /** Description: Clear completed lines */
    public int clearLines() {
        return this.tetrisGrid.clearLines();
    }

    /** Description: Check if the board is completely empty (used for a Perfect Clear) */
    public boolean isBoardEmpty() {
        return this.tetrisGrid.isEmpty();
    }

    /** Description: Push block to background using method in board AKA UPDATE BOARD STATE*/
    public void moveBlockToBackground() {
        tetrisGrid.moveBlockToBackground(blockController.getCurrentBlock());
    }
}
