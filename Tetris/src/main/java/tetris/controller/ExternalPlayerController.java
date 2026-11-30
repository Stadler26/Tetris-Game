package tetris.controller;

import javafx.stage.Stage;

import java.util.Objects;

/** Converts human actions into operations on one game controller. */
public final class ExternalPlayerController implements PlayerController {
    private final GameController gameController;
    private final ExternalClient client;

    public ExternalPlayerController(GameController gameController, Stage stage) {
        this.gameController = Objects.requireNonNull(gameController, "gameController");
        client = new ExternalClient(gameController, stage);
    }

    @Override
    public void start(long now) {
        gameController.start(now);
    }

    @Override
    public void update(long now) {
        gameController.tick(now);
        client.tick(now);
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
