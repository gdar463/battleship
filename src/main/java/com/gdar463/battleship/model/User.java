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
@SuppressWarnings("unused")
public class User extends DbObject {
    private static final Algorithm JWT_ALGO = Algorithm.HMAC256("supersecretkey");
    private static final String JWT_ISSUER = "com.gdar463.battleship";
    String username;
    String password;

    public User() {
    }
    /**
     * Costruisce un utente da username e password
     * @param username username
     * @param password password da hashare
     */
    public User(String username, String password) {
        this.username = username;
        this.password = BCrypt.hashpw(password, BCrypt.gensalt(10));
    }

    /**
     * Crea un nuovo utente dal formato csv
     * @param file contenuto del file csv
     * @param id   l'id del nuovo utente
     * @return il nuovo utente
     */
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

    /**
     * Crea un nuovo JWT, contenente lo username, con scadenza tra 4 ore
     *
     * @return il nuovo JWT
     */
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

    /**
     * Ottiene l'istanza dell'utente del corrispondente JWT
     *
     * @param jwt jwt
     * @return l'utente collegato al JWT
     * @throws JWTVerificationException se il JWT è scaduto
     */
    public static User fromJWT(String jwt) throws JWTVerificationException {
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

    /**
     * Controlla se la password combacia
     *
     * @param password password
     * @return true se le password combaciano
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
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

    /**
     * Setta la password
     *
     * @param password password da hashare
     */
    public void setPassword(String password) {
        this.password = BCrypt.hashpw(password, BCrypt.gensalt(10));
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof User rhs && Objects.equals(rhs.username, this.username);
    }
}