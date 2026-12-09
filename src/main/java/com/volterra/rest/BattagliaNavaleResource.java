package com.volterra.rest;

import com.volterra.model.Campo;
import com.volterra.model.Cella;
import com.volterra.model.Nave;
import com.volterra.model.StatisticheGiocatore;
import com.volterra.model.CsvService;
import com.volterra.model.GiocoService;
import com.volterra.model.LetturaService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Path("/partite")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BattagliaNavaleResource {

    private static final Map<String, Campo> partiteDb = new ConcurrentHashMap<>();
    private static final Map<String, StatisticheGiocatore> classificaDb = new ConcurrentHashMap<>();

    private final CsvService csvService = new CsvService();
    private final LetturaService letturaService = new LetturaService();
    private final GiocoService giocoService = new GiocoService();

    // 1. POST: Crea partita (/api/partite?giocatore=Mario&file=campo.csv)
    @POST
    public Response creaPartita(
            @QueryParam("giocatore") @DefaultValue("Giocatore1") String giocatore,
            @QueryParam("file") @DefaultValue("campo.csv") String percorso) {

        String id = UUID.randomUUID().toString().substring(0, 8);
        try {
            csvService.creaCsvSeNonEsiste(percorso);
            Campo campo = letturaService.leggiCsv(percorso);
            campo.setIdPartita(id);
            campo.setGiocatore(giocatore);
            campo.setStato("in_corso");

            partiteDb.put(id, campo);
            classificaDb.putIfAbsent(giocatore, new StatisticheGiocatore(giocatore));

            return Response.status(Response.Status.CREATED)
                    .entity(Map.of(
                            "idPartita", id,
                            "giocatore", giocatore,
                            "stato", campo.getStato(),
                            "naviTrovate", campo.getNavi().size()
                    ))
                    .build();
        } catch (IOException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("errore", e.getMessage()))
                    .build();
        }
    }

    // 2. GET: Elenca tutte le partite (/api/partite?stato=in_corso)
    @GET
    public Response listaPartite(@QueryParam("stato") String filtroStato) {
        List lista = partiteDb.values().stream()
                .filter(c -> filtroStato == null || filtroStato.isBlank() || c.getStato().equalsIgnoreCase(filtroStato))
                .map(c -> Map.<String, Object>of(
                        "idPartita", c.getIdPartita(),
                        "giocatore", c.getGiocatore(),
                        "stato", c.getStato(),
                        "colpiEffettuati", c.getColpiEffettuati()
                ))
                .collect(Collectors.toList());

        return Response.ok(lista).build();
    }

    // 3. GET: Stato della griglia (/api/partite/{id}?nascondi=true)
    @GET
    @Path("/{id}")
    public Response getCampo(
            @PathParam("id") String id,
            @QueryParam("nascondi") @DefaultValue("true") boolean nascondi) {

        Campo campo = getCampoOrThrow(id);
        Cella[][] m = campo.getMatrice();
        char[][] griglia = new char[m.length][m[0].length];

        for (int r = 0; r < m.length; r++) {
            for (int c = 0; c < m[r].length; c++) {
                char s = m[r][c].getStato();
                griglia[r][c] = (nascondi && s == 'N') ? 'A' : s;
            }
        }

        int naviAffondate = (int) campo.getNavi().stream()
                .filter(giocoService::naveAffondata)
                .count();

        return Response.ok(Map.of(
                "idPartita", campo.getIdPartita(),
                "giocatore", campo.getGiocatore(),
                "stato", campo.getStato(),
                "colpiEffettuati", campo.getColpiEffettuati(),
                "naviTotali", campo.getNavi().size(),
                "naviAffondate", naviAffondate,
                "griglia", griglia
        )).build();
    }

    // 4. PUT: Sovrascrive il campo (/api/partite/{id}/campo)
    @PUT
    @Path("/{id}/campo")
    public Response aggiornaCampo(@PathParam("id") String id, List<String> righeCsv) {
        Campo vecchioCampo = getCampoOrThrow(id);
        if (righeCsv == null || righeCsv.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("errore", "La griglia non può essere vuota"))
                    .build();
        }

        Cella[][] nuovaMatrice = new Cella[righeCsv.size()][];
        for (int r = 0; r < righeCsv.size(); r++) {
            String[] val = righeCsv.get(r).trim().split(",");
            nuovaMatrice[r] = new Cella[val.length];
            for (int c = 0; c < val.length; c++) {
                nuovaMatrice[r][c] = new Cella(r, c, val[c].trim().charAt(0));
            }
        }

        Campo nuovoCampo = new Campo(vecchioCampo.getIdPartita(), vecchioCampo.getGiocatore());
        nuovoCampo.setMatrice(nuovaMatrice);
        nuovoCampo.setNavi(estraiNavi(nuovaMatrice));
        nuovoCampo.setStato("in_corso");

        partiteDb.put(id, nuovoCampo);

        return Response.ok(Map.of(
                "messaggio", "Campo aggiornato",
                "naviRilevate", nuovoCampo.getNavi().size()
        )).build();
    }

    // 5. POST: Colpisce una cella (/api/partite/{id}/colpisci?riga=2&colonna=3)
    @POST
    @Path("/{id}/colpisci")
    public Response colpisci(
            @PathParam("id") String id,
            @QueryParam("riga") int riga,
            @QueryParam("colonna") int colonna) {

        Campo campo = getCampoOrThrow(id);
        if (!"in_corso".equals(campo.getStato())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("errore", "La partita non è in corso"))
                    .build();
        }

        String risultato = giocoService.colpisci(campo, riga, colonna);
        campo.incrementaColpi();

        StatisticheGiocatore stats = classificaDb.computeIfAbsent(
                campo.getGiocatore(), StatisticheGiocatore::new);
        stats.incrementaColpi();

        if (giocoService.tutteAffondate(campo)) {
            campo.setStato("terminata");
            stats.incrementaVittorie();
        }

        int naviRimanenti = (int) campo.getNavi().stream()
                .filter(n -> !giocoService.naveAffondata(n))
                .count();

        return Response.ok(Map.of(
                "risultato", risultato,
                "statoPartita", campo.getStato(),
                "naviRimanenti", naviRimanenti,
                "colpiEffettuati", campo.getColpiEffettuati()
        )).build();
    }

    // 6. PATCH: Cambia stato (/api/partite/{id}/stato?valore=pausa)
    @PATCH
    @Path("/{id}/stato")
    public Response cambiaStato(@PathParam("id") String id, @QueryParam("valore") String valore) {
        Campo campo = getCampoOrThrow(id);
        if (valore == null || !List.of("in_corso", "pausa", "terminata").contains(valore.toLowerCase())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("errore", "Valori ammessi: in_corso, pausa, terminata"))
                    .build();
        }
        campo.setStato(valore.toLowerCase());
        return Response.ok(Map.of("idPartita", id, "stato", campo.getStato())).build();
    }

    // 7. DELETE: Elimina partita (/api/partite/{id})
    @DELETE
    @Path("/{id}")
    public Response eliminaPartita(@PathParam("id") String id) {
        if (partiteDb.remove(id) == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("errore", "Partita non trovata"))
                    .build();
        }
        return Response.noContent().build();
    }

    // 8. GET: Classifica ordinata per vittorie (/api/partite/classifica)
    @GET
    @Path("/classifica")
    public Response getClassifica() {
        List<StatisticheGiocatore> classifica = classificaDb.values().stream()
                .sorted(Comparator.comparingInt(StatisticheGiocatore::getPartiteVinte).reversed())
                .collect(Collectors.toList());

        return Response.ok(classifica).build();
    }

    // --- METODI HELPER ---

    private Campo getCampoOrThrow(String id) {
        Campo campo = partiteDb.get(id);
        if (campo == null) {
            throw new WebApplicationException(
                    Response.status(Response.Status.NOT_FOUND)
                            .entity(Map.of("errore", "Partita non trovata"))
                            .build()
            );
        }
        return campo;
    }

    private List<Nave> estraiNavi(Cella[][] m) {
        List<Nave> navi = new ArrayList<>();
        boolean[][] visitata = new boolean[m.length][m[0].length];
        for (int r = 0; r < m.length; r++) {
            for (int c = 0; c < m[r].length; c++) {
                if (m[r][c].getStato() == 'N' && !visitata[r][c]) {
                    Nave nave = new Nave();
                    unisciCelle(m, r, c, visitata, nave);
                    navi.add(nave);
                }
            }
        }
        return navi;
    }

    private void unisciCelle(Cella[][] m, int r, int c, boolean[][] visitata, Nave nave) {
        if (r < 0 || c < 0 || r >= m.length || c >= m[r].length) return;
        if (visitata[r][c] || m[r][c].getStato() != 'N') return;
        visitata[r][c] = true;
        nave.getCelle().add(m[r][c]);
        unisciCelle(m, r + 1, c, visitata, nave);
        unisciCelle(m, r - 1, c, visitata, nave);
        unisciCelle(m, r, c + 1, visitata, nave);
        unisciCelle(m, r, c - 1, visitata, nave);
    }
}