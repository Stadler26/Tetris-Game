package tetris.controller;

import tetris.model.GameBoard;
import tetris.model.GameEngine;

/** Coordinates player actions, gravity and pauses independently of the screen. */
public final class GameController {
    private final GameEngine engine;
    private final long fallInterval;
    private final Runnable movementSound;
    private boolean paused;
    private long lastFallTime;
    private long pauseStartedTime;
    private double fallFraction;

    public GameController(GameEngine engine, int level, Runnable movementSound) {
        this.engine = engine;
        this.movementSound = movementSound;
        fallInterval = Math.max(100_000_000L, 500_000_000L - (level - 1) * 35_000_000L);
    }

    public void start(long now) {
        engine.start();
        paused = false;
        fallFraction = 0;
        lastFallTime = now;
    }

    public void stop() { engine.stop(); }
    public boolean isPaused() { return paused; }
    public double fallFraction() { return fallFraction; }
    public GameEngine engine() { return engine; }
    public GameBoard board() { return engine.board(); }

    public void tick(long now) {
        if (paused || !engine.isRunning()) return;
        fallFraction = Math.min(1, (now - lastFallTime) / (double) fallInterval);
        if (fallFraction >= 1) {
            engine.stepDown();
            fallFraction = 0;
            lastFallTime = now;
        }
    }

    public void moveHorizontally(int direction) {
        if (!paused && engine.moveHorizontal(direction)) movementSound.run();
    }

    public void moveDown() { if (!paused) engine.stepDown(); }
    public void rotate() { if (!paused) engine.rotate(); }

    public void pause(long now) {
        if (paused || !engine.isRunning()) return;
        lastFallTime = now - (long) (fallFraction * fallInterval);
        pauseStartedTime = now;
        paused = true;
    }

    public void resume(long now) {
        if (!paused) return;
        lastFallTime += now - pauseStartedTime;
        paused = false;
    }

    public void togglePause(long now) {
        if (paused) resume(now); else pause(now);
    }
}
