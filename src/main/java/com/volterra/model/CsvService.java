package com.volterra.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.logging.Logger;

/** Crea il file csv del campo di battaglia (se non esiste ancora). */
public class CsvService {

    private static final Logger log = Logger.getLogger(CsvService.class.getName());

    // Campo 12x12: 1 nave da 5, 2 da 4, 3 da 3, 5 da 2, 5 da 1 (nessuna nave attaccata)
    private static final String[] RIGHE = {
        "A,A,A,N,A,A,A,A,A,N,A,A",
        "A,N,A,A,A,A,A,A,A,A,A,A",
        "A,A,A,N,N,A,N,N,N,N,N,A",
        "N,A,A,A,A,A,A,A,A,A,A,A",
        "N,A,A,A,A,A,N,A,N,N,A,A",
        "N,A,A,A,N,A,N,A,A,A,A,A",
        "N,A,A,A,N,A,N,A,A,A,N,N",
        "A,A,A,A,N,A,A,A,A,A,A,A",
        "A,A,A,A,A,A,N,N,N,A,A,A",
        "N,N,N,N,A,A,A,A,A,A,A,A",
        "A,A,A,A,A,A,A,N,A,A,N,A",
        "N,A,N,A,A,A,A,N,A,A,N,A"
    };

    public void creaCsvSeNonEsiste(String percorso) throws IOException {
        if (Files.exists(Paths.get(percorso))) {
            log.info("Il file " + percorso + " esiste gia'");
            return;
        }
        Files.write(Paths.get(percorso), Arrays.asList(RIGHE));
        log.info("File " + percorso + " creato");
    }
}
