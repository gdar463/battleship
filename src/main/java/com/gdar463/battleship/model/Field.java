package com.gdar463.battleship.model;

import com.gdar463.battleship.service.CsvReader;
import com.gdar463.battleship.service.ShipDetector;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;

import java.io.FileNotFoundException;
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
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
    /**
     * Ottiene le celle
     * @return lista di celle
     */
    public List<Cell[]> getCells() {
        return cells;
    }
    /**
     * Ottiene le navi
     * @return lista di navi
     */
    public List<Ship> getShips() {
        return ships;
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
            for (int j = 0; j < length; j++) {

            }
            this.ships.add(new Ship())
        }
        return true;
    }
}
