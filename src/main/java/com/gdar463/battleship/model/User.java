package com.gdar463.battleship.model;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.gdar463.battleship.database.BucketType;
import com.gdar463.battleship.database.Database;
import com.gdar463.battleship.database.DbObject;
import org.mindrot.jbcrypt.BCrypt;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonWriter;

import java.io.StringReader;
import java.io.StringWriter;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Objects;

/**
 * Rappresenta l'utente e giocatore
 */
public class User extends DbObject {
    private static final Algorithm JWT_ALGO = Algorithm.HMAC256("supersecretkey"); // TODO: leggere da file locale
    private static final String JWT_ISSUER = "com.gdar463.battleship";
    String username;
    String password;

    public User() {
    }
    public User(String username, String password) {
        this.username = username;
        this.password = BCrypt.hashpw(password, BCrypt.gensalt(10));
    }

    public static User fromCsv(String file, String id) {
        User out = new User();
        out.id = id;
        String[] parts = file.split(",");
        out.username = parts[0];
        out.password = parts[1];
        return out;
    }

    @Override
    public String toCsv() {
        return username + "," + password;
    }

    public String createJWT() {
        JsonObject payload = Json.createObjectBuilder()
                .add("username", this.username)
                .build();
        StringWriter out = new StringWriter();
        JsonWriter writer = Json.createWriter(out);
        writer.writeObject(payload);
        writer.close();
        return JWT.create()
                .withIssuer(JWT_ISSUER)
                .withExpiresAt(Instant.now().plus(4, ChronoUnit.HOURS))
                .withPayload(out.toString())
                .sign(JWT_ALGO);
    }

    public static User verifyJWT(String jwt) throws JWTVerificationException {
        JWTVerifier verifier = JWT.require(JWT_ALGO)
                .withIssuer(JWT_ISSUER)
                .build();
        DecodedJWT decoded = verifier.verify(jwt);
        String payloadb64 = decoded.getPayload();
        String payload = new String(Base64.getDecoder().decode(payloadb64));
        JsonReader jsonReader = Json.createReader(new StringReader(payload));
        JsonObject obj = jsonReader.readObject();
        jsonReader.close();
        String username = obj.getString("username");
        return (User) Database.INSTANCE.get(BucketType.USER, username);
    }

    public boolean verifyPassword(String password) {
        return BCrypt.checkpw(password, this.password);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = BCrypt.hashpw(password, BCrypt.gensalt(10));
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof User rhs && Objects.equals(rhs.username, this.username);
    }
}