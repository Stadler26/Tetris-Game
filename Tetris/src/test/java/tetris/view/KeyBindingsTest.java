package tetris.view;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import tetris.controller.GameAction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeyBindingsTest {
    @Test
    void playerOneUsesOnlyWasdMovementKeys() {
        KeyBindings bindings = KeyBindings.playerOne();

        assertEquals(GameAction.MOVE_LEFT, bindings.actionFor(KeyCode.A).orElseThrow());
        assertEquals(GameAction.MOVE_RIGHT, bindings.actionFor(KeyCode.D).orElseThrow());
        assertEquals(GameAction.SOFT_DROP, bindings.actionFor(KeyCode.S).orElseThrow());
        assertEquals(GameAction.ROTATE, bindings.actionFor(KeyCode.W).orElseThrow());
        assertTrue(bindings.actionFor(KeyCode.LEFT).isEmpty());
    }

    @Test
    void playerTwoUsesOnlyArrowKeys() {
        KeyBindings bindings = KeyBindings.playerTwo();

        assertEquals(GameAction.MOVE_LEFT, bindings.actionFor(KeyCode.LEFT).orElseThrow());
        assertEquals(GameAction.MOVE_RIGHT, bindings.actionFor(KeyCode.RIGHT).orElseThrow());
        assertEquals(GameAction.SOFT_DROP, bindings.actionFor(KeyCode.DOWN).orElseThrow());
        assertEquals(GameAction.ROTATE, bindings.actionFor(KeyCode.UP).orElseThrow());
        assertTrue(bindings.actionFor(KeyCode.A).isEmpty());
    }

    @Test
    void unknownKeysHaveNoAction() {
        assertTrue(KeyBindings.playerOne().actionFor(KeyCode.SPACE).isEmpty());
        assertTrue(KeyBindings.playerTwo().actionFor(KeyCode.SPACE).isEmpty());
    }
}
