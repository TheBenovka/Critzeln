package de.hsos.vs.game.model;

import de.hsos.vs.common.model.UserData;
/**
 * Spieler Klasse hält die Daten des Spielers. Die UserData Variable ist die Schnittstelle zur Datenbank.
 * @author Louis Pelster
 */
public class Player {
    private UserData data;
    private int score;
    private boolean hasDrawed;

    public Player(UserData data) {
        this.data = data;
        this.score = 0; //default score
        this.hasDrawed = false;
    }
    public String getName() {
        return data.getName();
    }
    public int getScore() {
        return score;
    }

    public void addScore(int score) {
        this.score += score;
    }

    public UserData getData() {
        return this.data;
    }
}

