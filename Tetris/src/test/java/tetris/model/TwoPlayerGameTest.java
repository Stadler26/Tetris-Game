package tetris.model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TwoPlayerGameTest {
    @Test
    void createsIndependentBoardsAndEngines() {
        TwoPlayerGame game = createGame();

        assertNotSame(game.firstPlayer(), game.secondPlayer());
        assertNotSame(game.firstPlayer().engine(), game.secondPlayer().engine());
        assertNotSame(game.firstPlayer().board(), game.secondPlayer().board());
    }

    @Test
    void bothPlayersStartWithTheSameShapeButSeparatePieces() {
        TwoPlayerGame game = createGame();

        game.start();

        Tetromino firstPiece = game.firstPlayer().engine().activePiece();
        Tetromino secondPiece = game.secondPlayer().engine().activePiece();
        assertEquals(firstPiece.shape(), secondPiece.shape());
        assertNotSame(firstPiece, secondPiece);
    }

    @Test
    void movingOnePlayerDoesNotMoveTheOther() {
        TwoPlayerGame game = createGame();
        game.start();
        int firstColumn = game.firstPlayer().engine().activePiece().column();
        int secondColumn = game.secondPlayer().engine().activePiece().column();

        game.firstPlayer().moveHorizontal(1);

        assertEquals(firstColumn + 1, game.firstPlayer().engine().activePiece().column());
        assertEquals(secondColumn, game.secondPlayer().engine().activePiece().column());
    }

    @Test
    void stoppingOnePlayerDoesNotStopTheOther() {
        TwoPlayerGame game = createGame();
        game.start();

        game.firstPlayer().stop();

        assertFalse(game.firstPlayer().isRunning());
        assertTrue(game.secondPlayer().isRunning());
    }

    private TwoPlayerGame createGame() {
        return new TwoPlayerGame(20, 10, new SharedTetrominoSequence(2, new Random(42)));
    }
}
