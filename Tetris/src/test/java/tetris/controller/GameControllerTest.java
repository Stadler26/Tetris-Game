package tetris.controller;

import org.junit.jupiter.api.Test;
import tetris.model.GameBoard;
import tetris.model.GameEngine;
import tetris.model.TShape;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class GameControllerTest {
    @Test
    void pauseFreezesInputAndPreservesRemainingGravityTime() {
        GameEngine engine = new GameEngine(new GameBoard(20, 10), TShape::new);
        GameController controller = new GameController(engine, 1, () -> {});
        controller.start(0);
        controller.tick(200_000_000L);
        controller.pause(200_000_000L);
        int column = engine.activePiece().column();
        var cells = engine.activePiece().cells();
        controller.moveHorizontally(1);
        controller.moveDown();
        controller.rotate();
        controller.tick(2_000_000_000L);
        assertEquals(column, engine.activePiece().column());
        assertEquals(0, engine.activePiece().row());
        assertArrayEquals(cells, engine.activePiece().cells());
        controller.resume(2_200_000_000L);
        controller.tick(2_499_999_999L);
        assertEquals(0, engine.activePiece().row());
        controller.tick(2_500_000_000L);
        assertEquals(1, engine.activePiece().row());
    }

    @Test
    void movementSoundOnlyPlaysWhenPieceMovesAndStopFreezesGravity() {
        GameEngine engine = new GameEngine(new GameBoard(20, 10), TShape::new);
        Runnable movementSound = mock(Runnable.class);
        GameController controller = new GameController(engine, 1, movementSound);
        controller.start(0);
        engine.activePiece().moveTo(0, 0);
        controller.moveHorizontally(-1);
        verify(movementSound, never()).run();
        controller.moveHorizontally(1);
        verify(movementSound).run();
        controller.stop();
        controller.tick(1_000_000_000L);
        controller.moveHorizontally(1);
        assertEquals(0, engine.activePiece().row());
        verify(movementSound).run();
    }
}
