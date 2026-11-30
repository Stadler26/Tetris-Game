package tetris.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import tetris.model.GameBoard;
import tetris.model.IShape;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoardEvaluatorTest {
    private final BoardEvaluator evaluator = new BoardEvaluator();

    @Test
    void emptyBoardHasZeroEvaluation() {
        assertEquals(0, evaluator.evaluate(new GameBoard(6, 5), 0));
    }

    @Test
    void usesMaximumColumnHeight() {
        GameBoard board = new GameBoard(6, 5);
        lockHorizontalI(board, 4);

        // Heights [1, 1, 1, 1, 0]: height 1, no holes, bumpiness 1.
        assertEquals(-6, evaluator.evaluate(board, 0));
    }

    @Test
    void countsEmptyCellsBelowOccupiedCellsAsHoles() {
        GameBoard board = new GameBoard(6, 5);
        lockHorizontalI(board, 3);

        // Heights [2, 2, 2, 2, 0]: height 2, four holes, bumpiness 2.
        assertEquals(-32, evaluator.evaluate(board, 0));
    }

    @Test
    void sumsAbsoluteDifferencesBetweenNeighbouringColumnHeights() {
        GameBoard board = new GameBoard(6, 5);
        lockVerticalI(board, 0);
        lockVerticalI(board, 2);

        // Heights [4, 0, 4, 0, 0]: height 4, no holes, bumpiness 12.
        assertEquals(-40, evaluator.evaluate(board, 0));
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0",
            "1, 3",
            "2, 6",
            "4, 12"
    })
    void awardsThreePointsPerSimulatedClearedLine(int clearedLines, int expectedEvaluation) {
        assertEquals(expectedEvaluation, evaluator.evaluate(new GameBoard(6, 5), clearedLines));
    }

    private void lockHorizontalI(GameBoard board, int pieceRow) {
        IShape piece = new IShape();
        piece.moveTo(pieceRow, 0);
        board.lock(piece);
    }

    private void lockVerticalI(GameBoard board, int column) {
        IShape piece = new IShape();
        piece.rotateClockwise();
        piece.moveTo(2, column - 2);
        board.lock(piece);
    }
}
