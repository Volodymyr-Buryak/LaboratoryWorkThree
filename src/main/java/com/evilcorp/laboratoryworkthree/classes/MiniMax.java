package com.evilcorp.laboratoryworkthree.classes;

import java.util.Map;
import javafx.scene.paint.Color;
import com.evilcorp.laboratoryworkthree.Enum.*;
import com.evilcorp.laboratoryworkthree.Components.GameBoardPane;

public final class MiniMax {
    /**
     * @param cellColors - ігрове поле з кольорами клітинок
     * @param searchDepth - глибина пошуку
     * @param minMaxColor - колір гравця, для якого шукається найкращий хід
     * @param level - рівень складності гри
     * @param boardSize - розмір ігрового поля
     * @return найкраща координата ходу для гравця з кольором minMaxColor
     */
    public static Coordinate findBestMove(Map<Coordinate, Color> cellColors, int searchDepth, Color minMaxColor, Level level, BoardSize boardSize) {
        int bestValue = Integer.MIN_VALUE;
        Coordinate bestMove = null;
        Color opponent = GameBoardPane.getColorOpposite(minMaxColor);
        for (Coordinate move : GameBoardPane.getPossibleMoves(cellColors, minMaxColor)) {
            cellColors.put(move, minMaxColor);
            int moveValue = minimax(cellColors, searchDepth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, false, opponent, level, boardSize);
            cellColors.put(move, Color.TRANSPARENT);
            if (moveValue > bestValue) {
                bestValue = moveValue;
                bestMove = move;
            }
        }
        return bestMove;
    }

    /**
    @param cellColors - ігрове поле з кольорами клітинок
    @param depth - глибина пошуку
    @param alpha - найкраще значення для максимізуючого гравця
    @param beta - найкраще значення для мінімізуючого гравця
    @param isMaximizing - чи є поточний гравець максимізуючим
    @param currentPlayer - колір поточного гравця
    @param level - рівень складності гри
    @param boardSize - розмір ігрового поля
    @return оцінка поточного стану ігрового поля
     */
    private static int minimax(Map<Coordinate, Color> cellColors, int depth, int alpha, int beta,
                               boolean isMaximizing, Color currentPlayer, Level level, BoardSize boardSize) {

        if (depth == 0 || GameBoardPane.isGameOver(cellColors)) {
            return GameBoardPane.evaluateFunction(cellColors, GameBoardPane.getColorOpposite(currentPlayer), level, boardSize);
        }

        Color opponent = GameBoardPane.getColorOpposite(currentPlayer);
        if (isMaximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (Coordinate move : GameBoardPane.getPossibleMoves(cellColors, currentPlayer)) {
                Color oldColor = cellColors.get(move);
                cellColors.put(move, currentPlayer);
                int eval = minimax(cellColors, depth - 1, alpha, beta, false, opponent, level, boardSize);
                cellColors.put(move, oldColor);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (Coordinate move : GameBoardPane.getPossibleMoves(cellColors, currentPlayer)) {
                Color oldColor = cellColors.get(move);
                cellColors.put(move, currentPlayer);
                int eval = minimax(cellColors, depth - 1, alpha, beta, true, opponent, level, boardSize);
                cellColors.put(move, oldColor);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }
}
