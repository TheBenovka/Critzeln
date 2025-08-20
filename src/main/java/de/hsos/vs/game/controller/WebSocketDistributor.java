package de.hsos.vs.game.controller;

import jakarta.websocket.Session;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Collection;

/**
 * Die Klasse ist die WebSocket Implementiertung des {@link ISessionsComm}
 * Interfaces für die Kommunikation mit den Spieler WebSocket Verbindungen.
 * Methoden haben
 * </p>
 *  *
 *  * <h2>Hauptfunktionen:</h2>
 *  * <ul>
 *  *   <li>Versenden einer Nachricht an eine einzelne WebSocket-Session</li>
 *  *   <li>Broadcast an alle verbundenen Sessions</li>
 *  *   <li>Broadcast an alle verbundenen Sessions außer einer bestimmten</li>
 *  *   <li>Logging der Ein- und Ausgaben im JSON-Format</li>
 *  * </ul>
 *  *
 *  * <p>
 *  * Fehler beim Senden einer Nachricht (z. B. durch eine geschlossene Verbindung)
 *  * werden abgefangen und als Fehlermeldung in der Konsole ausgegeben.
 *  * </p>
 * @author Louis Pelster
 */
public class WebSocketDistributor implements ISessionsComm {

    @Override
    public void send(Session session, String msg) {
        logResponse(session, new JSONObject(msg));
        System.out.println("send: " + msg);
        try{
            session.getBasicRemote().sendText(msg);
        }catch (Exception e){
            System.err.println(e.getMessage());
        }
    }

    @Override
    public void broadcast(Collection<Session> sessions, String msg) {
        System.out.println("broadcast: " + msg);
        for (Session s : sessions) {
            logResponse(s, new JSONObject(msg));
            try {
                s.getBasicRemote().sendText(msg);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    @Override
    public void broadcastExcept(Collection<Session> sessions, Session exclude, String msg) {
        for (Session s : sessions) {
            logResponse(s, new JSONObject(msg));
            if (!s.equals(exclude)) {
                try {
                    s.getBasicRemote().sendText(msg);
                } catch (IOException e) {
                    System.err.println(e.getMessage());
                }
            }
        }
    }

    private void logResponse(Session session, JSONObject response) {
        System.out.println("[OUT] "
                + "[" + session.getId() + "]"
                + response.toString());
    }

    public void logRequest(Session session, JSONObject request) {
        System.out.println("[IN] "
                + "[" + session.getId() + "]"
                + request.toString());
    }
}

