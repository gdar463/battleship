package com.gdar463.battleship.util;

import com.gdar463.battleship.rest.RestError;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class ResponseUtils {
    public static Response makeOk(String content) {
        return Response.status(200)
                .entity("{\"status\":\"ok\", \"data\":" + content + "}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    public static Response makeError(int status, RestError error) {
        return Response.status(status)
                .entity("{\"status\":\"error\", \"error\":\"" + error.getId() + "\", \"message\":\"" + error.getMessage() + "\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
