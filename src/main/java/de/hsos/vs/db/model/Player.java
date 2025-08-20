package de.hsos.vs.db.model;

public class Player {
    private String name;
    private String password;
    private int winCount;

    public Player() {
    }

    public Player(String name, String password) {
        this.name = name;
        this.password = password;
    }
    public String getName() {
        return name;
    }
    public String getPassword() {
        return password;
    }
    public int getWinCount() {
        return winCount;
    }
}
