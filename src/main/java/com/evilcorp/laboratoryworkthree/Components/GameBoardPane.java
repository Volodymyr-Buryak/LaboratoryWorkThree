package com.evilcorp.laboratoryworkthree.Components;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Objects;
import java.util.ArrayList;
import java.util.Collections;
import javafx.scene.shape.Shape;
import javafx.scene.paint.Color;
import javafx.scene.layout.Pane;
import com.evilcorp.laboratoryworkthree.Enum.*;
import com.evilcorp.laboratoryworkthree.classes.Coordinate;

public class GameBoardPane extends Pane {
    private final Map<Coordinate, Color> cellColors;
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    public GameBoardPane(Pane pane) {
        setPrefSize(Objects.requireNonNull(pane).getPrefWidth(),
                Objects.requireNonNull(pane).getPrefHeight());
        this.cellColors = new HashMap<>();
    }

    public Map<Coordinate, Color> getCellColors() {
        return cellColors;
    }

    // ================ Drawing Board ===================
    public void drawBoard(int n, int size) {
        getChildren().clear();

        double centerX = getPrefWidth() / 2.0;
        double centerY = getPrefHeight() / 2.0;

        double totalWidth = n * size;
        double totalHeight = n * size;

        double startX = centerX - totalWidth / 2.0;
        double startY = centerY - totalHeight / 2.0;

        double arcRadius = size / 2.0;

        for (int row = 0; row < n + 2; row++) {
            for (int col = 0; col < n + 2; col++) {
                Coordinate coordinate = new Coordinate(row, col);

                if ((row != 0 && row != n + 1) && (col != 0 && col != n + 1)) {
                    createGrid(col, row, startX, startY, size);
                    cellColors.put(coordinate, Color.TRANSPARENT);
                }
                if ((col != 0 && col != n + 1) && row == 0) {
                    ArcBoardCoord arc = addArcToGrid(Side.TOP, col, arcRadius, startX, startY, totalWidth, totalHeight, size);
                    arc.setCoordinate(coordinate);
                    cellColors.put(coordinate, Color.TRANSPARENT);
                }
                if ((col != 0 && col != n + 1) && row == n + 1) {
                    ArcBoardCoord arc = addArcToGrid(Side.BOTTOM, col, arcRadius, startX, startY, totalWidth, totalHeight, size);
                    arc.setCoordinate(coordinate);
                    cellColors.put(coordinate, Color.TRANSPARENT);
                }
                if ((row != 0 && row != n + 1) && col == 0) {
                    ArcBoardCoord arc = addArcToGrid(Side.LEFT, row, arcRadius, startX, startY, totalWidth, totalHeight, size);
                    arc.setCoordinate(coordinate);
                    cellColors.put(coordinate, Color.TRANSPARENT);
                }
                if ((row != 0 && row != n + 1) && col == n + 1) {
                    ArcBoardCoord arc = addArcToGrid(Side.RIGHT, row, arcRadius, startX, startY, totalWidth, totalHeight, size);
                    arc.setCoordinate(coordinate);
                    cellColors.put(coordinate, Color.TRANSPARENT);
                }
            }
        }
    }

    private ArcBoardCoord addArcToGrid(Side side, int index, double arcRadius, double startX, double startY,
                               double totalWidth, double totalHeight, int size) {
        double x = 0, y = 0, startAngle = 0;

        switch (side) {
            case TOP -> {
                x = getCellCenter(startX, index, size);
                y = startY;
                startAngle = 0;
            }
            case BOTTOM -> {
                x = getCellCenter(startX, index, size);
                y = startY + totalHeight;
                startAngle = 180;
            }
            case LEFT -> {
                x = startX;
                y = getCellCenter(startY, index, size);
                startAngle = 90;
            }
            case RIGHT -> {
                x = startX + totalWidth;
                y = getCellCenter(startY, index, size);
                startAngle = 270;
            }
        }

        ArcBoardCoord arc = new ArcBoardCoord(x, y, arcRadius, arcRadius, startAngle, 180);
        styleShape(arc);
        getChildren().add(arc);
        return arc;
    }

    private double getCellCenter(double start, int index, double size) {
        return start + (index - 1) * size + size / 2.0;
    }

