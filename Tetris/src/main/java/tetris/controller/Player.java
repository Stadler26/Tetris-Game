package tetris.controller;

import javafx.scene.input.KeyEvent;

/** Adapts a player's actions to the game controller. */
public class Player {
    public final GameController controller;

    public Player(GameController controller) {
        this.controller = controller;
    }

    public void moveHorizontally(int direction) { controller.moveHorizontally(direction); }
    public void moveDown() { controller.moveDown(); }
    public void rotate() { controller.rotate(); }
    public void handleInput(KeyEvent event) {}
    public void tick(long now) {}
}