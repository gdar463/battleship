package com.gdar463.battleship.rest;

import com.gdar463.battleship.database.BucketType;
import com.gdar463.battleship.database.Database;
import com.gdar463.battleship.model.User;
import com.gdar463.battleship.util.AuthUtils;
import jakarta.json.JsonObject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.*;

import static com.gdar463.battleship.util.ResponseUtils.makeError;
import static com.gdar463.battleship.util.ResponseUtils.makeOk;

/**
 * Contiene i servizi REST per l'autenticazione
 */
@SuppressWarnings("unused")
@Path("/auth")
public class AuthAPI {
    /**
     * Permette il login attraverso username e password.
     *
     * @param body contiene "username" e "password" come stringhe in formato JSON
     * @return JSON con "accessToken" che rappresenta JWT firmato dal server con payload lo username
     */
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(JsonObject body) {
        User user = (User) Database.INSTANCE.get(BucketType.USER, body.getString("username"));
        if (user == null) {
            return makeError(400, RestError.INVALID_CREDS);
        }
        if (!user.verifyPassword(body.getString("password"))) {
            return makeError(401, RestError.WRONG_PASSWORD);
        }
        String jwt = user.createJWT();
        return makeOk("{\"accessToken\":\"" + jwt + "\"}");
    }

    /**
     * Permette la registrazione attraverso username e password.
     *
     * @param body contiene "username" e "password" come stringhe in formato JSON
     * @return JSON con "accessToken" che rappresenta JWT firmato dal server con payload lo username
     */
    @POST
    @Path("/signup")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response signup(JsonObject body) {
        String username = body.getString("username");
        String password = body.getString("password");
        if (username == null || password == null) {
            return makeError(400, RestError.INVALID_CREDS);
        }
        if (!username.matches("^[a-zA-Z0-9]+$")) {
            return makeError(400, RestError.INVALID_CREDS);
        }
        if (Database.INSTANCE.get(BucketType.USER, username) != null) {
            return makeError(400, RestError.USER_ALREADY_EXISTS);
        }
        User user = new User(username, password);
        Database.INSTANCE.createOrUpdate(BucketType.USER, user, username);
        String jwt = user.createJWT();
        return makeOk("{\"accessToken\":\"" + jwt + "\"}");
    }

    /**
     * Permette il rinnovo del JWT.
     * @param headers http headers, per token
     * @return JSON con "accessToken" che rappresenta JWT firmato dal server con payload lo username
     */
    @POST
    @Path("/refresh")
    @Produces(MediaType.APPLICATION_JSON)
    public Response refresh(@Context HttpHeaders headers) {
        User user = AuthUtils.authenticate(headers);
        if (user == null) {
            return makeError(401, RestError.UNAUTHORIZED);
        }
        String jwt = user.createJWT();
        return makeOk("{\"accessToken\":\"" + jwt + "\"}");
    }

    /**
     * Permette il cambio della password.
     *
     * @param headers http headers, per token
     * @param body    contiene "old_password" e "new_password"
     */
    @POST
    @Path("/change-password")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response changePassword(@Context HttpHeaders headers, JsonObject body) {
        User user = AuthUtils.authenticate(headers);
        if (user == null) {
            return makeError(401, RestError.UNAUTHORIZED);
        }
        if (body == null) {
            return makeError(400, RestError.INVALID_CREDS);
        }
        String old_password = body.getString("old_password");
        String new_password = body.getString("new_password");
        if (old_password == null || new_password == null) {
            return makeError(400, RestError.INVALID_PASSWORD);
        }
        if (!user.verifyPassword(old_password)) {
            return makeError(401, RestError.WRONG_PASSWORD);
        }
        user.setPassword(new_password);
        return Response.noContent().build();
    }
}
