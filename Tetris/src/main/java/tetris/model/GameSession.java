package tetris.model;

import java.util.Objects;

/** Owns the independent model state for one participant in a game. */
public final class GameSession {
    private final String playerName;
    private final GameEngine engine;

    public GameSession(String playerName, GameEngine engine) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("playerName must not be blank");
        }
        this.playerName = playerName;
        this.engine = Objects.requireNonNull(engine, "engine");
    }

    public String playerName() {
        return playerName;
    }

    public GameEngine engine() {
        return engine;
    }

    public GameBoard board() {
        return engine.board();
    }

    public void start() {
        engine.start();
    }

    public void stop() {
        engine.stop();
    }

    public boolean isRunning() {
        return engine.isRunning();
    }

    public boolean moveHorizontal(int direction) {
        return engine.moveHorizontal(direction);
    }

    public void rotate() {
        engine.rotate();
    }

    public void stepDown() {
        engine.stepDown();
    }
}
