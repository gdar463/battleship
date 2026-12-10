package com.gdar463.battleship.database;

/**
 * Base per qualsiasi classe che viene rappresentata nel database
 */
public abstract class DbObject {
    /**
     * Indica l'id di ogni oggetto
     */
    protected String id;

    /**
     * Transforma il corrente oggetto in formato csv
     * @return oggetto rappresentato in formato csv
     */
    abstract public String toCsv();

    /**
     * Ottiene l'id dell'oggetto
     * @return l'id
     */
    public String getId() {
        return id;
    }

    /**
     * Setta l'id dell'oggetto
     * @param id l'id
     */
    public void setId(String id) {
        this.id = id;
    }
}
