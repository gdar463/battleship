package com.gdar463.battleship.rest;

/**
 * Rappresenta gli errore che l'API può ritornare
 */
public enum RestError {
    UNAUTHORIZED("unathorized", "Non autorizzato"),
    INVALID_CREDS("invalid_creds", "Username o password invalidi"),
    INVALID_PASSWORD("invalid_password", "Password invalida"),
    WRONG_PASSWORD("wrong_password", "Password sbagliata"),
    USER_ALREADY_EXISTS("user_already_exists", "Utente gia' esiste"),
    INVALID_OPPONENT("invalid_opponent", "Avversario invalido"),
    OPPONENT_NOT_FOUND("opponent_not_found", "Avversario non trovato"),
    INVALID_ID("invalid_id", "Id invalido"),
    GAME_NOT_FOUND("game_not_found", "Gioco non trovato"),
    GAME_ALREADY_STARTED("game_already_started", "Gioco gia' iniziato"),
    NOT_YOUR_TURN("not_your_turn", "Non e' il tuo turno"),
    INVALID_SHIPS("invalid_ships", "Navi invalide");

    private final String id;
    private final String message;

    RestError(String id, String message) {
        this.id = id;
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public String getId() {
        return id;
    }
}
