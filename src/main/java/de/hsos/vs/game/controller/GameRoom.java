package de.hsos.vs.game.controller;

import de.hsos.vs.common.model.UserData;
import de.hsos.vs.common.util.TokenStorage;
import de.hsos.vs.game.util.JsonMsgBuilder;
import de.hsos.vs.game.model.Player;
import de.hsos.vs.lobbylist.lobbyaccess.ILobbyViewerRemover;
import de.hsos.vs.lobbylist.model.LobbyViewerManager;
import jakarta.websocket.Session;
import org.apache.catalina.User;
import org.json.JSONObject;

import java.util.*;
import java.util.concurrent.*;

/**
 * Die Klasse beeinhaltet die SpielLogik und nutzt die {@link GameLogicThread} für eine
 * seperate Thread Verarbeitung der SpielLogik.
 * <p>
 * Klasse hält neben Teil Logik des GameRoom Spiels auch die gesamten Spiel Eigenschaften.
 * Logik, die hier nicht implementiert ist, wird an den {@link GameLogicThread} weiter delegiert.
 * Klasse hölt eine ISessionsComm Instanz um Daten an eine, eine Menge oder alle Spieler Sessions weiterzugeben.
 * @author Louis Pelster
 */

public class GameRoom {
    private TokenStorage tokenStorage = TokenStorage.getInstance();
    private final String roomId;
    private final String name;
    final int maxPlayers;
    final int numRounds;
    final int timePerDrawing;
    private final Map<Session, Player> playersSessions = new ConcurrentHashMap<>();
    final ArrayList<String> dictionary;
    final JsonMsgBuilder jsonMsgBuilder = new JsonMsgBuilder();

    private final ISessionsComm sessionsComm;
    private GameLogicThread gameLogicThread;

    public GameRoom(String roomId, String name, int maxPlayer, int numRounds, int timePerDrawing, ArrayList<String> dictionary) {
        this.roomId = roomId;
        this.name = name;
        this.maxPlayers = maxPlayer;
        this.numRounds = numRounds;
        this.timePerDrawing = timePerDrawing;
        this.dictionary = dictionary;

        System.out.println("starte GameRoom" + name);
        this.sessionsComm = new WebSocketDistributor();
    }

    protected ISessionsComm getSessionsComm() { return sessionsComm; }
    public Map<Session, Player> getParticipantsSessions() {
        return playersSessions;
    }

    public synchronized void addPlayer(Session session, UserData userData){
        //TODO: Sessions Spieler Namen
        Player player =  new Player(userData);
        playersSessions.put(session, player);
        sendGameRoomSettings(session);
        broadcastPlayerList();

        if (playersSessions.size() == this.maxPlayers) {
            ILobbyViewerRemover lobbyViewerRemover = LobbyViewerManager.getInstance();
            lobbyViewerRemover.removeLobby(roomId);
            startGame();
        }
    }

    public synchronized void removePlayer(Session session){
        tokenStorage.markTokenAsClosed(playersSessions.get(session).getData().getToken());
        playersSessions.remove(session);
        broadcastPlayerList();

        if (gameLogicThread != null) {
            gameLogicThread.handlePlayerDisconnect(session);
        }
    }

    public void handleMessage(Session sender, String msg) {
        sessionsComm.logRequest(sender, new JSONObject(msg));
        if (gameLogicThread != null) {
            gameLogicThread.handleClientMessage(sender, msg);
        }
    }

    private void startGame() {
        gameLogicThread = new GameLogicThread(this, dictionary);
        new Thread(gameLogicThread).start();
    }

    public void broadcast(String msg) {
        this.sessionsComm.broadcast(playersSessions.keySet(), msg);
    }

    public void broadcastExcept(Session exclude, String msg) {
        this.sessionsComm.broadcastExcept(playersSessions.keySet(), exclude, msg);
    }

    public void broadcastPlayerList() {
        broadcast(jsonMsgBuilder.userList(playersSessions.values()));
    }

    protected Map<Session, Player> getPlayersSessions() {
        return this.playersSessions;
    }

    private void sendGameRoomSettings(Session session){
        this.sessionsComm.send(session,
                jsonMsgBuilder.gameRoomSettings("GMSETTINGS", name,
                        playersSessions.size(), numRounds, timePerDrawing,
                        playersSessions.get(session).getName())
        );
    }

    protected boolean isEmpty(){
        return playersSessions.isEmpty();
    }
}
