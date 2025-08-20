package de.hsos.vs.login.util;

import org.json.JSONObject;

public interface IJsonMsgBuilder {
    JSONObject verifyLogin(String username, String password);
    JSONObject register(String username, String password);
}
