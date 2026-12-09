package com.gdar463.battleship.rest;

import com.gdar463.battleship.database.BucketType;
import com.gdar463.battleship.database.Database;
import com.gdar463.battleship.model.*;
import com.gdar463.battleship.service.CellSunker;
import com.gdar463.battleship.util.AuthUtils;
import jakarta.json.*;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.*;

import java.io.StringWriter;
import java.util.UUID;

import static com.gdar463.battleship.util.ResponseUtils.makeError;
import static com.gdar463.battleship.util.ResponseUtils.makeOk;

@Path("/game")
public class GameAPI {
    /**
     * Crea una nuova partita con un altro giocatore.
     *
     * @param headers http headers, per token
     * @param body    contiene opponent, x, y
     * @return stato del nuovo gioco (id, stadio, turno) in formato JSON
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createGame(@Context HttpHeaders headers, JsonObject body) {
        User user = AuthUtils.authenticate(headers);
        if (user == null) {
            return Response.status(401, makeError(RestError.UNAUTHORIZED)).build();
        }
        String opponent = body.getString("opponent");
        if (!opponent.matches("^[a-zA-Z0-9]+$")) {
            return Response.status(400, makeError(RestError.INVALID_OPPONENT)).build();
        }
        User player2 = (User) Database.INSTANCE.get(BucketType.USER, opponent);
        if (player2 == null) {
            return Response.status(404, makeError(RestError.OPPONENT_NOT_FOUND)).build();
        }
        int x = body.getInt("x");
        int y = body.getInt("y");
        Game out = new Game();
        out.setPlayer1(user);
        out.setPlayer2(player2);
        out.setField1(new Field(x, y));
        out.setField2(new Field(x, y));
        out.setTurn(GameTurn.PLAYER_1);

        String id = Database.INSTANCE.createOrUpdate(BucketType.GAME, out, UUID.randomUUID().toString());
        out.setId(id);

        JsonObject gameState = Json.createObjectBuilder()
                .add("id", id)
                .add("status", GameStatus.PREPARAZIONE.name())
                .add("turn", "YOURS")
                .build();
        StringWriter jsonOut = new StringWriter();
        JsonWriter writer = Json.createWriter(jsonOut);
        writer.writeObject(gameState);
        writer.close();
        return Response.ok(makeOk(jsonOut.toString())).build();
    }

    /**
     * Ritorna lo stato del gioco.
     *
     * @param headers http headers, per token
     * @param id      id del gioco richiesto
     * @return stato del gioco (id, stadio, turno, avversario) in formato JSON
     */
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getState(@Context HttpHeaders headers, @PathParam("id") String id) {
        User user = AuthUtils.authenticate(headers);
        if (user == null) {
            return Response.status(401, makeError(RestError.UNAUTHORIZED)).build();
        }
        if (!id.matches("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")) {
            return Response.status(400, makeError(RestError.INVALID_ID)).build();
        }
        Game game = (Game) Database.INSTANCE.get(BucketType.GAME, id);
        if (game == null) {
            return Response.status(404, makeError(RestError.GAME_NOT_FOUND)).build();
        }
        if (game.getPlayer1() != user && game.getPlayer2() != user) {
            return Response.status(404, makeError(RestError.GAME_NOT_YOURS)).build();
        }
        boolean isPlayer1 = game.getPlayer1() == user;
        boolean isYourTurn = (isPlayer1 && game.getTurn() == GameTurn.PLAYER_1) ||
                (!isPlayer1 && game.getTurn() == GameTurn.PLAYER_2);
        JsonObject gameState = Json.createObjectBuilder()
                .add("id", game.getId())
                .add("status", game.getStatus().name())
                .add("turn", isYourTurn ? "YOURS" : "THEIRS")
                .add("opponent", isPlayer1 ? game.getPlayer2().getUsername() : game.getPlayer1().getUsername())
                .build();
        StringWriter out = new StringWriter();
        JsonWriter writer = Json.createWriter(out);
        writer.writeObject(gameState);
        writer.close();
        return Response.ok(makeOk(out.toString())).build();
    }

