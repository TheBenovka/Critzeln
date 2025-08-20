package de.hsos.vs.game.service;

import de.hsos.vs.common.util.TokenStorage;
import de.hsos.vs.game.controller.GameManager;
import de.hsos.vs.game.controller.ISessionsComm;
import de.hsos.vs.game.controller.WebSocketDistributor;
import de.hsos.vs.game.util.JsonMsgBuilder;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.json.JSONObject;

import java.io.IOException;

/**
 * WebSocket-Endpunkt für die Kommunikation zu einem GameRoom.
 * Jeder Client verbindet sich über eine URL der Form
 * {@code /socketGameRoom/{roomId}} und erhält so eine WebSocket-Session
 * für den angegebenen Spielraum.
 * @author Louis Pelster, Benjamin Schwab
 */
@ServerEndpoint("/socketGameRoom/{roomId}")
public class WebSocketGameRoom {
    private static final TokenStorage tokenStorage = TokenStorage.getInstance();
    private final JsonMsgBuilder jsonMsgBuilder = new JsonMsgBuilder();
    private final ISessionsComm sessionsComm = new WebSocketDistributor();

    @OnOpen
    public void onOpen(Session session, @PathParam("roomId") String roomId) throws IOException {

    }

    @OnClose
    public void onClose(Session session, @PathParam("roomId") String roomId) throws IOException {
        GameManager.leaveRoom(roomId, session);
    }

    @OnMessage
    public void onMessage(String msg, Session session, @PathParam("roomId") String roomId) throws IOException {
        JSONObject request = new JSONObject(msg);
        String type = request.optString("type");
        String token = request.optString("token");
        String name = request.optString("name");

        if ("auth_request".equals(type)) {
            if (!tokenStorage.isTokenValid(token, name)) {
                this.sessionsComm.send(session, jsonMsgBuilder.error("Token ungültig"));
                try {
                    session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Ungültiger Token"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return;
            }
            GameManager.joinRoom(roomId, session, tokenStorage.getUserData(token));
        }

        GameManager.handleMessage(roomId, session, msg);
    }
}