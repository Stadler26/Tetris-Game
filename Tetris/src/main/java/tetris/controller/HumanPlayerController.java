package tetris.controller;

import java.util.Objects;

/** Converts human actions into operations on one game controller. */
public final class HumanPlayerController implements PlayerController, InputController {
    private final GameController gameController;

    public HumanPlayerController(GameController gameController) {
        this.gameController = Objects.requireNonNull(gameController, "gameController");
    }

    @Override
    public void handle(GameAction action) {
        switch (Objects.requireNonNull(action, "action")) {
            case MOVE_LEFT -> gameController.moveHorizontally(-1);
            case MOVE_RIGHT -> gameController.moveHorizontally(1);
            case SOFT_DROP -> gameController.moveDown();
            case ROTATE -> gameController.rotate();
        }
    }

    @Override
    public void start(long now) {
        gameController.start(now);
    }

    @Override
    public void update(long now) {
        gameController.tick(now);
    }

    @Override
    public void stop() {
        gameController.stop();
    }

    @Override
    public void pause(long now) {
        gameController.pause(now);
    }

    @Override
    public void resume(long now) {
        gameController.resume(now);
    }

    @Override
    public boolean isPaused() {
        return gameController.isPaused();
    }

    @Override
    public double fallFraction() {
        return gameController.fallFraction();
    }
}
