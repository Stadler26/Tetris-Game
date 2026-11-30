package tetris.view;

import tetris.Main;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Optional;

/** Common behaviour for each screen displayed in the primary stage. */
public abstract class Screen {
    private final Stage stage;

    protected Screen(Stage stage) {
        this.stage = stage;
    }

    protected ScreenDimensions preferredDimensions() {
        return new ScreenDimensions(
                AppConstants.SCREEN_WIDTH,
                AppConstants.SCREEN_HEIGHT
        );
    }

    protected abstract Parent buildContent();

    /** Screens override this when they should display a Back button. */
    protected boolean showBackButton() {
        return false;
    }

    /** Default Back-button action for screens that return to the main menu. */
    protected void handleBackButton() {
        new MainMenuScreen(stage).show();
    }

    protected final void playMenuSound() {
        AudioManager.getInstance().playMenuSound();
    }

    /** Displays the shared confirmation shown before leaving a screen. */
    protected boolean showExitConfirmation() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(stage);
        alert.setTitle("Exit");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to exit?");

        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().setAll(cancelButton, okButton);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == okButton;
    }

    protected void attachHandlers(Scene scene) {}

    public final void show() {
        ScreenDimensions dimensions = preferredDimensions();
        Scene scene = new Scene(
                buildScreenLayout(dimensions),
                dimensions.width(),
                dimensions.height()
        );
        scene.getStylesheets().add(
                Screen.class.getResource("/styles/app.css").toExternalForm()
        );
        attachHandlers(scene);
        stage.setTitle(AppConstants.TITLE);
        stage.setScene(scene);
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }

    private Parent buildScreenLayout(ScreenDimensions dimensions) {
        BorderPane layout = new BorderPane();
        layout.setCenter(buildContent());

        Label authorLabel = new Label(AppConstants.AUTHORS);
        authorLabel.setWrapText(true);
        authorLabel.setAlignment(Pos.CENTER);
        authorLabel.setMaxWidth(dimensions.width() - 24);
        authorLabel.setMinHeight(Region.USE_PREF_SIZE);
        authorLabel.setStyle(
                "-fx-font-size: 10px;" +
                "-fx-text-fill: #555555;" +
                "-fx-text-alignment: center;"
        );

        VBox footer = new VBox(8);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(8, 12, 10, 12));
        footer.setMinHeight(Region.USE_PREF_SIZE);

        if (showBackButton()) {
            Button backButton = new Button("Back");
            backButton.getStyleClass().add("game-button");
            backButton.setMaxWidth(170);
            backButton.setFocusTraversable(false);
            backButton.setOnAction(event -> {
                playMenuSound();
                handleBackButton();
            });
            footer.getChildren().add(backButton);
        }

        footer.getChildren().add(authorLabel);
        layout.setBottom(footer);
        return layout;
    }

    protected Stage getStage() {
        return stage;
    }
}
