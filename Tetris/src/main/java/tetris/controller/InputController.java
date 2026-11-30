package tetris.controller;

/** Handles discrete player actions without depending on a UI framework. */
@FunctionalInterface
public interface InputController {
    void handle(GameAction action);
}
