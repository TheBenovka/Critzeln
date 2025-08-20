package de.hsos.vs.game.util;

import de.hsos.vs.game.controller.GameStatus;
import de.hsos.vs.game.model.Player;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Collection;
import java.util.List;

public class JsonMsgBuilder {

    public JsonMsgBuilder() {
    }

    public String gameRoomSettings(String type, String name, int numParticipants, int numRounds, int timePerDrawing, String playerName) {
        JSONObject msgJSON = new JSONObject();
        msgJSON.put("type", type);
        msgJSON.put("name", name);
        msgJSON.put("numParticipants", numParticipants);
        msgJSON.put("numRounds", numRounds);
        msgJSON.put("timer", timePerDrawing);
        msgJSON.put("playername", playerName);
        return msgJSON.toString();
    }

    public String userList(Collection<Player> players) {
        JSONObject json = new JSONObject();
        json.put("type", "USERS");

        JSONArray playersArray = new JSONArray();
        for (Player p : players) {
            JSONObject playerJson = new JSONObject();
            playerJson.put("name", p.getName());
            playerJson.put("score", p.getScore());
            playersArray.put(playerJson);
        }
        json.put("players", playersArray);
        return json.toString();
    }

    public String toggleDrawing(String type, boolean enabled) {
        JSONObject msgJSON = new JSONObject();
        msgJSON.put("type", type);
        msgJSON.put("enabled", enabled);
        return msgJSON.toString();
    }

    public String chooseWord(String type, List<String> words) {
        JSONObject json = new JSONObject();
        json.put("type", type);

        JSONArray wordsArray = new JSONArray();
        for (String word : words.subList(0, Math.min(3, words.size()))) {
            wordsArray.put(word);
        }

        json.put("words", wordsArray);
        return json.toString();
    }

    public String startTimer() {
        JSONObject msgJSON = new JSONObject();
        msgJSON.put("type", "STARTTIMER");
        return msgJSON.toString();
    }

    public String wordCorrect(String word) {
        JSONObject msgJSON = new JSONObject();
        msgJSON.put("type", "WORDCORRECT");
        msgJSON.put("word", word);
        return msgJSON.toString();
    }

    public String sendRoundNumber(int roundNumber) {
        JSONObject msgJSON = new JSONObject();
        msgJSON.put("type", "NEWROUND");
        msgJSON.put("roundNumber", roundNumber);
        return msgJSON.toString();
    }

    public String sendGameStatus(GameStatus gameStatus, String playerName, int score){
        JSONObject msgJSON = new JSONObject();
        msgJSON.put("type", "GAMESTATUS");
        msgJSON.put("status", gameStatus.toString());
        msgJSON.put("playerName", playerName);
        msgJSON.put("playerScore", score);
        return msgJSON.toString();
    }

    public String sendWordHeadline(String word) {
        JSONObject msgJSON = new JSONObject();
        msgJSON.put("type", "WORDHEADLINE");
        msgJSON.put("word", word);
        return msgJSON.toString();
    }

    public String error(String message) {
        return new JSONObject()
                .put("type", "error")
                .put("success", false)
                .put("message", message).toString();

    }
}
