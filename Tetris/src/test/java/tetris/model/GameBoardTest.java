package tetris.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class GameBoardTest {
    @Test
    void copiedBoardCanChangeWithoutChangingOriginalBoard() {
        GameBoard original = new GameBoard(6, 6);
        OShape originalPiece = new OShape();
        originalPiece.moveTo(4, 0);
        original.lock(originalPiece);

        GameBoard copy = original.copy();
        OShape copiedBoardPiece = new OShape();
        copiedBoardPiece.moveTo(4, 3);
        copy.lock(copiedBoardPiece);

        assertNotNull(copy.cellAt(4, 1));
        assertNotNull(copy.cellAt(5, 2));
        assertNotNull(copy.cellAt(4, 4));
        assertNotNull(copy.cellAt(5, 5));
        assertNull(original.cellAt(4, 4));
        assertNull(original.cellAt(5, 5));
    }
}
