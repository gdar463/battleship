package com.volterra.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/** Legge il file csv e lo trasforma in matrice + lista di navi. */
public class LetturaService {

    private static final Logger log = Logger.getLogger(LetturaService.class.getName());

    public Campo leggiCsv(String percorso) throws IOException {
        log.info("Lettura del file " + percorso);
        List<String> righe = Files.readAllLines(Paths.get(percorso));

        Cella[][] matrice = new Cella[righe.size()][];
        for (int r = 0; r < righe.size(); r++) {
            String[] valori = righe.get(r).trim().split(",");
            matrice[r] = new Cella[valori.length];
            for (int c = 0; c < valori.length; c++) {
                matrice[r][c] = new Cella(r, c, valori[c].trim().charAt(0));
            }
        }

        List <Nave> navi = new ArrayList<>();

        Campo campo = new Campo(matrice, navi);
        campo.setMatrice(matrice);
        campo.setNavi(trovaNavi(matrice));
        log.info("Matrice " + matrice.length + "x" + matrice[0].length
                + " creata, navi trovate: " + campo.getNavi().size());
        return campo;
    }

    /** Le navi non sono attaccate: basta unire le N vicine (su, giu, sinistra, destra). */
    private List<Nave> trovaNavi(Cella[][] m) {
        List<Nave> navi = new ArrayList<>();
        boolean[][] visitata = new boolean[m.length][m[0].length];

        for (int r = 0; r < m.length; r++) {
            for (int c = 0; c < m[r].length; c++) {
                if (m[r][c].getStato() == 'N' && !visitata[r][c]) {
                    Nave nave = new Nave();
                    aggiungiCelle(m, r, c, visitata, nave);
                    navi.add(nave);
                }
            }
        }
        return navi;
    }

    private void aggiungiCelle(Cella[][] m, int r, int c, boolean[][] visitata, Nave nave) {
        if (r < 0 || c < 0 || r >= m.length || c >= m[r].length) return;
        if (visitata[r][c] || m[r][c].getStato() != 'N') return;

        visitata[r][c] = true;
        nave.getCelle().add(m[r][c]);
        aggiungiCelle(m, r + 1, c, visitata, nave);
        aggiungiCelle(m, r - 1, c, visitata, nave);
        aggiungiCelle(m, r, c + 1, visitata, nave);
        aggiungiCelle(m, r, c - 1, visitata, nave);
    }
}
