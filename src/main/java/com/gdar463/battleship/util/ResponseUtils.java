package com.gdar463.battleship.util;

import com.gdar463.battleship.rest.RestError;

public class ResponseUtils {
    public static String makeOk(String content) {
        return "{\"status\":\"ok\", \"data\":" + content + "}";
    }
    public static String makeError(RestError error) {
        return "{\"status\":\"error\", \"error\":\"" + error.getId() + "\", \"message\":\"" + error.getMessage() + "\"}";
    }
}
