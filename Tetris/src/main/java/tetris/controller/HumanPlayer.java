package tetris.controller;



import javafx.scene.input.KeyEvent;

public class HumanPlayer extends Player {
    public HumanPlayer(GameController controller) {
        super(controller);
    }

    @Override
    public void handleInput(KeyEvent event) {
        switch (event.getCode()) {
            case A -> moveHorizontally(-1);
            case D -> moveHorizontally(1);
            case S -> moveDown();
            case W -> rotate();
            default -> { }
        }
    }
}
