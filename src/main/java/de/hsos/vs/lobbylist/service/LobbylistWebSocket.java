package de.hsos.vs.lobbylist.service;

import de.hsos.vs.common.util.TokenStorage;
import de.hsos.vs.common.model.UserData;
import de.hsos.vs.lobbylist.lobbyaccess.ILobbyViewerBroadcaster;
import de.hsos.vs.lobbylist.lobbyaccess.ILobbyViewerRegistry;
import de.hsos.vs.lobbylist.model.LobbyViewerManager;
import de.hsos.vs.lobbylist.util.IJsonMsgBuilder;
import de.hsos.vs.lobbylist.util.JsonMsgBuilder;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.json.JSONObject;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/LobbylistSocket")
public class LobbylistWebSocket implements ILobbyViewerBroadcaster {
    private static final Map<Session, UserData> authenticatedUsers = new ConcurrentHashMap<>();
    private ILobbyViewerRegistry lobbyRegistry;
    private static final IJsonMsgBuilder jsonMsgBuilder = new JsonMsgBuilder();
    private static final TokenStorage tokenStorage = TokenStorage.getInstance();

    @OnOpen
    public void onOpen(Session session) {
        System.out.println("LobbylistSocket verbunden mit Session: " + session.getId());
        if (lobbyRegistry == null) {
            lobbyRegistry  = LobbyViewerManager.getInstance();
            lobbyRegistry.registerBroadcaster(this);
        }
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        JSONObject request = new JSONObject(message);
        this.logRequest(session, request);

        String type = request.optString("type");

        if (!authenticatedUsers.containsKey(session)) {
            if ("auth_request".equals(type)) {
                handleAuth(session, request);
            } else {
                try {
                    session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Nicht authentifiziert"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            return;
        }

        switch (type) {
            case "create_lobby" -> handleCreateLobby(session, request);
            case "join_lobby" -> handleJoinLobby(session, request);
            case "logout" -> handleLogout(session);
            default -> this.send(session, jsonMsgBuilder.error("Unbekannter Nachrichtentyp"));
        }

    }

    private void handleLogout(Session session) {
        //TokenStorage.invalidateToken(authenticatedUsers.get(session).getToken());
        authenticatedUsers.remove(session);
        try {
            session.close(new CloseReason(CloseReason.CloseCodes.NORMAL_CLOSURE, "Ausgeloggt"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void handleJoinLobby(Session session, JSONObject request) {
        String lobbyId = request.optString("lobbyId");
        if (!lobbyRegistry.getConstLobbyMap().containsKey(lobbyId)) {
            send(session, jsonMsgBuilder.error("Lobby nicht gefunden"));
            return;
        }
        this.lobbyRegistry.addPlayerToLobby(lobbyId, session, authenticatedUsers.get(session));
        this.send(session, jsonMsgBuilder.success("joined_lobby", "Lobby beigetreten", lobbyId));
    }

    private void send(Session session, JSONObject response) {
        this.logResponse(session, response);
        if (session.isOpen()) {
            try {
                session.getBasicRemote().sendText(response.toString());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void handleCreateLobby(Session session, JSONObject request) {
        String lobbyName = request.optString("name");
        String lobbyId = UUID.randomUUID().toString();

        String token = UUID.randomUUID().toString();
        tokenStorage.storeToken(authenticatedUsers.get(session).getName(), token);

        this.lobbyRegistry.addLobby(lobbyId, lobbyName, session, authenticatedUsers.get(session));

        JSONObject response = jsonMsgBuilder.handleCreateLobbyMsg(lobbyId, authenticatedUsers.get(session), token);
        this.send(session, response);
    }

    @OnClose
    public void onClose(Session session) {
        UserData user = authenticatedUsers.remove(session);
        if (user != null) {
            tokenStorage.markTokenAsClosed(user.getToken());
        }
        System.out.println("Verbindung: " + session + " geschlossen");
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("Session errror on Session "
                + session.getId() + "\n"
                + throwable.getMessage());
    }

    private void sendInitialLobbylist(Session session) {
        JSONObject msg = jsonMsgBuilder.initialLobbyListMsg(lobbyRegistry);
        this.send(session, msg);
    }

    @Override
    public void broadcastLobbyList() {
        for (Session session : authenticatedUsers.keySet()) {
            sendInitialLobbylist(session);
        }
    }

    private void handleAuth(Session session, JSONObject request) {
        String token = request.optString("token");
        String name = request.optString("name");
        if (!tokenStorage.isTokenValid(token, name)) {
            this.send(session, jsonMsgBuilder.error("Token ungültig"));
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Ungültiger Token"));
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        UserData user = tokenStorage.getUserData(token);
        authenticatedUsers.put(session, user);
        JSONObject response = jsonMsgBuilder.success("auth_response", "Authentifiziert");
        this.send(session, response);
        this.sendInitialLobbylist(session);
    }

    private void logRequest(Session session, JSONObject request) {
        System.out.println("[IN] "
            + "[" + session.getId() + "]"
            + request.toString());
    }

    private void logResponse(Session session, JSONObject response) {
        System.out.println("[OUT] "
                + "[" + session.getId() + "]"
                + response.toString());
    }

    public static Map<Session, UserData> getAuthenticatedUsers() {
        return authenticatedUsers;
    }
}