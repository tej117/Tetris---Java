/**
 * File:        GameArea.java
 *
 * Author:      Simran Cheema
 * Date:        Summer 2023
 * Updated:     Winter 2026
 *
 * Summary of File:
 *      This file contains a JPanel Class called GameArea which draws the blocks falling, moving and landing.
 *      It also contains a private JPanel for the pause screen and some minor logic to set the pause screen.
 */

package com.tetris.engine.gui;

import com.tetris.engine.event.BlockSnapshot;
import com.tetris.engine.event.GameAreaEvent;
import com.tetris.engine.event.GameEvent;
import com.tetris.engine.event.GameEventListener;
import com.tetris.engine.model.board.Board;
import com.tetris.engine.model.tetrominoes.Tetromino;

import javax.swing.*;
import java.awt.*;

/** GameArea Class -- Create a Panel that displays the game */
public class GameArea extends JPanel implements GameEventListener {

    //Initialize Variables - Block Properties
    private BlockSnapshot block;
    private int theoreticalDropY;

    //Initialize Variables - Board Properties
    private Board tetrisGrid;
    private int gridCellSize;
    private int gridColumns;
    private int gridRows;

    //Initialize Variables - Pause Screen (MAYBE move to a Controller)
    private JPanel pauseScreen;

    /** CONSTRUCTOR -- Sets up the JPanel by defining size, border and the pause screen */
    public GameArea() {

        this.block = null;
        this.theoreticalDropY = 0;

        this.setPreferredSize(GameScreen.BOARD_PANEL_DIMENSION);
        this.setBorder(BorderFactory.createMatteBorder(2,2,2,2, Color.black));

        initPauseScreen();

        validate();
    }

    /** SETTER METHODS */
    private void setBlock(BlockSnapshot block) {
        this.block = block;
    }
    private void setTheoreticalDropY(int theoreticalDropY) {
        this.theoreticalDropY = theoreticalDropY;
    }

    /** Description: Pass in a Board and then store its size, and work out how many pixels each grid cell is */
    public void setBoardProperties(Board tetrisGrid) {
        this.tetrisGrid = tetrisGrid;
        gridColumns = tetrisGrid.getGridColumns();
        gridRows = tetrisGrid.getGridRows();
        gridCellSize = GameScreen.BOARD_PANEL_DIMENSION.width / gridColumns;
    }

    /** Description: Create the pause screen JPanel */
    public void initPauseScreen() {
        //Ensures that New JPanel is aligned on top of gameArea
        this.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false); //Required for the translucent background to paint correctly
        panel.setBackground(new Color(0,0,0,125));
        panel.setPreferredSize(GameScreen.BOARD_PANEL_DIMENSION);

        JLabel text = new JLabel("Paused", SwingConstants.CENTER);
        text.setForeground(Color.WHITE);

        panel.add(text);
        pauseScreen = panel;
    }

    /** Description: Displays the pause screen dependent on the pause state */
    public void setPauseScreen(boolean pauseState) {
        if (pauseState) {
            this.add(pauseScreen);
            this.repaint();
            this.revalidate();
        } else {
            this.remove(pauseScreen);
            this.revalidate();
            this.repaint();
        }
    }

    /** DRAW BLOCKS */
    private void drawBlock(Graphics g) {
        for (int row = block.getPointY(); row < block.getPointY()+block.getHeight(); row++) {
            for (int col = block.getPointX(); col < block.getPointX()+block.getWidth(); col++) {
                if (block.isFilled(row, col)) {
                    if (block.getX() + col >= 0 && block.getX() < gridColumns &&
                            (block.getY() + (row+1) > 0 && block.getY() < gridRows)) {
                        int x = (block.getX() + col) * gridCellSize;
                        int y = (block.getY() + row) * gridCellSize;

                        drawGridSquare(g, ShapeColours.get(block.getShapeType()), x, y);
                    }
                }
            }
        }
    }
    private void drawBackground(Graphics g) {
        for (int r = 0; r < gridRows; r++) {
            for (int c = 0; c < gridColumns; c++) {
                Tetromino.ShapeType shape = tetrisGrid.getBackgroundShape(r, c);

                if (shape != null) {
                    int x = c * gridCellSize;
                    int y = r * gridCellSize;

                    drawGridSquare(g, ShapeColours.get(shape), x, y);
                }
            }
        }

    }
    private void drawGridSquare(Graphics g, Color color, int x, int y) {
        g.setColor(color);
        g.fillRect(x, y, gridCellSize, gridCellSize);
        g.setColor(Color.black);
        g.drawRect(x, y, gridCellSize, gridCellSize);
    }
    private void drawTheoreticalDropPosition(Graphics g, int theoreticalDropY) {
        for (int row = block.getPointY(); row < block.getPointY()+block.getHeight(); row++) {
            for (int col = block.getPointX(); col < block.getPointX()+block.getWidth(); col++) {
                if (block.isFilled(row, col)) {
                    if (block.getX() + col >= 0 && block.getX() < gridColumns &&
                            (theoreticalDropY + (row+1) > 0 && theoreticalDropY < gridRows)) {
                        int x = (block.getX() + col) * gridCellSize;
                        int y = (theoreticalDropY + row) * gridCellSize;

                        drawGridSquare(g, Color.GRAY, x, y);
                    }
                }
            }
        }
    }

    //NOTE: Read up on paintComponent
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawBackground(g);
        if (this.block != null) {
            drawTheoreticalDropPosition(g, theoreticalDropY);
            drawBlock(g);
        }
    }

    //Listen for Event in Block Controller
    @Override
    public void onEvent(GameEvent event) {
        if (event instanceof GameAreaEvent) {
            GameAreaEvent gameAreaEvent = (GameAreaEvent) event;

            //Update the block in game area
            setBlock(gameAreaEvent.getBlock());
            //Update the theoreticalDropY position
            setTheoreticalDropY(gameAreaEvent.getTheoreticalDropY());
            //repaint the screen
            this.repaint();
        }
    }
}
