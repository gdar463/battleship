package com.gdar463.battleship.model;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta il campo di battaglia, ovvero le celle e le navi
 */
public class Field {
    int x, y;
    List<Cell[]> cells;
    List<Ship> ships;

    /**
     * Costruisce un nuovo campo, costituito da celle di tipo ACQUA
     */
    public Field(int x, int y) {
        this.x = x;
        this.y = y;
        cells = new ArrayList<>(y);
        for (int i = 0; i < y; i++) {
            Cell[] currArr = new Cell[x];
            for (int j = 0; j < x; j++) {
                currArr[j] = new Cell(j, i, CellType.ACQUA);
            }
            cells.add(currArr);
        }
    }

    /**
     * Ottiene la coordinata x della cella
     * @return coordinata x
     */
    public int getX() {
        return x;
    }

    /**
     * Ottiene la coordinata y della cella
     * @return coordinata y
     */
    public int getY() {
        return y;
    }

    /**
     * Ottiene le celle
     *
     * @return lista di celle
     */
    public List<Cell[]> getCells() {
        return cells;
    }

    /**
     * Ottiene le celle in un array json
     *
     * @param hide se true "nasconde" le celle di tipo NAVE trasformandole in tipo ACQUA
     * @return array json contenente le righe in formato csv
     */
    public JsonArray getCellsAsJson(boolean hide) {
        JsonArrayBuilder out = Json.createArrayBuilder();
        for (Cell[] row : this.cells) {
            StringBuilder csvRow = new StringBuilder();
            for (Cell cell : row) {
                CellType type = cell.type;
                if (hide && type == CellType.NAVE) {
                    type = CellType.ACQUA;
                }
                csvRow.append(type.getLetter()).append(",");
            }
            csvRow.deleteCharAt(csvRow.length() - 1);
            out.add(csvRow.toString());
        }
        return out.build();
    }

    /**
     * Ottiene le navi
     *
     * @return lista di navi
     */
    public List<Ship> getShips() {
        return ships;
    }

    /**
     * Ottiene le navi in un array json
     *
     * @return array json contenente le navi (costituite da "cell", "length" e, se length>1, "direction")
     */
    public JsonArray getShipsAsJson() {
        JsonArrayBuilder ships = Json.createArrayBuilder();
        for (Ship ship : this.ships) {
            List<Cell> currCells = ship.getCells();
            boolean isDown = currCells.size() == 1 || currCells.getFirst().y != currCells.get(1).y;
            JsonObjectBuilder currJson = Json.createObjectBuilder()
                    .add("cell", (char) (currCells.getFirst().x + 'A') + Integer.toString(currCells.getFirst().y + 1))
                    .add("length", currCells.size());
            currJson.add("direction", isDown ? "DOWN" : "RIGHT");
            ships.add(currJson.build());
        }
        return ships.build();
    }

    /**
     * Setta le celle
     *
     * @param cells lista di celle
     */
    public void setCells(List<Cell[]> cells) {
        this.cells = cells;
    }

    /**
     * Setta le navi da una lista
     *
     * @param ships lista di navi
     */
    public void setShips(List<Ship> ships) {
        this.ships = ships;
    }

    /**
     * Sette le navi da un array json
     *
     * @param ships array json contenente le navi (costituite da "cell", "length" e, se length>1, "direction")
     * @return true se l'array json era valido, se no falso
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean setShips(JsonArray ships) {
        ArrayList<Ship> out = new ArrayList<>(ships.size());
        for (int i = 0; i < ships.size(); i++) {
            JsonObject ship = ships.getJsonObject(i);
            if (!ship.containsKey("cell") || !ship.containsKey("length")) {
                return false;
            }
            String cellStr = ship.getString("cell");
            int length = ship.getInt("length");
            if (length > 1 && !ship.containsKey("direction")) {
                return false;
            }
            String directionStr = ship.getString("direction");
            boolean down = directionStr.equals("DOWN");
            ArrayList<Cell> currCells = new ArrayList<>(length);
            int curX = Integer.parseInt(cellStr.substring(1)) - 1;
            int curY = (cellStr.charAt(0) - 'A');
            for (int j = 0; j < length; j++) {
                Cell cell = cells.get(curX)[curY];
                if (cell.getType() == CellType.NAVE) {
                    return false;
                }
                if (down) {
                    curX++;
                    if (curX >= x) {
                        return false;
                    }
                } else {
                    curY++;
                    if (curY >= y) {
                        return false;
                    }
                }
                currCells.add(cell);
                cell.setType(CellType.NAVE);
            }
            this.ships.add(new Ship(currCells));
        }
        this.ships = out;
        return true;
    }
}
