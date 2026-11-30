package tetris.controller;

/** Lifecycle shared by human, AI and external player controllers. */
public interface PlayerController {
    void start(long now);
    void update(long now);
    void stop();
    void pause(long now);
    void resume(long now);
    boolean isPaused();
    double fallFraction();
}
