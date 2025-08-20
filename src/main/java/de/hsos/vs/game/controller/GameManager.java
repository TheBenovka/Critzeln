package de.hsos.vs.game.controller;

import de.hsos.vs.common.model.UserData;
import de.hsos.vs.lobbylist.lobbyaccess.ILobbyViewerRemover;
import de.hsos.vs.lobbylist.model.LobbyViewerManager;
import jakarta.websocket.Session;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
/**
 * Der GameManager verwaltet alle {@link GameRoom}-Instanzen.
 * <p>
 * Zentrale Steuerungseinheit für das
 * Erstellen, Beitreten, Verlassen und Verwalten von Spielräumen
 * Er wird serverseitig verwendet, um WebSocket-Sitzungen
 * mit den jeweiligen Spielräumen zu verbinden und Nachrichten
 * an den passenden GameRoom weiterzuleiten.
 * @author Louis Pelster
 */
public class GameManager {

    private static final Map<String, GameRoom> currGameRooms = new ConcurrentHashMap<>();

    public GameManager() {
    }

    public static void joinRoom(String roomId, Session session, UserData userData){

        GameRoom gameRoom = currGameRooms.get(roomId);
        if(gameRoom != null) {
            gameRoom.addPlayer(session, userData);
        }else{
            currGameRooms.put(roomId, new GameRoom(roomId, "roomNotFound", GameConfig.maxPlayer, GameConfig.numRounds, GameConfig.timePerDrawing, GameConfig.dictionary));
            gameRoom = currGameRooms.get(roomId);
            gameRoom.addPlayer(session, userData);
        }
    }
    public static void leaveRoom(String roomId, Session session){
        GameRoom room = currGameRooms.get(roomId);
        if (room != null) {
            room.removePlayer(session);
            if (room.isEmpty()) {
                currGameRooms.remove(roomId);
                ILobbyViewerRemover lobbyViewerRemover = LobbyViewerManager.getInstance();
                lobbyViewerRemover.removeLobby(roomId);
            }
        }
    }

    public static void handleMessage(String roomId, Session sender, String msg){
        GameRoom room = currGameRooms.get(roomId);
        if (room != null) {
            room.handleMessage(sender, msg);
        }
    }
}
