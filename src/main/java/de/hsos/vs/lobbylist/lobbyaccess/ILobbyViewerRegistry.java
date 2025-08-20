package de.hsos.vs.lobbylist.lobbyaccess;

import de.hsos.vs.common.model.UserData;
import de.hsos.vs.lobbylist.model.Lobby;
import jakarta.websocket.Session;

import java.util.Map;

public interface ILobbyViewerRegistry {
    void addLobby(String key, Lobby lobby);
    void addLobby(String lobbyId, String lobbyName, Session session, UserData owner);
    void addPlayerToLobby(String lobbyId, Session session, UserData user);
    void registerBroadcaster(ILobbyViewerBroadcaster broadcaster);
    Map<String, Lobby> getConstLobbyMap();
}