    /**
     * Piazza le navi del giocatore corrente e passa il turno, se il gioco è in preparazione ed è proprio turno.
     * <p>
     * Se entrambi i giocatori hanno piazzato le navi, il gioco inizia.
     *
     * @param headers http headers, per token
     * @param id      id del gioco richiesto
     * @param body    contiene lista di navi come oggetti con "cell", "length", "direction" ("right"/"down")
     */
    @POST
    @Path("/{id}/ships")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response placeShips(@Context HttpHeaders headers, @PathParam("id") String id, JsonObject body) {
        User user = AuthUtils.authenticate(headers);
        if (user == null) {
            return Response.status(401, makeError(RestError.UNAUTHORIZED)).build();
        }
        if (!id.matches("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")) {
            return Response.status(400, makeError(RestError.INVALID_ID)).build();
        }
        Game game = (Game) Database.INSTANCE.get(BucketType.GAME, id);
        if (game == null) {
            return Response.status(404, makeError(RestError.GAME_NOT_FOUND)).build();
        }
        if (game.getPlayer1() != user && game.getPlayer2() != user) {
            return Response.status(404, makeError(RestError.GAME_NOT_FOUND)).build();
        }
        if (game.getStatus() != GameStatus.PREPARAZIONE) {
            return Response.status(400, makeError(RestError.GAME_ALREADY_STARTED)).build();
        }
        boolean isPlayer1 = game.getPlayer1() == user;
        boolean isYourTurn = (isPlayer1 && game.getTurn() == GameTurn.PLAYER_1) ||
                (!isPlayer1 && game.getTurn() == GameTurn.PLAYER_2);
        if (!isYourTurn) {
            return Response.status(400, makeError(RestError.NOT_YOUR_TURN)).build();
        }
        if (isPlayer1) {
            if (!game.getField1().setShips(body.asJsonArray())) {
                return Response.status(400, makeError(RestError.INVALID_SHIPS)).build();
            }
            game.switchTurn();
        } else {
            if (!game.getField2().setShips(body.asJsonArray())) {
                return Response.status(400, makeError(RestError.INVALID_SHIPS)).build();
            }
            game.switchTurn();
            game.nextStep();
        }
        Database.INSTANCE.createOrUpdate(BucketType.GAME, game, id);
        return Response.noContent().build();
    }

    /**
     * Ritorna le navi del giocatore corrente.
     *
     * @param headers http headers, per token
     * @param id      id del gioco richiesto
     * @return contiene lista di navi come oggetti con "cell", "length", "direction" ("right"/"down")
     */
    @GET
    @Path("/{id}/ships")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getShips(@Context HttpHeaders headers, @PathParam("id") String id) {
        User user = AuthUtils.authenticate(headers);
        if (user == null) {
            return Response.status(401, makeError(RestError.UNAUTHORIZED)).build();
        }
        if (!id.matches("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")) {
            return Response.status(400, makeError(RestError.INVALID_ID)).build();
        }
        Game game = (Game) Database.INSTANCE.get(BucketType.GAME, id);
        if (game == null) {
            return Response.status(404, makeError(RestError.GAME_NOT_FOUND)).build();
        }
        if (game.getPlayer1() != user && game.getPlayer2() != user) {
            return Response.status(404, makeError(RestError.GAME_NOT_FOUND)).build();
        }
        boolean isPlayer1 = game.getPlayer1() == user;
        StringWriter out = new StringWriter();
        JsonWriter writer = Json.createWriter(out);
        if (isPlayer1) {
            writer.writeObject(game.getField1().getShipsAsJson().asJsonObject());
        } else {
            writer.writeObject(game.getField2().getShipsAsJson().asJsonObject());
        }
        writer.close();
        return Response.ok(makeOk(out.toString())).build();
    }

