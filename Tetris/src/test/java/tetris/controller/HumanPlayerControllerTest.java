package tetris.controller;

import org.junit.jupiter.api.Test;
import tetris.model.GameBoard;
import tetris.model.GameEngine;
import tetris.model.TShape;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HumanPlayerControllerTest {
    @Test
    void handlesMovementAndSoftDropActions() {
        GameEngine engine = new GameEngine(new GameBoard(20, 10), TShape::new);
        HumanPlayerController controller = createController(engine);
        controller.start(0);
        int startingColumn = engine.activePiece().column();

        controller.handle(GameAction.MOVE_LEFT);
        assertEquals(startingColumn - 1, engine.activePiece().column());

        controller.handle(GameAction.MOVE_RIGHT);
        assertEquals(startingColumn, engine.activePiece().column());

        controller.handle(GameAction.SOFT_DROP);
        assertEquals(1, engine.activePiece().row());
    }

    @Test
    void lifecycleCanBeUsedThroughPlayerControllerContract() {
        GameEngine engine = new GameEngine(new GameBoard(20, 10), TShape::new);
        PlayerController controller = createController(engine);

        controller.start(0);
        assertTrue(engine.isRunning());
        controller.pause(100);
        assertTrue(controller.isPaused());
        controller.resume(200);
        assertFalse(controller.isPaused());
        controller.stop();
        assertFalse(engine.isRunning());
    }

    private HumanPlayerController createController(GameEngine engine) {
        return new HumanPlayerController(new GameController(engine, 1, () -> { }));
    }
}
