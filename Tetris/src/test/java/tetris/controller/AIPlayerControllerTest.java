package tetris.controller;

import org.junit.jupiter.api.Test;
import tetris.model.GameBoard;
import tetris.model.GameEngine;
import tetris.model.OShape;
import tetris.model.Tetromino;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

class AIPlayerControllerTest {
    @Test
    void appliesHorizontalMovementThroughGameControllerAfterVisibleDelay() {
        GameEngine engine = new GameEngine(new GameBoard(20, 10), OShape::new);
        int[] movementSounds = {0};
        AIPlayerController controller = new AIPlayerController(
                new GameController(engine, 1, () -> movementSounds[0]++),
                engine
        );
        controller.start(0);
        int startingColumn = engine.activePiece().column();

        controller.update(AIPlayerController.ACTION_INTERVAL_NANOS - 1);
        assertEquals(startingColumn, engine.activePiece().column());

        controller.update(AIPlayerController.ACTION_INTERVAL_NANOS);
        assertEquals(startingColumn - 1, engine.activePiece().column());
        assertEquals(1, movementSounds[0]);
        assertNull(engine.board().cellAt(engine.board().rows() - 1, 0));
    }

    @Test
    void recalculatesAPlacementAfterLockingAndSpawning() {
        GameEngine engine = new GameEngine(new GameBoard(6, 5), OShape::new);
        AIPlayerController controller = new AIPlayerController(
                new GameController(engine, 1, () -> { }),
                engine
        );
        controller.start(0);
        Tetromino firstPiece = engine.activePiece();

        updateAtIntervals(controller, 5);
        Tetromino secondPiece = engine.activePiece();
        assertNotSame(firstPiece, secondPiece);

        controller.update(6 * AIPlayerController.ACTION_INTERVAL_NANOS);
        assertEquals(1, secondPiece.column());
    }

    private void updateAtIntervals(AIPlayerController controller, int count) {
        for (int interval = 1; interval <= count; interval++) {
            controller.update(interval * AIPlayerController.ACTION_INTERVAL_NANOS);
        }
    }
}
