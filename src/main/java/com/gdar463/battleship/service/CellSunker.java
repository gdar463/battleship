package com.gdar463.battleship.service;

import com.gdar463.battleship.model.Cell;
import com.gdar463.battleship.model.CellType;
import com.gdar463.battleship.model.Field;
import com.gdar463.battleship.model.Ship;

import java.util.List;

/**
 * Servizio dedicato a colpire le celle e, se necessario, affondare le navi
 */
public class CellSunker {
    public enum Outcome {
        MANCATO,
        COLPITO,
        AFFONDATO,
        FINITO,
        INVALIDO
    }

    /**
     * Affonda la cella richiesta
     *
     * @param field campo di battaglia
     * @param x     riga della cella, a partire da 0
     * @param y     colonna della cella, a partire da 0
     * @throws RuntimeException se la cella richiesta era già stata colpita
     */
    public static Outcome sunkCell(Field field, int x, int y) throws RuntimeException {
        // Ottengo la cella richiesta
        Cell cell = field.getCells().get(y)[x];

        // Controllo se era acqua
        if (cell.getType() == CellType.ACQUA) {
            cell.setType(CellType.MANCATO);
            return Outcome.MANCATO;
            // Controllo se era una nave
        } else if (cell.getType() == CellType.NAVE) {
            cell.setType(CellType.COLPITA);

            // Scorro tutte le navi e controllo se ce ne sono ancora in piedi
            List<Ship> ships = field.getShips();
            int count = ships.size();
            boolean isThisSunk = false;
            for (Ship ship : ships) {
                if (ship.isSunk()) {
                    if (ship.getCells().contains(cell)) {
                        isThisSunk = true;
                    }
                    count--;
                }
            }
            if (count == 0) {
                return Outcome.FINITO;
            }
            if (isThisSunk) {
                return Outcome.AFFONDATO;
            }
            return Outcome.COLPITO;
        } else {
            return Outcome.INVALIDO;
        }
    }
}
