package de.hsos.vs.game.controller;

import de.hsos.vs.game.util.JsonMsgBuilder;
import de.hsos.vs.game.model.Player;
import de.hsos.vs.grpc.PlayerProto;
import de.hsos.vs.grpc.PlayerServiceGrpc;
import de.hsos.vs.login.grpc.DBGrpcClient;
import jakarta.websocket.Session;
import org.json.JSONObject;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
/**
 * Die Klasse arbeitet als seperater Logic Thread für den {@link GameRoom}.
 * <p>
 * Klasse hält eigentliche Logik des GameRooms. Dabei wird eine Instanz vom GameRoom genutzt.
 * Die Logik des Spiels (also die jeweiligen Methoden) laufen in der run() Thread Methode um einen festen, sicheren
 * und frei von Daten Manipulationen ablaufenden Spielzyklus zu haben.
 * @author Louis Pelster
 */

public class GameLogicThread implements Runnable {
    private final GameRoom gameRoom;
    private final ArrayList<String> dictionary;
    private final int numRounds;
    private final int timePerDrawing;

    private int currentRound = 0;
    private Session currentDrawer = null;
    private String currentWord;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> roundTimeoutFuture;
    private volatile boolean wordChosen = false;

    private PlayerServiceGrpc.PlayerServiceBlockingStub stub;
    private JsonMsgBuilder jsonMsgBuilder = new JsonMsgBuilder();

    public GameLogicThread(GameRoom gameRoom, ArrayList<String> dictionary) {
        this.gameRoom = gameRoom;
        this.dictionary = dictionary;
        this.numRounds = gameRoom.numRounds;
        this.timePerDrawing = gameRoom.timePerDrawing;
        this.stub = DBGrpcClient.getStub();
    }

