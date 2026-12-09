package com.volterra.model;
import java.util.List;

public class PartitaPayloads {

    public record CreaPartitaRequest(String giocatore, String percorsoCsv) {}

    public record ColpisciRequest(int riga, int colonna) {}

    public record AggiornaCampoRequest(List<String> righeCsv) {}

    public record AggiornaStatoRequest(String stato) {} // "in_corso", "pausa", "terminata"

    public record RispostaColpo(
            String messaggio,
            String statoPartita,
            int naviRimanenti,
            int colpiEffettuati
    ) {}

    public record StatoPartitaResponse(
            String idPartita,
            String giocatore,
            String stato,
            int naviTotali,
            int naviAffondate,
            char[][] grigliaVisibile
    ) {}
}