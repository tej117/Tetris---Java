/**
 * File:        HoldAreaEvent.java
 *
 * Author:      Simran Cheema
 * Date:        Summer 2024
 *
 * Summary of File:
 *      This file is the event for the HoldArea. It contains the information that the HoldArea requires
 *      from the block controller. Used to communicate between BlockController and HoldArea.
 *
 */

package com.tetris.engine.event;

import com.tetris.engine.model.tetrominoes.Tetromino;

/** HoldAreaEvent Class -- GameEvent for HoldArea  */
public class HoldAreaEvent extends GameEvent {

    //Initialize Variables
    private final BlockSnapshot heldBlock;

    /** CONSTRUCTOR */
    public HoldAreaEvent(Tetromino heldBlock) {
        this.heldBlock = new BlockSnapshot(heldBlock);
    }

    /** GETTER METHODS */
    public BlockSnapshot getBlock() {
        return this.heldBlock;
    }
}
