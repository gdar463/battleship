package com.volterra.model;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        String percorso = args.length > 0 ? args[0] : "campo.csv";

        new CsvService().creaCsvSeNonEsiste(percorso);

        LetturaService lettura = new LetturaService();
        GiocoService gioco = new GiocoService();
        com.volterra.model.Campo campo = lettura.leggiCsv(percorso);

        Scanner in = new Scanner(System.in);
        System.out.println("=== BATTAGLIA NAVALE === (scrivi -1 per uscire)");

        while (!gioco.tutteAffondate(campo)) {
            gioco.stampaCampo(campo, true);
            System.out.print("Riga: ");
            int riga = in.nextInt();
            if (riga == -1) break;
            System.out.print("Colonna: ");
            int colonna = in.nextInt();

            System.out.println(">>> " + gioco.colpisci(campo, riga, colonna));
        }

        System.out.println("Campo finale:");
        gioco.stampaCampo(campo, false);
    }
}
