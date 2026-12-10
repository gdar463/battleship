package com.gdar463.battleship.util;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.gdar463.battleship.model.User;
import jakarta.ws.rs.core.HttpHeaders;

public class AuthUtils {
    public static User authenticate(HttpHeaders headers) {
        String jwt = headers.getHeaderString("Authorization").split(" ")[1];
        try {
            return User.verifyJWT(jwt);
        } catch (JWTVerificationException e) {
            return null;
        }
    }
}
