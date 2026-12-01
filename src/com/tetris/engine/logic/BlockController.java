/**
 * File:        BlockController.java
 *
 * Author:      Simran Cheema
 * Date:        Summer 2024
 * Updated:     Winter 2026
 *
 * Summary of File:
 *      This file is a controller that has all block logic required for the game. It uses an eventDispatcher
 *      to pass information necessary into the GUI classes to draw movement onto the screen.
 *
 */

package com.tetris.engine.logic;

import com.tetris.engine.event.GameAreaEvent;
import com.tetris.engine.event.GameEventDispatcher;
import com.tetris.engine.event.HoldAreaEvent;
import com.tetris.engine.event.QueueAreaEvent;
import com.tetris.engine.model.board.Board;
import com.tetris.engine.model.tetrominoes.Rotation;
import com.tetris.engine.model.tetrominoes.Tetromino;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;

/** BlockController Class -- Block Controller which contains all block logic */
public class BlockController {

    //Initialize Variables - 'Mode' Controller
    private final GameEventDispatcher gameEventDispatcher;
    private final Board tetrisGrid;

    //Initialize Variables - Spawning blocks
    private final ArrayList<Tetromino.ShapeType> blockBag = new ArrayList<>();   //Shapes left in the current bag

    //Initialize Variables - Current Block Properties
    private Tetromino currentBlock;
    private int theoreticalDropY = 0;   //A variable to hold potential y coordinate for block on grid

    //Initialize Variables - Hold Area Properties
    private Tetromino heldBlock;
    private boolean switchBlock;    //A switch variable to ensure player only exchanges held block once

    //Initialize Variables - Queue Area Properties
    private final LinkedList<Tetromino> queuedBlocks = new LinkedList<>();

    /** CONSTRUCTOR -- Store 'Mode' Controller variables */
    public BlockController(GameEventDispatcher gameEventDispatcher, Board tetrisGrid) {
        this.gameEventDispatcher = gameEventDispatcher;
        this.tetrisGrid = tetrisGrid;
    }

    /** Description: Take the next shape out of the bag. When the bag is empty, put one of each shape
     *               back in and shuffle it (This is what guarantees every shape shows up once per 7 blocks).
     */
    private Tetromino.ShapeType takeFromBag() {
        if (blockBag.isEmpty()) {
            Collections.addAll(blockBag, Tetromino.ShapeType.values());

            Collections.shuffle(blockBag);
        }

        return blockBag.remove(blockBag.size() - 1);
    }

    /** GETTER METHODS */
    public Tetromino getCurrentBlock() {
        return this.currentBlock;
    }

    /** MOVE BLOCKS */
    public void moveBlockRight() {
        if (currentBlock == null) return;

        int newX = currentBlock.getX()+1;

        //Check for Collision when moving to the right
        if (tetrisGrid.checkBlockCollision(currentBlock.getTP(), newX, currentBlock.getY())) return;

        currentBlock.moveRight();
        updateDropPosition();

        gameEventDispatcher.dispatchEvent(new GameAreaEvent(this.currentBlock, this.theoreticalDropY));
    }
    public void moveBlockLeft() {
        if (currentBlock == null) return;

        int newX = currentBlock.getX() - 1;

        //Check for Collision when moving to the left
        if (tetrisGrid.checkBlockCollision(currentBlock.getTP(), newX, currentBlock.getY())) return;

        currentBlock.moveLeft();
        updateDropPosition();

        gameEventDispatcher.dispatchEvent(new GameAreaEvent(this.currentBlock, this.theoreticalDropY));
    }
    public void hardDrop() {
        if (currentBlock == null) return;

        int newY = currentBlock.getY()+1;

        //Check for Collision when dropping block
        while (!tetrisGrid.checkBlockCollision(currentBlock.getTP(), currentBlock.getX(), newY)) {
            currentBlock.moveDown();
            newY++;
        }
        gameEventDispatcher.dispatchEvent(new GameAreaEvent(this.currentBlock, this.theoreticalDropY));
    }
    public void softDrop() {
        moveBlockDown();
    }
    public void rotateBlock(Rotation direction) {
        if (currentBlock == null) return;

        tetrisGrid.tryRotate(currentBlock, direction);
        updateDropPosition();

        gameEventDispatcher.dispatchEvent(new GameAreaEvent(this.currentBlock, this.theoreticalDropY));
    }
    public void moveBlockDown() {
        if (currentBlock == null) return;

        if (!checkBottom()) {
            currentBlock.moveDown();
            gameEventDispatcher.dispatchEvent(new GameAreaEvent(this.currentBlock, this.theoreticalDropY));
        }
    }

