package de.hsos.vs.lobbylist.model;

import de.hsos.vs.common.model.UserData;
import de.hsos.vs.lobbylist.lobbyaccess.ILobbyViewerBroadcaster;
import de.hsos.vs.lobbylist.lobbyaccess.ILobbyViewerRemover;
import de.hsos.vs.lobbylist.lobbyaccess.ILobbyViewerRegistry;
import jakarta.websocket.Session;
import org.apache.commons.lang3.tuple.ImmutablePair;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LobbyViewerManager implements ILobbyViewerRegistry, ILobbyViewerRemover {
    private static LobbyViewerManager lobbylistManager;

    private final Map<String, Lobby> lobbyMap = new ConcurrentHashMap<>();
    private ILobbyViewerBroadcaster lobbyBroadcaster;

    public static LobbyViewerManager getInstance() {
        if (lobbylistManager == null) {
            lobbylistManager = new LobbyViewerManager();
        }
        return lobbylistManager;
    }

    @Override
    public void addLobby(String key, Lobby lobby) {
        this.lobbyMap.put(key, lobby);
    }

    @Override
    public void addLobby(String lobbyId, String lobbyName, Session session, UserData owner) {
        Lobby lobby = new Lobby(lobbyId, lobbyName, owner, new ImmutablePair<>(session, owner));
        this.lobbyMap.put(lobbyId, lobby);
        this.lobbyBroadcaster.broadcastLobbyList();
    }

    @Override
    public void addPlayerToLobby(String lobbyId, Session session, UserData user) {
        this.lobbyMap.get(lobbyId).addPlayer(new ImmutablePair<>(session, user));
    }

    @Override
    public void registerBroadcaster(ILobbyViewerBroadcaster broadcaster) {
        this.lobbyBroadcaster = broadcaster;
    }

    @Override
    public void removeLobby(String lobbyId) {

        if (lobbyMap.containsKey(lobbyId)) {
            Lobby lobby = lobbyMap.get(lobbyId);
            lobbyMap.remove(lobby.getId());
            lobbyBroadcaster.broadcastLobbyList();
        }
    }

    @Override
    public Map<String, Lobby> getConstLobbyMap() {
        return Collections.unmodifiableMap(this.lobbyMap);
    }
}