    /**
     * Ritorna le celle di entrambi i giocatori.
     *
     * @param headers http headers, per token
     * @param id      id del gioco richiesto
     * @return contiene "yours" e "theirs" con i campi del giocatore corrente e dell'avversario, rispettivamente
     */
    @GET
    @Path("/{id}/cells")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getCells(@Context HttpHeaders headers, @PathParam("id") String id) {
        User user = AuthUtils.authenticate(headers);
        if (user == null) {
            return Response.status(401, makeError(RestError.UNAUTHORIZED)).build();
        }
        if (!id.matches("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")) {
            return Response.status(400, makeError(RestError.INVALID_ID)).build();
        }
        Game game = (Game) Database.INSTANCE.get(BucketType.GAME, id);
        if (game == null) {
            return Response.status(404, makeError(RestError.GAME_NOT_FOUND)).build();
        }
        if (game.getPlayer1() != user && game.getPlayer2() != user) {
            return Response.status(404, makeError(RestError.GAME_NOT_FOUND)).build();
        }
        boolean isPlayer1 = game.getPlayer1() == user;
        JsonArray field1 = game.getField1().getCellsAsJson(!isPlayer1);
        JsonArray field2 = game.getField1().getCellsAsJson(isPlayer1);
        JsonObject jsonOut = Json.createObjectBuilder()
                .add("yours", isPlayer1 ? field1 : field2)
                .add("theirs", isPlayer1 ? field2 : field1)
                .build();
        StringWriter out = new StringWriter();
        JsonWriter writer = Json.createWriter(out);
        writer.write(jsonOut);
        writer.close();
        return Response.ok(makeOk(out.toString())).build();
    }

    /**
     * Colpisce una cella e passa il turno, se il gioco è iniziato ed è il proprio turno.
     * <p>
     * Se tutte le navi dell'avversario sono affondate, il gioco finisce.
     *
     * @param headers http headers, per token
     * @param id      id del gioco richiesto
     * @param cell    coordinata della cella richiesta
     * @return contiene "status", "turno", "result" ("hit"/"sunk"/"all_down"/"missed"/"invalid")
     */
    @POST
    @Path("/{id}/play")
    @Produces(MediaType.APPLICATION_JSON)
    public Response playMove(@Context HttpHeaders headers, @PathParam("id") String id, @QueryParam("cell") String cell) {
        User user = AuthUtils.authenticate(headers);
        if (user == null) {
            return Response.status(401, makeError(RestError.UNAUTHORIZED)).build();
        }
        if (!id.matches("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")) {
            return Response.status(400, makeError(RestError.INVALID_ID)).build();
        }
        Game game = (Game) Database.INSTANCE.get(BucketType.GAME, id);
        if (game == null) {
            return Response.status(404, makeError(RestError.GAME_NOT_FOUND)).build();
        }
        if (game.getPlayer1() != user && game.getPlayer2() != user) {
            return Response.status(404, makeError(RestError.GAME_NOT_FOUND)).build();
        }
        boolean isPlayer1 = game.getPlayer1() == user;
        boolean isYourTurn = (isPlayer1 && game.getTurn() == GameTurn.PLAYER_1) ||
                (!isPlayer1 && game.getTurn() == GameTurn.PLAYER_2);
        if (!isYourTurn) {
            return Response.status(400, makeError(RestError.NOT_YOUR_TURN)).build();
        }
        int x = cell.charAt(0) - 'A';
        int y = Integer.parseInt(cell.substring(1)) - 1;
        CellSunker.Outcome outcome = CellSunker.sunkCell(isPlayer1 ? game.getField2() : game.getField1(), x, y);
        String result = "INVALID";
        if (outcome != CellSunker.Outcome.INVALIDO) {
            game.switchTurn();
            isYourTurn = false;
            switch (outcome) {
                case COLPITO -> result = "HIT";
                case AFFONDATO -> result = "SUNK";
                case FINITO -> {
                    result = "ALL_DOWN";
                    game.nextStep();
                }
                case MANCATO -> result = "MISSED";
            }
        }
        Database.INSTANCE.createOrUpdate(BucketType.GAME, game, id);
        JsonObject jsonOut = Json.createObjectBuilder()
                .add("status", game.getStatus().name())
                .add("turn", isYourTurn ? "YOURS" : "THEIRS")
                .add("result", result)
                .build();
        StringWriter out = new StringWriter();
        JsonWriter writer = Json.createWriter(out);
        writer.write(jsonOut);
        writer.close();
        return Response.ok(makeOk(out.toString())).build();
    }
}
