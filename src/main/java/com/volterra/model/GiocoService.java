package com.volterra.model;

import java.util.logging.Logger;

/** Servizi di gioco: colpire una cella, controllare navi affondate e vittoria. */
public class GiocoService {

    private static final Logger log = Logger.getLogger(GiocoService.class.getName());

    /** Restituisce un messaggio con il risultato del colpo. */
    public String colpisci(Campo campo, int riga, int colonna) {
        com.volterra.model.Cella[][] m = campo.getMatrice();

        if (riga < 0 || colonna < 0 || riga >= m.length || colonna >= m[0].length) {
            log.warning("Cella (" + riga + "," + colonna + ") fuori dal campo");
            return "Cella fuori dal campo!";
        }

        Cella cella = m[riga][colonna];
        log.info("Colpo sulla cella (" + riga + "," + colonna + "), contiene " + cella.getStato());

        if (cella.getStato() == 'A') {
            cella.setStato('M');
            log.info("Acqua -> Mancato (A diventa M)");
            return "Mancato!";
        }

        if (cella.getStato() == 'N') {
            cella.setStato('C');
            log.info("Nave colpita (N diventa C)");
            String risultato = "Colpita!";

            Nave nave = trovaNave(campo, cella);
            if (naveAffondata(nave)) {
                log.info("La nave di lunghezza " + nave.getLunghezza() + " e' affondata");
                risultato = "Colpita e affondata (lunghezza " + nave.getLunghezza() + ")!";
            }
            if (tutteAffondate(campo)) {
                log.info("Tutte le navi sono state affondate");
                risultato = risultato + " HAI VINTO: tutte le navi affondate!";
            }
            return risultato;
        }

        log.info("Cella gia' colpita in precedenza");
        return "Hai gia' colpito questa cella!";
    }

    private Nave trovaNave(Campo campo, Cella cella) {
        for (Nave nave : campo.getNavi()) {
            if (nave.getCelle().contains(cella)) {
                return nave;
            }
        }
        return null;
    }

    public boolean naveAffondata(Nave nave) {
        for (Cella c : nave.getCelle()) {
            if (c.getStato() == 'N') {
                return false;
            }
        }
        return true;
    }

    public boolean tutteAffondate(Campo campo) {
        for (Nave nave : campo.getNavi()) {
            if (!naveAffondata(nave)) {
                return false;
            }
        }
        return true;
    }

    /** Stampa il campo; se nascondi = true le N non colpite appaiono come acqua. */
    public void stampaCampo(Campo campo, boolean nascondi) {
        Cella[][] m = campo.getMatrice();
        System.out.print("   ");
        for (int c = 0; c < m[0].length; c++) {
            System.out.printf("%2d ", c);
        }
        System.out.println();
        for (int r = 0; r < m.length; r++) {
            System.out.printf("%2d ", r);
            for (int c = 0; c < m[r].length; c++) {
                char s = m[r][c].getStato();
                if (nascondi && s == 'N') s = 'A';
                System.out.print(" " + s + " ");
            }
            System.out.println();
        }
    }
}
