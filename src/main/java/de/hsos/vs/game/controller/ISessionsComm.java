package de.hsos.vs.game.controller;

import jakarta.websocket.Session;
import org.json.JSONObject;

import java.util.Collection;

/**
 * Interface für die Trennung der Kommunikation des GameRoom (Logik) mit den WebSocket Sessions
 * @author Louis Pelster
 */
public interface ISessionsComm {
    void send(Session session, String msg);

    void broadcast(Collection<Session> sessions, String msg);

    void broadcastExcept(Collection<Session> sessions, Session exclude, String msg);

    void logRequest(Session session, JSONObject request);
}
