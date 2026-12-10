package com.gdar463.battleship.model;

/**
 * Rappresenta la singola cella del campo
 */
public class Cell {
    int x, y;
    CellType type;

    /**
     * Costruttore in base al carattere
     *
     * @param c carattere rappresentato nel csv
     */
    public Cell(int x, int y, String c) {
        this.x = x;
        this.y = y;
        this.type = CellType.fromLetter(c.strip());
    }

    /**
     * Costruttore in base al tipo di cella
     * @param type tipo di cella
     */
    public Cell(int x, int y, CellType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    /**
     * Ottiene la lettera corrispondente al tipo della cella
     *
     * @return il carrattere corrispondente al tipo
     */
    public String getLetter() {
        return type.getLetter();
    }

    /**
     * Ottiene il tipo della cella
     *
     * @return il tipo della cella
     */
    public CellType getType() {
        return type;
    }

    /**
     * Setta il tipo della cella
     *
     * @param type il nuovo tipo della cella
     */
    public void setType(CellType type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Cell rhs && rhs.x == this.x && rhs.y == this.y;
    }
    @Override
    public int hashCode() {
        return x * 31 + y;
    }
}
