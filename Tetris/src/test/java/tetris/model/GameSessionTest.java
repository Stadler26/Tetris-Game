package tetris.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionTest {
    @Test
    void delegatesGameActionsToItsEngine() {
        GameEngine engine = new GameEngine(new GameBoard(20, 10), TShape::new);
        GameSession session = new GameSession("Player 1", engine);

        session.start();
        int startingColumn = engine.activePiece().column();

        assertTrue(session.moveHorizontal(1));
        session.stepDown();

        assertEquals(startingColumn + 1, engine.activePiece().column());
        assertEquals(1, engine.activePiece().row());
        assertTrue(session.isRunning());

        session.stop();
        assertFalse(session.isRunning());
    }

    @Test
    void requiresAValidNameAndEngine() {
        GameEngine engine = new GameEngine(new GameBoard(20, 10), TShape::new);

        assertThrows(IllegalArgumentException.class, () -> new GameSession(" ", engine));
        assertThrows(NullPointerException.class, () -> new GameSession("Player 1", null));
    }
}
