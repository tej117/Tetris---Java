/**
 * File:        GameController.java
 *
 * Author:      Simran Cheema
 * Date:        Summer 2024
 * Updated:     Winter 2026
 *
 * Summary of File:
 *      This file is a controller that essentially controls which game mode to select. For now there is no
 *      home screen, so it starts Marathon mode straight away.
 *
 */

package com.tetris.engine.logic;

/** GameController Class -- Controls the game modes */
public class GameController {

    public GameController () {
        MarathonController MC = new MarathonController();
    }
}
