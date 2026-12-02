package com.gdar463.battleship.rest;

import com.gdar463.battleship.database.BucketType;
import com.gdar463.battleship.database.Database;
import com.gdar463.battleship.model.User;
import jakarta.json.JsonObject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.*;

@Path("/auth")
public class AuthAPI {
    /**
     * Permette il login attraverso username e password, inviando nel header Set-Cookie: "Authentication: Bearer {JWT}".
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
            return Response.status(401).build();
        }
        if (!user.verifyPassword(body.getString("password"))) {
            return Response.status(401).build();
        }
        String jwt = user.createJWT();
        return Response.ok("{\"accessToken\":\"" + jwt + "\"}")
                .build();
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
            return Response.status(400).build();
        }
        if (Database.INSTANCE.get(BucketType.USER, username) != null) {
            return Response.status(400).build();
        }
        User user = new User(username, password);
        String jwt = user.createJWT();
        return Response.ok("{\"accessToken\":\"" + jwt + "\"}")
                .build();
    }

    /**
     * Permette il cambio della password
     *
     * @param headers http headers, per token
     * @param body    contiene "old_password" e "new_password"
     */
    @POST
    @Path("/change-password")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response changePassword(@Context HttpHeaders headers, JsonObject body) {
        String jwt = headers.getHeaderString("Authorization").split(" ")[1];
        User user = User.verifyJWT(jwt);
        if (user == null) {
            return Response.status(401).build();
        }
        String old_password = body.getString("old_password");
        String new_password = body.getString("new_password");
        if (old_password == null || new_password == null) {
            return Response.status(400).build();
        }
        if (!user.verifyPassword(old_password)) {
            return Response.status(401).build();
        }
        return Response.ok().build();
    }
}
