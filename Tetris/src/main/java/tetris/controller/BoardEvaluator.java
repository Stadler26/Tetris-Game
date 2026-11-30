package tetris.controller;

import tetris.model.GameBoard;

import java.util.Objects;

/** Evaluates a simulated board using the lecturer-provided Tetris heuristic. */
public final class BoardEvaluator {
    public int evaluate(GameBoard board, int clearedLines) {
        Objects.requireNonNull(board, "board");

        int[] columnHeights = columnHeights(board);
        int height = maximumHeight(columnHeights);
        int holes = holes(board);
        int bumpiness = bumpiness(columnHeights);

        return (-4 * height)
                + (3 * clearedLines)
                - (5 * holes)
                - (2 * bumpiness);
    }

    private int[] columnHeights(GameBoard board) {
        int[] heights = new int[board.columns()];
        for (int column = 0; column < board.columns(); column++) {
            for (int row = 0; row < board.rows(); row++) {
                if (board.cellAt(row, column) != null) {
                    heights[column] = board.rows() - row;
                    break;
                }
            }
        }
        return heights;
    }

    private int maximumHeight(int[] columnHeights) {
        int maximum = 0;
        for (int height : columnHeights) {
            maximum = Math.max(maximum, height);
        }
        return maximum;
    }

    private int holes(GameBoard board) {
        int holes = 0;
        for (int column = 0; column < board.columns(); column++) {
            boolean occupiedCellSeen = false;
            for (int row = 0; row < board.rows(); row++) {
                if (board.cellAt(row, column) != null) {
                    occupiedCellSeen = true;
                } else if (occupiedCellSeen) {
                    holes++;
                }
            }
        }
        return holes;
    }

    private int bumpiness(int[] columnHeights) {
        int bumpiness = 0;
        for (int column = 0; column < columnHeights.length - 1; column++) {
            bumpiness += Math.abs(columnHeights[column] - columnHeights[column + 1]);
        }
        return bumpiness;
    }
}
