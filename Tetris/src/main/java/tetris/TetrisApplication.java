package tetris;

import tetris.model.HighScoreRepository;
import tetris.model.JsonHighScoreRepository;
import tetris.view.SplashScreen;

import javafx.application.Application;
import javafx.stage.Stage;

public class TetrisApplication extends Application {
    private static final HighScoreRepository highScoreRepository = new JsonHighScoreRepository();

    public static HighScoreRepository getHighScoreRepository() {
        return highScoreRepository;
    }

    @Override
    public void start(Stage primaryStage) {
        new SplashScreen(primaryStage).show();
    }
}