    @Override
    public void run() {
        try {
            for (currentRound = 1; currentRound <= numRounds && getShuffledPlayers().size() > 1; currentRound++) {
                for (Session drawer : getShuffledPlayers()) {
                    currentDrawer = drawer;
                    broadcastNewRound(currentRound);
                    setDrawer(drawer);
                    selectWord(drawer);

                    waitUntilWordChosen(currentDrawer);
                    broadCastDrawerName(drawer,
                            this.gameRoom.getPlayersSessions().get(currentDrawer).getName());

                    startRoundTimer();

                    broadcastStartTimer();
                    waitUntilTimerEnds();
                }
            }
            if (getShuffledPlayers().size() > 0) {
                gameOVer();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void broadcastNewRound(int currentRound){
        this.gameRoom.broadcast(this.jsonMsgBuilder.sendRoundNumber(currentRound));
    }

    private void broadCastDrawerName(Session drawer, String sName){
        this.gameRoom.broadcastExcept(drawer, this.jsonMsgBuilder.sendGameStatus(GameStatus.RUNNING, sName, 0));
        //0 hier PlayerScore, aber nur dummy Wert wird nicht genutzt
    }

    private void setDrawer(Session drawer){
        this.gameRoom.broadcast(this.jsonMsgBuilder.toggleDrawing("TOGGLE", false));
        this.gameRoom.getSessionsComm().send(drawer, this.jsonMsgBuilder.toggleDrawing("TOGGLE", true));
    }

    private void selectWord(Session drawer){
        List<String> words = getRandomWords(3);
        this.gameRoom.getSessionsComm().send(drawer, jsonMsgBuilder.chooseWord("CHOOSEWORD", words));
        wordChosen = false;
    }

    private void startDrawingPhase() {
        this.gameRoom.broadcast(this.jsonMsgBuilder.startTimer());
    }


    /**
     * Startet Runden-Timer und plant eine Aktion, die nach Ablauf der Zeit
     * (timePerDrawing Sekunden) ausgeführt wird. Methode ist erst beendet wenn timePerDrawing abgelaufen.
     * @author Mithilfe von ChatGPT
     */
    private void startRoundTimer() {
        roundTimeoutFuture = scheduler.schedule(() -> {
            System.out.println("Runde vorbei für " + currentDrawer.getId());
        }, timePerDrawing, TimeUnit.SECONDS);
    }
    /**
     * Blockiert die Ausführung, bis der aktuell laufende Runden-Timer
     * beendet ist. Mögliche Exception werden abgefangen
     * @author Mithilfe von ChatGPT
     */
    private void waitUntilTimerEnds() throws InterruptedException {
        if (roundTimeoutFuture != null) {
            try {
                roundTimeoutFuture.get();
            } catch (ExecutionException | CancellationException ignored) {
            }
        }
    }

    private void waitUntilWordChosen(Session session) throws InterruptedException {
        while (!wordChosen) {
            Thread.sleep(100);
            if (!this.gameRoom.getPlayersSessions().containsKey(currentDrawer)) {
                currentWord = getRandomWords(1).get(0);
                System.out.println("Spieler disconnected, Zufallswort " + currentWord);
                wordChosen = true;

                this.gameRoom.getSessionsComm().send(session, this.jsonMsgBuilder.sendWordHeadline(currentWord));
                startDrawingPhase();
                break;
            }
        }
    }
    /**
     * Bearbeitet eingehende Client Anfragen (js WebClient)
     *
     * @param sender js Client Sender Session (eindeutig anhand von ID)
     * @param msg Daten des Senders in JSON Format
     */
    public void handleClientMessage(Session sender, String msg) {
        try {
            JSONObject json = new JSONObject(msg);
            String type = json.getString("type");

            switch (type) {
                case "SET_WORD":
                    if (sender.equals(currentDrawer) && !wordChosen) {
                        currentWord = json.getString("word");

                        wordChosen = true;
                        startDrawingPhase();
                    }
                    break;
                case "WORDGUESS":
                    String guess = json.getString("word");
                    int time = json.getInt("time");
                    if (currentWord != null && currentWord.equalsIgnoreCase(guess)) {
                        handleCorrectGuess(sender, time);
                    }
                    break;
                case "DRAW", "BEGIN", "ERASE":
                    this.gameRoom.broadcastExcept(sender, msg);
                break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void handlePlayerDisconnect(Session disconnected) {
        if (disconnected.equals(currentDrawer) && !wordChosen) {
            try {
                currentWord = getRandomWords(1).get(0);
                System.out.println("Spieler disconnected (handlePlayerDisconnect), setze Zufallswort: " + currentWord);
                wordChosen = true;
                startDrawingPhase();
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private void handleCorrectGuess(Session sender, int usedTime){
        Player player = this.gameRoom.getPlayersSessions().get(sender);
        if (player != null) {
            int score = (int) ((1.0 - ((double) usedTime / timePerDrawing)) * 100);
            player.addScore(score);

            this.gameRoom.getSessionsComm().send(sender, jsonMsgBuilder.wordCorrect(currentWord));
            this.gameRoom.broadcast(jsonMsgBuilder.userList(gameRoom.getPlayersSessions().values()));

            if (roundTimeoutFuture != null && !roundTimeoutFuture.isDone()) {
                roundTimeoutFuture.cancel(true);
            }
        }
    }

    private List<Session> getShuffledPlayers() {
        List<Session> sessions = new ArrayList<>(gameRoom.getPlayersSessions().keySet());
        Collections.shuffle(sessions);
        return sessions;
    }

    private List<String> getRandomWords(int count) {
        Collections.shuffle(dictionary);
        List<String> randomWords = new ArrayList<>();
        Random random = new Random();
        List<String> copyWords = new ArrayList<>(dictionary);

        while (!copyWords.isEmpty() && randomWords.size() < count) {
            int index = random.nextInt(copyWords.size());
            String word = copyWords.remove(index);
            randomWords.add(word);
        }

        return randomWords;
    }

    private void broadcastStartTimer() {
        this.gameRoom.broadcast(jsonMsgBuilder.startTimer());
    }

    private void gameOVer() {
        Player pWinner = this.getWinnerPlayer();
        this.gameRoom.broadcast(this.jsonMsgBuilder.sendGameStatus(
                GameStatus.FINISHED, pWinner.getName(), pWinner.getScore()));
    }

    /**
     * Basierend auf den Player Scores wird ein Gewinner berechnet.
     * Für den Gewinner wird mithilfe des stubs der Score Eintrag in der DB für den Spieler erhöht.
     */
    private Player getWinnerPlayer() {
       Player pWinner = gameRoom.getPlayersSessions().values().stream()
                .max(Comparator.comparingInt(Player::getScore))
                .orElse(null);

        String playerName = pWinner.getName();
        PlayerProto.PWinRequest request = PlayerProto.PWinRequest.newBuilder()
                .setName(playerName)
                .build();

        PlayerProto.PWinResponse response = stub.addWinForPlayer(request);

        return pWinner;
    }
}

