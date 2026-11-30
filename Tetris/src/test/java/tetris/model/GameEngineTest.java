package tetris.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {
    private GameEngine createEngineWithStubFactory(GameBoard board) {
        // Stub test double: supplies predictable I pieces instead of random pieces.
        TetrominoFactory stubFactory = () -> new IShape();
        return new GameEngine(board, stubFactory);
    }

    @Test
    void newEngineStartsWithZeroScoreAndLines() {
        GameEngine engine = createEngineWithStubFactory(new GameBoard(20, 5));

        assertEquals(0, engine.score());
        assertEquals(0, engine.clearedRows());
    }

    @Test
    void exposesThePieceQueuedAfterTheActivePiece() {
        TetrominoShape[] sequence = {TetrominoShape.T, TetrominoShape.L};
        int[] index = {0};
        GameEngine engine = new GameEngine(
                new GameBoard(20, 10),
                () -> new ShapeTetromino(sequence[index[0]++])
        );

        engine.start();

        assertEquals(TetrominoShape.T, engine.activePiece().shape());
        assertEquals(TetrominoShape.L, engine.nextShape());
    }

    @ParameterizedTest
    @CsvSource({
            "1, 100",
            "2, 300",
            "3, 600",
            "4, 1000"
    })
    void awardsPointsForClearedRows(int rows, int expectedScore) {
        GameBoard board = new GameBoard(20, 5);
        prepareIncompleteRows(board, rows);
        GameEngine engine = createEngineWithStubFactory(board);
        engine.start();

        dropVerticalPieceIntoGap(engine);

        assertEquals(expectedScore, engine.score());
        assertEquals(rows, engine.clearedRows());
    }

    @Test
    void accumulatesScoreAndLinesAcrossTwoClears() {
        GameBoard board = new GameBoard(20, 5);
        prepareIncompleteRows(board, 4);
        GameEngine engine = createEngineWithStubFactory(board);
        engine.start();

        dropVerticalPieceIntoGap(engine);
        assertEquals(1000, engine.score());
        assertEquals(4, engine.clearedRows());

        prepareIncompleteRows(board, 4);
        dropVerticalPieceIntoGap(engine);
        assertEquals(2000, engine.score());
        assertEquals(8, engine.clearedRows());
    }

    @Test
    void lockingWithoutClearingAwardsNoPoints() {
        GameEngine engine = createEngineWithStubFactory(new GameBoard(20, 5));
        engine.start();

        dropVerticalPieceIntoGap(engine);

        assertEquals(0, engine.score());
        assertEquals(0, engine.clearedRows());
    }

    private void prepareIncompleteRows(GameBoard board, int rows) {
        for (int row = board.rows() - rows; row < board.rows(); row++) {
            IShape piece = new IShape();
            // A horizontal I fills columns 0–3, leaving column 4 empty.
            piece.moveTo(row - 1, 0);
            board.lock(piece);
        }
    }

    private void dropVerticalPieceIntoGap(GameEngine engine) {
        engine.rotate();
        engine.moveHorizontal(1);
        engine.moveHorizontal(1);
        Tetromino piece = engine.activePiece();
        for (int step = 0; step < engine.board().rows() && engine.activePiece() == piece; step++) {
            engine.stepDown();
        }
        assertTrue(engine.activePiece() != piece, "The piece should lock and a new piece should spawn");
    }
}
