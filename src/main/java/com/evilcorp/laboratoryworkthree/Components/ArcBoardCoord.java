package com.evilcorp.laboratoryworkthree.Components;

import javafx.scene.shape.Arc;
import com.evilcorp.laboratoryworkthree.classes.Coordinate;

public class ArcBoardCoord extends Arc {
    Coordinate coordinate;

    public ArcBoardCoord(double centerX, double centerY, double radiusX, double radiusY, double startAngle, double length) {
        super(centerX, centerY, radiusX, radiusY, startAngle, length);
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    public void setCoordinate(Coordinate coordinate) {
        if (this.coordinate == null) {
            this.coordinate = coordinate;
        }
    }

    @Override
    public String toString() {
        return "RectangleBoardCoord{" + "coordinate=" + coordinate + " setFill=" + getFill() + '}';
    }
}
