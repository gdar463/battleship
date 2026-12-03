package com.gdar463.battleship.model;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta il campo di battaglia, ovvero le celle e le navi
 */
public class Field {
    int x, y;
    List<Cell[]> cells;
    List<Ship> ships;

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

    public int getX() {
        return x;
    }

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

    public JsonArray getCellsAsJson(boolean hide) {
        JsonArrayBuilder out = Json.createArrayBuilder();
        for (Cell[] row : this.cells) {
            JsonArrayBuilder jsonRow = Json.createArrayBuilder();
            for (Cell cell : row) {
                CellType type = cell.type;
                if (hide && type == CellType.NAVE) {
                    type = CellType.ACQUA;
                }
                JsonObject currJson = Json.createObjectBuilder()
                        .add("coords", (cell.x + 'A') + Integer.toString(cell.y + 1))
                        .add("type", type.name())
                        .build();
                jsonRow.add(currJson);
            }
            out.add(jsonRow);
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

    public JsonArray getShipsAsJson() {
        JsonArrayBuilder ships = Json.createArrayBuilder();
        for (Ship ship : this.ships) {
            List<Cell> currCells = ship.getCells();
            boolean isDown = currCells.size() == 1 || currCells.getFirst().y != currCells.get(1).y;
            JsonObject currJson = Json.createObjectBuilder()
                    .add("cell", (currCells.getFirst().x + 'A') + Integer.toString(currCells.getFirst().y + 1))
                    .add("length", currCells.size())
                    .add("direction", isDown ? "DOWN" : "RIGHT")
                    .build();
            ships.add(currJson);
        }
        return ships.build();
    }

    public void setCells(List<Cell[]> cells) {
        this.cells = cells;
    }

    public void setShips(List<Ship> ships) {
        this.ships = ships;
    }

    public boolean setShips(JsonArray ships) {
        this.ships = new ArrayList<>(ships.size());
        for (int i = 0; i < ships.size(); i++) {
            JsonObject ship = ships.getJsonObject(i);
            if (!ship.containsKey("cell") || !ship.containsKey("length") || !ship.containsKey("direction")) {
                return false;
            }
            String cellStr = ship.getString("cell");
            String lengthStr = ship.getString("length");
            String directionStr = ship.getString("direction");
            int length = Integer.parseInt(lengthStr);
            boolean down = directionStr.equals("DOWN");
            ArrayList<Cell> currCells = new ArrayList<>(length);
            int curX = (cellStr.charAt(0) - 'A') * y;
            int curY = Integer.parseInt(cellStr.substring(1));
            for (int j = 0; j < length; j++) {
                Cell cell = cells.get(curX)[curY];
                if (down) {
                    curY++;
                    if (curY >= y) {
                        return false;
                    }
                } else {
                    curX++;
                    if (curX >= x) {
                        return false;
                    }
                }
                currCells.add(cell);
                cell.setType(CellType.NAVE);
            }
            this.ships.add(new Ship(currCells));
        }
        return true;
    }
}
