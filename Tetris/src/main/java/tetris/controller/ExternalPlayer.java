package tetris.controller;

import javafx.stage.Stage;

public class ExternalPlayer extends Player{
    private final ExternalClient client;

    public ExternalPlayer(GameController controller, Stage stage) {
        super(controller);
        client = new ExternalClient(controller, stage);
    }

    @Override
    public void tick(long now) {
        client.tick(now);
    }


}
