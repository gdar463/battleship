package com.gdar463.battleship.database;

public abstract class DbObject {
    protected String id;

    abstract public String toCsv();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
