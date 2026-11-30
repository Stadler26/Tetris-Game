package tetris.controller;

import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import tetris.model.GameBoard;
import tetris.model.IShape;
import tetris.model.OShape;
import tetris.model.Position;
import tetris.model.ShapeTetromino;
import tetris.model.TShape;
import tetris.model.Tetromino;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TetrisAITest {
    private final TetrisAI ai = new TetrisAI();

    @Test
    void returnsAValidMoveOnAnEmptyBoard() {
        GameBoard board = new GameBoard(20, 10);
        Tetromino activePiece = new OShape();

        Move move = ai.findBestMove(board, activePiece);

        assertNotNull(move);
        assertTrue(move.rotations() >= 0 && move.rotations() < activePiece.rotationCount());
        ShapeTetromino candidate = candidateFor(activePiece, move);
        assertTrue(board.canPlace(candidate));
        for (Position cell : candidate.cells()) {
            int column = candidate.column() + cell.col();
            assertTrue(column >= 0 && column < board.columns());
        }
    }

    @Test
    void doesNotMutateTheRealBoard() {
        GameBoard board = fourRowsMissingRightCell();
        Color[][] originalCells = boardCells(board);

        ai.findBestMove(board, new IShape());

        for (int row = 0; row < board.rows(); row++) {
            for (int column = 0; column < board.columns(); column++) {
                assertSame(originalCells[row][column], board.cellAt(row, column));
            }
        }
    }

    @Test
    void doesNotMutateTheRealTetromino() {
        GameBoard board = new GameBoard(20, 10);
        TShape activePiece = new TShape();
        activePiece.rotateClockwise();
        activePiece.moveTo(3, 2);
        int originalRow = activePiece.row();
        int originalColumn = activePiece.column();
        Position[] originalCells = activePiece.cells();

        ai.findBestMove(board, activePiece);

        assertEquals(originalRow, activePiece.row());
        assertEquals(originalColumn, activePiece.column());
        assertArrayEquals(originalCells, activePiece.cells());
    }

    @Test
    void choosesVerticalIPieceToClearFourPreparedRows() {
        GameBoard board = fourRowsMissingRightCell();

        Move move = ai.findBestMove(board, new IShape());

        assertEquals(new Move(1, 2), move);
    }

    private GameBoard fourRowsMissingRightCell() {
        GameBoard board = new GameBoard(8, 5);
        for (int row = 4; row < board.rows(); row++) {
            IShape piece = new IShape();
            piece.moveTo(row - 1, 0);
            board.lock(piece);
        }
        return board;
    }

    private Color[][] boardCells(GameBoard board) {
        Color[][] cells = new Color[board.rows()][board.columns()];
        for (int row = 0; row < board.rows(); row++) {
            for (int column = 0; column < board.columns(); column++) {
                cells[row][column] = board.cellAt(row, column);
            }
        }
        return cells;
    }

    private ShapeTetromino candidateFor(Tetromino activePiece, Move move) {
        ShapeTetromino candidate = new ShapeTetromino(activePiece.shape());
        for (int rotation = 0; rotation < move.rotations(); rotation++) {
            candidate.rotateClockwise();
        }
        candidate.moveTo(0, move.targetColumn());
        return candidate;
    }
}
