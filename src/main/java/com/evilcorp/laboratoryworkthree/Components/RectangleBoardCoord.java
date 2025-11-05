package com.evilcorp.laboratoryworkthree.Components;

import com.evilcorp.laboratoryworkthree.classes.Coordinate;
import javafx.scene.shape.Rectangle;

public class RectangleBoardCoord extends Rectangle {
    private final Coordinate coordinate;

    public RectangleBoardCoord(int row, int col, double width, double height) {
        super(width, height);
        coordinate = new Coordinate(row, col);
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    @Override
    public String toString() {
        return "RectangleBoardCoord{" + "coordinate=" + coordinate + " setFill=" + getFill() + '}';
    }
}
