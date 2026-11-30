package tetris.view;

import tetris.Main;
import tetris.model.GameSettings;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.List;

public class MainMenuScreen extends Screen {
    public MainMenuScreen(Stage stage) {
        GameSettings.getInstance().setShowError(true);
        super(stage);
    }

    @Override
    protected boolean showBackButton() {
        return false;
    }

    @Override
    protected Parent buildContent() {
        Label title = new Label("Main Menu");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));

        Button playButton = new Button("Play");
        Button configButton = new Button("Configuration");
        Button highScoreButton = new Button("High Scores");
        Button exitButton = new Button("Exit");

        for (Button button : List.of(
                playButton,
                configButton,
                highScoreButton,
                exitButton
        )) {
            button.getStyleClass().add("game-button");
            button.setMaxWidth(170);
            button.setFocusTraversable(false);
        }

        playButton.setOnAction(event -> {
            playMenuSound();
            if (GameSettings.getInstance().isExtendModeOn()) {
                new TwoPlayerGameScreen(getStage()).show();
            } else {
                new GameScreen(getStage()).show();
            }
        });
        configButton.setOnAction(event -> {
            playMenuSound();
            new ConfigurationScreen(getStage()).show();
        });
        highScoreButton.setOnAction(event -> {
            playMenuSound();
            new HighScoreScreen(getStage()).show();
        });
        exitButton.setOnAction(event -> {
            playMenuSound();
            confirmExit();
        });

        VBox box = new VBox(
                20,
                title,
                playButton,
                configButton,
                highScoreButton,
                exitButton
        );
        box.setAlignment(Pos.CENTER);
        VBox.setMargin(title, new Insets(0, 0, 12, 0));
        return box;
    }

    private void confirmExit() {
        if (showExitConfirmation()) {
            Platform.exit();
        }
    }
}
