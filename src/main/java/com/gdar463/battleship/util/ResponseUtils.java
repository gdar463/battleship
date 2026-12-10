package com.gdar463.battleship.util;

import com.gdar463.battleship.rest.RestError;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Classe d'utilità per la creazione delle richieste
 */
public class ResponseUtils {
    /**
     * Crea una risposta 200 dal content passato
     * @param content contenuto di data
     * @return risposta OK
     */
    public static Response makeOk(String content) {
        return Response.status(200)
                .entity("{\"status\":\"ok\", \"data\":" + content + "}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    /**
     * Crea una richiesta d'errore con lo status passato, con i dettagli dell'errore passato
     * @param status status http
     * @param error  errore
     * @return risposta d'errore
     */
    public static Response makeError(int status, RestError error) {
        return Response.status(status)
                .entity("{\"status\":\"error\", \"error\":\"" + error.getId() + "\", \"message\":\"" + error.getMessage() + "\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
