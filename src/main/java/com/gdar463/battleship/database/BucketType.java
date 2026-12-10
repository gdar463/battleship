package com.gdar463.battleship.database;

import com.gdar463.battleship.model.Game;
import com.gdar463.battleship.model.User;

/**
 * Rappresenta le tabelle (bucket) presenti nel database
 */
public enum BucketType {
    USER("user", User.class),
    GAME("game", Game.class);

    /**
     * Indica il prefisso aggiunto all'id del csv per categorizzarlo
     */
    private final String prefix;
    /**
     * Indica la classe a cui fa riferimento ciascun bucket, per permettere dopo
     * l'istantizzazione della classe corretta
     */
    private final Class<? extends DbObject> clazz;

    BucketType(String prefix, Class<? extends DbObject> clazz) {
        this.prefix = prefix;
        this.clazz = clazz;
    }

    /**
     * Ottiene il prefisso del valore dell'enum
     * @return il prefisso
     */
    public String getPrefix() {
        return prefix;
    }
    /**
     * Ottiene la classe di riferimento del valore dell'enum
     * @return la classe
     */
    public Class<? extends DbObject> getClazz()  { return clazz;}
}
