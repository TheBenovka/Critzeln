package de.hsos.vs.game.controller;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Die Config legt statische Werte für den GameRoom fest.
 * @author Louis Pelster
 */

public class GameConfig {
    protected static final int maxPlayer = 2;
    protected static final int numRounds = 2;
    protected static final int timePerDrawing = 10;

    protected static final ArrayList<String> dictionary =
            new ArrayList<>(Arrays.asList("Feuer", "Hund", "Katze", "Elefant", "Löwe", "Giraffe", "Tiger", "Pferd", "Krokodil"));
}
