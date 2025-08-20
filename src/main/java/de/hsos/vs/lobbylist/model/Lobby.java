package de.hsos.vs.lobbylist.model;

import de.hsos.vs.common.model.UserData;
import jakarta.websocket.Session;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;

public class Lobby {
    String name;
    String id;
    UserData owner;
    private List<Pair<Session, UserData>> players = new ArrayList<>();
    public Lobby(String id, String lobbyName, UserData owner, Pair<Session,UserData> player) {
        this.id = id;
        this.owner = owner;
        this.addPlayer(player);
        this.name = lobbyName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public UserData getOwner() {
        return owner;
    }

    public void setOwner(UserData owner) {
        this.owner = owner;
    }

    public void setPlayers(List<Pair<Session, UserData>> players) {
        this.players = players;
    }

    public List<Pair<Session, UserData>> getPlayers() {
        return this.players;
    }

    public void addPlayer(Pair<Session, UserData> player) {
        this.players.add(player);
    }
}
