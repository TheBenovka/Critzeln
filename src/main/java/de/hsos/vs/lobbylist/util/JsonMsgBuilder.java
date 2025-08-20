package de.hsos.vs.lobbylist.util;

import de.hsos.vs.common.model.UserData;
import de.hsos.vs.common.util.TokenStorage;
import de.hsos.vs.lobbylist.lobbyaccess.ILobbyViewerRegistry;
import org.json.JSONObject;

import java.util.List;

public class JsonMsgBuilder implements IJsonMsgBuilder {

    @Override
    public JSONObject initialLobbyListMsg(ILobbyViewerRegistry lobbyRegistry) {
        JSONObject msg = new JSONObject();
        msg.put("type", "lobbylist");

        List<JSONObject> list = lobbyRegistry.getConstLobbyMap().values().stream().map(lobby -> {
            JSONObject obj = new JSONObject();
            obj.put("id", lobby.getId());
            obj.put("name", lobby.getName());
            obj.put("host", lobby.getOwner());
            return obj;
        }).toList();

        msg.put("lobbies", list);
        return msg;
    }

    @Override
    public JSONObject success(String type, String message, String lobbyId) {
        return new JSONObject()
                .put("type", type)
                .put("success", true)
                .put("message", message)
                .put("lobbyId", lobbyId);
    }

    @Override
    public JSONObject success(String type, String message) {
        return new JSONObject()
                .put("type", type)
                .put("success", true)
                .put("message", message);
    }

    @Override
    public JSONObject error(String message) {
        return new JSONObject()
                .put("type", "error")
                .put("success", false)
                .put("message", message);
    }

    @Override
    public JSONObject handleCreateLobbyMsg(String lobbyId, UserData user, String token) {
        return new JSONObject()
            .put("type", "lobby_created")
            .put("lobbyId", lobbyId)
            .put("token", token);
    }
}
