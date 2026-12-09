package com.volterra.model;

import java.util.ArrayList;
import java.util.List;

public class Campo {


    private Cella[][] matrice;
    private List<Nave> navi = new ArrayList<>();

    // --- Campi aggiunti per gestire la sessione REST ---
    private String idPartita;
    private String giocatore = "Giocatore1";
    private String stato = "in_corso"; // "in_corso", "pausa", "terminata"
    private int colpiEffettuati = 0;

    public Campo(Cella[][] matrice, List<Nave> navi) {
        this.matrice = matrice;
        this.navi = navi;
    }

    public Campo(String idPartita, String giocatore) {
        this.idPartita = idPartita;
        this.giocatore = giocatore;
    }

    // --- I tuoi Getter e Setter originali ---
    public Cella[][] getMatrice() {
        return matrice;
    }

    public void setMatrice(Cella[][] matrice) {
        this.matrice = matrice;
    }

    public List<Nave> getNavi() {
        return navi;
    }

    public void setNavi(List<Nave> navi) {
        this.navi = navi;
    }

    // --- Nuovi Getter e Setter per il REST ---
    public String getIdPartita() {
        return idPartita;
    }

    public void setIdPartita(String idPartita) {
        this.idPartita = idPartita;
    }

    public String getGiocatore() {
        return giocatore;
    }

    public void setGiocatore(String giocatore) {
        this.giocatore = giocatore;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        this.stato = stato;
    }

    public int getColpiEffettuati() {
        return colpiEffettuati;
    }

    public void incrementaColpi() {
        this.colpiEffettuati++;
    }

    public void setCampo(Campo nuovoCampo) {
    }
}