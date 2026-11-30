package tetris.view;

import javafx.scene.input.KeyCode;
import tetris.controller.GameAction;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Maps JavaFX keys to framework-independent game actions. */
public final class KeyBindings {
    private final Map<KeyCode, GameAction> actions;

    public KeyBindings(Map<KeyCode, GameAction> actions) {
        this.actions = Map.copyOf(Objects.requireNonNull(actions, "actions"));
    }

    public static KeyBindings playerOne() {
        return new KeyBindings(Map.of(
                KeyCode.A, GameAction.MOVE_LEFT,
                KeyCode.D, GameAction.MOVE_RIGHT,
                KeyCode.S, GameAction.SOFT_DROP,
                KeyCode.W, GameAction.ROTATE
        ));
    }

    public static KeyBindings playerTwo() {
        return new KeyBindings(Map.of(
                KeyCode.LEFT, GameAction.MOVE_LEFT,
                KeyCode.RIGHT, GameAction.MOVE_RIGHT,
                KeyCode.DOWN, GameAction.SOFT_DROP,
                KeyCode.UP, GameAction.ROTATE
        ));
    }

    public Optional<GameAction> actionFor(KeyCode key) {
        return Optional.ofNullable(actions.get(key));
    }
}
