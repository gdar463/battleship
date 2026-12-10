package com.gdar463.battleship.util;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.gdar463.battleship.model.User;
import jakarta.ws.rs.core.HttpHeaders;

/**
 * Classe d'utilità per il controllo del JWT
 */
public class AuthUtils {
    /**
     * Autentica l'utente, ritornandolo in base al JWT passato nell'Authorization header
     * @param headers header http della richiesta
     * @return l'utente se il jwt è valido, se no null
     */
    public static User authenticate(HttpHeaders headers) {
        String jwt = headers.getHeaderString("Authorization").split(" ")[1];
        try {
            return User.fromJWT(jwt);
        } catch (JWTVerificationException e) {
            return null;
        }
    }
}
