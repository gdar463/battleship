package com.volterra.model;

public class StatisticheGiocatore {

    private final String giocatore;
    private int partiteVinte = 0;
    private int colpiTotali = 0;

    public StatisticheGiocatore(String giocatore) {
        this.giocatore = giocatore;
    }

    public String getGiocatore() {
        return giocatore;
    }

    public int getPartiteVinte() {
        return partiteVinte;
    }

    public void incrementaVittorie() {
        this.partiteVinte++;
    }

    public int getColpiTotali() {
        return colpiTotali;
    }

    public void incrementaColpi() {
        this.colpiTotali++;
    }
}