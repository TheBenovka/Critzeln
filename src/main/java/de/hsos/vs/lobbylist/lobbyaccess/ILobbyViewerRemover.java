package de.hsos.vs.lobbylist.lobbyaccess;

import jakarta.websocket.Session;

public interface ILobbyViewerRemover {
    void removeLobby(String lobbyId);
}
