package com.volterra.model;

/** Bean che rappresenta una cella del campo: A = acqua, N = nave, C = colpita, M = mancato. */
public class Cella {

    private int riga;
    private int colonna;
    private char stato;

    public Cella(int riga, int colonna, char stato) {
        this.riga = riga;
        this.colonna = colonna;
        this.stato = stato;
    }

    public int getRiga() {
        return riga;
    }

    public void setRiga(int riga) {
        this.riga = riga;
    }

    public int getColonna() {
        return colonna;
    }

    public void setColonna(int colonna) {
        this.colonna = colonna;
    }

    public char getStato() {
        return stato;
    }

    public void setStato(char stato) {
        this.stato = stato;
    }
}