    private void createGrid(int col, int row, double startX, double startY, int size) {
        RectangleBoardCoord rect = new RectangleBoardCoord(row, col, size, size);
        styleShape(rect);
        rect.setLayoutX(startX + (col - 1) * size);
        rect.setLayoutY(startY + (row - 1) * size);
        getChildren().add(rect);
    }

    private void styleShape(Shape shape) {
        shape.setFill(Color.TRANSPARENT);
        shape.setStroke(Color.BLACK);
        shape.setStrokeWidth(2);
    }

    // ================== Game Logic =====================

    public static Color getColorOpposite(Color color) {
        return (color == Color.RED) ? Color.BLUE : Color.RED;
    }

    public static List<Coordinate> getNeighborCoordinates(Map<Coordinate, Color> cellColors, Coordinate coordinate) {
        List<Coordinate> neighbors = null;
        int x = coordinate.x();
        int y = coordinate.y();

        for (int[] dir : DIRECTIONS) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            Coordinate neighbor = new Coordinate(nx, ny);
            if (cellColors.containsKey(neighbor)) {
                if (neighbors == null) neighbors = new ArrayList<>(4);
                neighbors.add(neighbor);
            }
        }
        return (neighbors == null) ? Collections.emptyList() : neighbors;
    }

    public static boolean canPaintCell(Map<Coordinate, Color> cellColors, Coordinate coordinate, Color color) {
        if (cellColors.get(coordinate) != Color.TRANSPARENT) {
            return false;
        }
        Color oppositeColor = getColorOpposite(color);
        for (Coordinate coord : getNeighborCoordinates(cellColors, coordinate)) {
            if (cellColors.get(coord) == oppositeColor) {
                return false;
            }
        }
        return true;
    }

    public static List<Coordinate> getPossibleMoves(Map<Coordinate, Color> cellColors, Color color) {
        List<Coordinate> moves = new ArrayList<>(cellColors.size() / 2);
        Color transparent = Color.TRANSPARENT;
        for (Map.Entry<Coordinate, Color> entry : cellColors.entrySet()) {
            if (entry.getValue() == transparent && canPaintCell(cellColors, entry.getKey(), color)) {
                moves.add(entry.getKey());
            }
        }
        return moves;
    }

    /**
     * @param board      поточна мапа ігрового поля
     * @param color      колір гравця, для якого обчислюється оцінка позиції
     * @param level      рівень складності гри (EASY, MEDIUM, HARD)
     * @param boardSize  розмір ігрової дошки (SMALL, MEDIUM, LARGE)
     */
    public static int evaluateFunction(Map<Coordinate, Color> board, Color color, Level level, BoardSize boardSize) {
        Color opponent = getColorOpposite(color);
        List<Coordinate> myMoves = getPossibleMoves(board, color);
        List<Coordinate> opponentMoves = getPossibleMoves(board, opponent);

        if (myMoves.isEmpty()) {
            return -1000;
        }

        if (opponentMoves.isEmpty()) {
            return 1000;
        }

        if (level == Level.EASY && boardSize == BoardSize.SMALL) {
            System.out.println("Easy level, small board evaluation");
            return myMoves.size() * 5 + (int)(Math.random() * 10 - 5);
        }

        if ((level == Level.EASY || level == Level.MEDIUM) && (BoardSize.MEDIUM == boardSize || boardSize == BoardSize.SMALL)) {
            System.out.println("Easy or Medium level, small or medium board evaluation");
            return (myMoves.size() - opponentMoves.size()) * 10;
        }

        System.out.println("Hard level or large board evaluation");

        int score = (myMoves.size() - opponentMoves.size()) * 10;
        int borderCenter = (board.size() - 1) / 2;

        for (Coordinate c : myMoves) {
            int centerX = c.x();
            int centerY = c.y();
            if (Math.abs(centerX - borderCenter) <= 1 && Math.abs(centerY - borderCenter) <= 1) {
                score += 3;
            }
        }

        return score;
    }

    public static boolean isGameOver(Map<Coordinate, Color> cellColors) {
        return getPossibleMoves(cellColors, Color.RED).isEmpty() || getPossibleMoves(cellColors, Color.BLUE).isEmpty();
    }
}
