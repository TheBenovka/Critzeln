package de.hsos.vs.login.util;

import at.favre.lib.crypto.bcrypt.BCrypt;
import de.hsos.vs.game.model.Player;
import de.hsos.vs.grpc.PlayerProto;
import de.hsos.vs.grpc.PlayerServiceGrpc;
import de.hsos.vs.common.util.TokenStorage;
import de.hsos.vs.login.grpc.DBGrpcClient;
import org.json.JSONObject;

import java.util.UUID;

// BCrypt 2012 - https://happycoding.io/tutorials/java-server/secure-password-storage#peppering-passwords
// BCrypt up to date - https://github.com/patrickfav/bcrypt
public class JsonMsgBuilder implements IJsonMsgBuilder {
    private static PlayerServiceGrpc.PlayerServiceBlockingStub stub;
    private static final TokenStorage tokenStorage = TokenStorage.getInstance();
    public JsonMsgBuilder() {
       stub = DBGrpcClient.getStub();
    }

    @Override
    public JSONObject verifyLogin(String username, String password){
        PlayerProto.PlayerNameRequest existsRequest = PlayerProto.PlayerNameRequest.newBuilder()
                .setName(username)
                .build();
        PlayerProto.ExistsResponse existsResponse = stub.checkPlayerExists(existsRequest);

        if (!existsResponse.getExists()) {
            return loginFailedJSONObj("Name existiert nicht");
        }

        PlayerProto.HPasswordRequest request = PlayerProto.HPasswordRequest.newBuilder()
                .setName(username)
                .build();
        PlayerProto.HPasswordResponse response = stub.getHashedPassword(request);

        if (!response.getSuccess()) {
            return loginFailedJSONObj("DB Kommunikation fehlgeschlagen!");
        }

        BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), response.getPassword());

        if(!result.verified) {
            return loginFailedJSONObj("Passwort stimmt nicht überein!");
        }

        String token = UUID.randomUUID().toString();
        tokenStorage.storeToken(username, token);

        JSONObject json = new JSONObject();
        json.put("success", result.verified);
        json.put("message", "Erfolgreich angemeldet!");
        json.put("token", token);
        json.put("name", username);
        return json;
    }

    private JSONObject loginFailedJSONObj(String extraInfo) {
        JSONObject json = new JSONObject();
        json.put("success", false);
        json.put("message", "Anmeldung fehlgeschlagen!" + " " + extraInfo);
        return json;
    }

    @Override
    public JSONObject register(String username, String password) {
        String hashedPassword = BCrypt.withDefaults().hashToString(12, password.toCharArray());

        PlayerProto.RegisterRequest request = PlayerProto.RegisterRequest.newBuilder()
                .setName(username)
                .setPassword(hashedPassword)
                .build();

        PlayerProto.RegisterResponse response = stub.registerPlayer(request);

        String token = UUID.randomUUID().toString();
        tokenStorage.storeToken(username, token);

        JSONObject json = new JSONObject();
        json.put("success", response.getSuccess());
        json.put("message", response.getMessage());
        json.put("token", token);
        json.put("name", username);
        return json;
    }
}
