package com.evilcorp.laboratoryworkthree;

import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.Node;
import java.util.Objects;
import javafx.concurrent.Task;
import javafx.scene.shape.Shape;
import javafx.scene.paint.Color;
import javafx.scene.layout.Pane;
import javafx.application.Platform;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.ComboBox;
import com.evilcorp.laboratoryworkthree.Enum.*;
import com.evilcorp.laboratoryworkthree.classes.MiniMax;
import com.evilcorp.laboratoryworkthree.classes.Coordinate;
import com.evilcorp.laboratoryworkthree.classes.DialogWindow;
import com.evilcorp.laboratoryworkthree.Components.GameBoardPane;
import com.evilcorp.laboratoryworkthree.Components.ArcBoardCoord;
import com.evilcorp.laboratoryworkthree.Components.RectangleBoardCoord;

public class Controller {
    // FXML components
    @FXML
    private Pane pane;
    @FXML
    private ComboBox<BoardSize> comboBoxSize;
    @FXML
    private ComboBox<String> comboBoxColor;
    @FXML
    private ComboBox<Level> difficultySelector;

    // Field game
    private GameBoardPane gameBoardPane;
    public static final int SIZE_CELL = 50;

    @FXML
    public void initialize() {
        InitComboBox();
        InitGameBoard();
    }

    private void InitComboBox() {
        comboBoxColor.getItems().setAll(getNameColor(Color.RED), getNameColor(Color.BLUE));
        comboBoxColor.getSelectionModel().selectFirst();

        comboBoxSize.getItems().setAll(BoardSize.SMALL, BoardSize.MEDIUM);
        comboBoxSize.getSelectionModel().selectFirst();

        difficultySelector.getItems().setAll(Level.EASY, Level.MEDIUM, Level.HARD);
        difficultySelector.getSelectionModel().selectFirst();
    }

    private void InitGameBoard() {
        gameBoardPane = new GameBoardPane(pane);
        pane.getChildren().add(gameBoardPane);
        gameBoardPane.drawBoard(comboBoxSize.getValue().getSize(), SIZE_CELL);
    }

    public static String getNameColor(Color c) {
        if (c.equals(Color.RED)) return "RED";
        if (c.equals(Color.BLUE)) return "BLUE";
        return "UNKNOWN";
    }

    @FXML
    private void comboBoxSizeChanged() {
        gameBoardPane.drawBoard(comboBoxSize.getValue().getSize(), SIZE_CELL);
    }

    @FXML
    private void showGuideGame() {
        DialogWindow.showGuide();
    }

    @FXML
    private void ButtonNewGame() {
        setDisableControls(false);
        gameBoardPane.setDisable(false);
        gameBoardPane.drawBoard(comboBoxSize.getValue().getSize(), SIZE_CELL);
    }

    @FXML
    private void MouseClickedInShape(MouseEvent event) {
        Node node = event.getPickResult().getIntersectedNode();
        Color color = Color.valueOf(comboBoxColor.getValue());
        if (node instanceof Shape shape) {
            setShapeColor(shape, color, gameBoardPane.getCellColors());
        }
    }

    private void setShapeColor(Shape shape, Color color, Map<Coordinate, Color> cellColors) {
        setDisableControls(true);
        if (shape instanceof ArcBoardCoord arc) {
            Coordinate coord = arc.getCoordinate();
            if (GameBoardPane.canPaintCell(cellColors, coord, color)) {
                arc.setFill(color);
                cellColors.put(coord, color);
                startAIMove(color);
            }
        } else if (shape instanceof RectangleBoardCoord rect) {
            Coordinate coord = rect.getCoordinate();
            if (GameBoardPane.canPaintCell(cellColors, coord, color)) {
                rect.setFill(color);
                cellColors.put(coord, color);
                startAIMove(color);
            }
        }
    }

    private void startAIMove(Color playerColor) {
        Map<Coordinate, Color> cellColors = gameBoardPane.getCellColors();
        Color miniMaxColor = GameBoardPane.getColorOpposite(playerColor);
        int depth = difficultySelector.getValue().getDepth();

        Task<Coordinate> miniMaxTask = new Task<>() {
            @Override
            protected Coordinate call() {
                return MiniMax.findBestMove(cellColors, depth, miniMaxColor,
                        difficultySelector.getValue(), comboBoxSize.getValue());
            }
        };

        miniMaxTask.setOnSucceeded(_ -> {
            Coordinate aiMove = miniMaxTask.getValue();
            if (aiMove == null) {
                gameBoardPane.setDisable(true);
                DialogWindow.showWinDialog(playerColor);
                return;
            }

            Shape aiShape = Objects.requireNonNull(findShapeByCoordinate(aiMove));
            aiShape.setFill(miniMaxColor);
            cellColors.put(aiMove, miniMaxColor);

            if (GameBoardPane.getPossibleMoves(cellColors, playerColor).isEmpty()) {
                gameBoardPane.setDisable(true);
                DialogWindow.showGameOverDialog(miniMaxColor);
            }
        });

        miniMaxTask.setOnFailed(_ -> {
            Throwable error = miniMaxTask.getException();
            System.err.println("AI task failed: " + error.getMessage());
            setDisableControls(false);
            Platform.exit();
            System.exit(1);
        });

        new Thread(miniMaxTask).start();
    }

    private Shape findShapeByCoordinate(Coordinate coordinate) {
        for (Node node : gameBoardPane.getChildren()) {
            System.out.println(node);
            if (node instanceof Shape shape) {
                Coordinate coord = extractCoordinateFromShape(shape);
                if (coord != null && coord.equals(coordinate)) {
                    return shape;
                }
            }
        }
        return null;
    }

    private Coordinate extractCoordinateFromShape(Shape shape) {
        if (shape instanceof ArcBoardCoord arc) {
            return arc.getCoordinate();
        } else if (shape instanceof RectangleBoardCoord rect) {
            return rect.getCoordinate();
        }
        return null;
    }

    private void setDisableControls(boolean disable) {
        comboBoxColor.setDisable(disable);
        comboBoxSize.setDisable(disable);
        difficultySelector.setDisable(disable);
    }
}