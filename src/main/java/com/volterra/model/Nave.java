package com.volterra.model;

import java.util.ArrayList;
import java.util.List;

/** Bean che rappresenta una nave, formata da una lista di celle. */
public class Nave {

    private List<com.volterra.model.Cella> celle = new ArrayList<>();

    public List<com.volterra.model.Cella> getCelle() {
        return celle;
    }

    public void setCelle(List<com.volterra.model.Cella> celle) {
        this.celle = celle;
    }

    public int getLunghezza() {
        return celle.size();
    }
}
