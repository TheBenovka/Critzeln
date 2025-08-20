package de.hsos.vs.login.service;

import de.hsos.vs.login.util.JsonMsgBuilder;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@ServerEndpoint(value = "/LoginSocket")
public class LoginWebSocket {
    private static final Set<Session> sessions = Collections.synchronizedSet(new HashSet<>());
    private static final JsonMsgBuilder msgBuilder = new JsonMsgBuilder();

    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
        System.out.println("WebSocket geöffnet: " + session.getId());
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
        System.out.println("WebSocket geschlossen: " + session.getId());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println(session + ": " + message);
        JSONObject response = new JSONObject();

        JSONObject request = new JSONObject(message);
        String type = request.getString("type");

        switch (type) {
            case "login" -> {
                response = msgBuilder.verifyLogin(request.getString("username"), request.getString("password"));
            }
            case "register" -> {
                response = msgBuilder.register(request.getString("username"), request.getString("password"));
            }
        }

        try {
            session.getBasicRemote().sendText(response.toString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @OnError
    public void onError(Session session, Throwable t) {
        System.err.println("WebSocket Fehler für Session " + session.getId() + ": " + t.getMessage());
    }
}