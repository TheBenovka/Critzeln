package de.hsos.vs.lobbylist.util;

import de.hsos.vs.common.model.UserData;
import de.hsos.vs.lobbylist.lobbyaccess.ILobbyViewerRegistry;
import org.json.JSONObject;

public interface IJsonMsgBuilder {
    JSONObject initialLobbyListMsg(ILobbyViewerRegistry lobbyRegistry);
    JSONObject success(String type, String message, String lobbyId);
    JSONObject success(String type, String message);
    JSONObject error(String message);
    JSONObject handleCreateLobbyMsg(String lobbyId, UserData user, String token);
}