    /** Description: Check if block has reached the bottom
     *  Return: True  - If reached the bottom (or if there is no current block)
     *          False - If block hasn't reached the bottom
     */
    public boolean checkBottom() {
        if (currentBlock == null) return true;

        int newY = currentBlock.getY() + 1;

        //Check for Collision when moving down
        if (tetrisGrid.checkBlockCollision(currentBlock.getTP(), currentBlock.getX(), newY)) {
            return true;
        }

        return false;
    }

    /** Description: Perform a collision check to find where the block will potentially drop and save the y value */
    public void updateDropPosition() {
        if (currentBlock == null) return;

        theoreticalDropY = currentBlock.getY() + 1;

        while (!tetrisGrid.checkBlockCollision(currentBlock.getTP(), currentBlock.getX(), theoreticalDropY)) {
            theoreticalDropY++;
        }

        theoreticalDropY--;
    }

    /** Description: Spawn the next block at the top of the board.
     *  Return: True  - If the new block has room
     *          False - If the new block overlaps blocks that are already on the board (the game is over)
     */
    public boolean spawnBlock() {
        switchBlock = true; //Reset switchBlock to potentially hold the next block
        theoreticalDropY = 0;

        if (queuedBlocks.isEmpty()) {
            //First block of the game: take the current block and fill up the queue with 3 blocks
            currentBlock = new Tetromino(takeFromBag());

            for (int i = 0; i < 3; i++) {
                Tetromino queuedBlock = new Tetromino(takeFromBag());

                gameEventDispatcher.dispatchEvent(new QueueAreaEvent(queuedBlock, false));
                queuedBlocks.add(queuedBlock);
            }
        } else {
            //Remove first block in queue
            currentBlock = queuedBlocks.poll();

            //Next Block to Queue
            Tetromino newBlock = new Tetromino(takeFromBag());

            //Update the queue in QueueArea
            gameEventDispatcher.dispatchEvent(new QueueAreaEvent(newBlock, true));

            //Add the block to the queue list
            queuedBlocks.add(newBlock);
        }

        currentBlock.spawn(tetrisGrid.getGridColumns());

        updateDropPosition();
        gameEventDispatcher.dispatchEvent(new GameAreaEvent(this.currentBlock, this.theoreticalDropY));

        //Game over if the new block is sitting on top of blocks that are already on the board
        return !tetrisGrid.checkBlockCollision(currentBlock.getTP(), currentBlock.getX(), currentBlock.getY());
    }

    /** Description: Hold the block (if no blocks are currently held) or switch held block with block on grid.
     *               Also checks to make sure that the player switches the block only once per new spawned block*/
    public void holdBlock() {
        if (currentBlock == null) return;

        //No block is being held yet
        if (heldBlock == null) {
            heldBlock = new Tetromino(currentBlock.getShapeType());

            gameEventDispatcher.dispatchEvent(new HoldAreaEvent(heldBlock));

            //Spawn a new block
            spawnBlock();

            switchBlock = false; //Cannot switch again until spawn new block

            gameEventDispatcher.dispatchEvent(new GameAreaEvent(this.currentBlock, this.theoreticalDropY));
            return;
        }

        //Check that player hasn't already switched a block
        if (switchBlock) {

            //Switch between holding block and block on grid
            Tetromino temp = new Tetromino(heldBlock.getShapeType());
            heldBlock = new Tetromino(currentBlock.getShapeType());
            currentBlock = temp;

            currentBlock.spawn(tetrisGrid.getGridColumns());

            switchBlock = false; //Cannot switch again until spawn new block

            gameEventDispatcher.dispatchEvent(new HoldAreaEvent(heldBlock));
        }

        updateDropPosition();
        gameEventDispatcher.dispatchEvent(new GameAreaEvent(this.currentBlock, this.theoreticalDropY));
    }

    /** Description: Checks to see if the block has landed (partly) above the top of the board, which ends the game */
    public boolean isBlockOutOfBounds() {
        if (currentBlock == null) return false;

        return tetrisGrid.isAboveBoard(currentBlock);
    }
}
