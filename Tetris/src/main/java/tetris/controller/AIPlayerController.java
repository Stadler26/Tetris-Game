package tetris.controller;

import tetris.model.GameEngine;
import tetris.model.Tetromino;

import java.util.Objects;

/** Applies AI-selected placements through the normal game controller. */
public final class AIPlayerController implements PlayerController {
    static final long ACTION_INTERVAL_NANOS = 100_000_000L;

    private final GameController gameController;
    private final GameEngine engine;
    private final TetrisAI ai;
    private Tetromino plannedPiece;
    private Move plannedMove;
    private int rotationsRemaining;
    private long lastActionTime;
    private long pauseStartedTime;

    public AIPlayerController(GameController gameController, GameEngine engine) {
        this.gameController = Objects.requireNonNull(gameController, "gameController");
        this.engine = Objects.requireNonNull(engine, "engine");
        ai = new TetrisAI();
    }

    @Override
    public void start(long now) {
        gameController.start(now);
        lastActionTime = now;
        planCurrentPiece();
    }

    @Override
    public void update(long now) {
        if (gameController.isPaused() || !engine.isRunning()) {
            return;
        }
        if (engine.activePiece() != plannedPiece) {
            planCurrentPiece();
            lastActionTime = now;
            return;
        }
        if (plannedMove == null || now - lastActionTime < ACTION_INTERVAL_NANOS) {
            return;
        }

        performNextAction();
        lastActionTime = now;
    }

    private void performNextAction() {
        if (rotationsRemaining > 0) {
            gameController.rotate();
            rotationsRemaining--;
            return;
        }

        Tetromino activePiece = engine.activePiece();
        if (activePiece.column() < plannedMove.targetColumn()) {
            gameController.moveHorizontally(1);
            return;
        }
        if (activePiece.column() > plannedMove.targetColumn()) {
            gameController.moveHorizontally(-1);
            return;
        }

        gameController.moveDown();
        if (engine.isRunning() && engine.activePiece() != activePiece) {
            planCurrentPiece();
        }
    }

    private void planCurrentPiece() {
        plannedPiece = engine.activePiece();
        if (!engine.isRunning() || plannedPiece == null) {
            plannedMove = null;
            rotationsRemaining = 0;
            return;
        }
        plannedMove = ai.findBestMove(engine.board(), plannedPiece);
        rotationsRemaining = plannedMove == null ? 0 : plannedMove.rotations();
    }

    @Override
    public void stop() {
        gameController.stop();
    }

    @Override
    public void pause(long now) {
        if (!gameController.isPaused()) {
            pauseStartedTime = now;
        }
        gameController.pause(now);
    }

    @Override
    public void resume(long now) {
        if (gameController.isPaused()) {
            lastActionTime += now - pauseStartedTime;
        }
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
