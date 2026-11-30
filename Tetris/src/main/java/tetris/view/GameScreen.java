package tetris.view;

import tetris.model.GameBoard;
import tetris.model.GameEngine;
import tetris.model.GameSettings;
import tetris.model.HighScoreEntry;
import tetris.model.HighScoreRepository;
import tetris.model.PlayerType;
import tetris.controller.AIPlayerController;
import tetris.controller.ExternalPlayerController;
import tetris.controller.GameController;
import tetris.controller.HumanPlayerController;
import tetris.controller.InputController;
import tetris.controller.PlayerController;
import tetris.model.RandomTetrominoFactory;
import tetris.TetrisApplication;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.Optional;

/** Displays the game and forwards JavaFX events to the controller. */
public class GameScreen extends Screen {
    private static final int MAXIMUM_CELL_SIZE = 24;
    private static final double HORIZONTAL_ALLOWANCE = 250;
    private static final double HEIGHT_ALLOWANCE = 200;
    private static final double WINDOW_WIDTH_ALLOWANCE = 24;
    private static final double WINDOW_HEIGHT_ALLOWANCE = 48;
    private final GameEngine engine;
    private final PlayerController controller;
    private final InputController inputController;
    private final KeyBindings playerKeys = KeyBindings.playerOne();
    private final String scoreConfiguration;
    private GameBoardView boardView;
    private AnimationTimer gameLoop;
    private Label audioStatus;
    private Label gameStatus;
    private Label scoreStatus;
    private TetrominoPreview nextPreview;
    private final String playerTypeName;
    private int cellSize = MAXIMUM_CELL_SIZE;
    private final HighScoreRepository scores = TetrisApplication.getHighScoreRepository();
    private boolean gameEndHandled;

    public GameScreen(Stage stage) {
        this(stage, createConfiguredGame(GameSettings.getInstance()));
    }

    GameScreen(Stage stage, GameEngine gameEngine) {
        super(stage);
        this.engine = gameEngine;
        GameSettings settings = GameSettings.getInstance();
        PlayerType playerType = settings.getPlayerOneType();
        scoreConfiguration = HighScoreEntry.configurationFor(settings, playerType, false);
        Runnable movementSound = () -> AudioManager.getInstance().playMoveSound();
        controller = createPlayerController(
                engine, settings.getGameLevel(), playerType, movementSound, getStage());
        inputController = controller instanceof InputController input ? input : null;
        playerTypeName = playerType.displayName();
    }

    static PlayerController createPlayerController(
            GameEngine engine,
            int level,
            PlayerType playerType,
            Runnable movementSound,
            Stage stage
    ) {
        GameController gameController = new GameController(engine, level, movementSound);
        return switch (playerType) {
            case HUMAN -> new HumanPlayerController(gameController);
            case AI -> new AIPlayerController(gameController, engine);
            case EXTERNAL -> new ExternalPlayerController(gameController, stage);
        };
    }

    private static GameEngine createConfiguredGame(GameSettings settings) {
        return new GameEngine(new GameBoard(settings.getFieldHeight(), settings.getFieldWidth()), new RandomTetrominoFactory());
    }

    @Override protected boolean showBackButton() { return true; }

    @Override
    protected ScreenDimensions preferredDimensions() {
        Rectangle2D visualBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        ResponsiveLayout layout = layoutFor(
                engine.board().rows(),
                engine.board().columns(),
                visualBounds.getWidth() - WINDOW_WIDTH_ALLOWANCE,
                visualBounds.getHeight() - WINDOW_HEIGHT_ALLOWANCE
        );
        cellSize = layout.cellSize();
        return layout.dimensions();
    }

    static ResponsiveLayout layoutFor(int rows, int columns,
                                      double maximumWidth, double maximumHeight) {
        if (rows < 1 || columns < 1) {
            throw new IllegalArgumentException("Board dimensions must be positive");
        }
        if (!Double.isFinite(maximumWidth) || !Double.isFinite(maximumHeight)
                || maximumWidth <= 0 || maximumHeight <= 0) {
            throw new IllegalArgumentException("Available dimensions must be positive and finite");
        }

        int heightLimitedCellSize = (int) Math.floor(
                (maximumHeight - HEIGHT_ALLOWANCE) / rows
        );
        int widthLimitedCellSize = (int) Math.floor(
                (maximumWidth - HORIZONTAL_ALLOWANCE) / columns
        );
        int responsiveCellSize = Math.max(1, Math.min(
                MAXIMUM_CELL_SIZE,
                Math.min(heightLimitedCellSize, widthLimitedCellSize)
        ));
        double width = Math.min(maximumWidth, Math.max(
                AppConstants.SCREEN_WIDTH,
                columns * responsiveCellSize + HORIZONTAL_ALLOWANCE
        ));
        double height = Math.min(maximumHeight, Math.max(
                AppConstants.SCREEN_HEIGHT,
                rows * responsiveCellSize + HEIGHT_ALLOWANCE
        ));
        return new ResponsiveLayout(new ScreenDimensions(width, height), responsiveCellSize);
    }

    record ResponsiveLayout(ScreenDimensions dimensions, int cellSize) {}

    @Override protected void handleBackButton() {
        if (gameEndHandled) return;
        if (!engine.isRunning()) {
            handleGameOver();
            return;
        }
        boolean previouslyPaused = controller.isPaused();
        controller.pause(System.nanoTime());
        render();
        if (confirmEndGame()) {
            handleGameOver();
        } else if (!previouslyPaused) {
            controller.resume(System.nanoTime());
        }
    }

    private boolean confirmEndGame() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(getStage());
        alert.setTitle("End Game");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to end the game?");
        ButtonType no = new ButtonType("No");
        ButtonType yes = new ButtonType("Yes");
        alert.getButtonTypes().setAll(no, yes);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == yes;
    }

    @Override protected Parent buildContent() {
        Label title = new Label("Play");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));
        audioStatus = new Label();
        updateAudioStatus();
        Label informationHeading = new Label("Game Info (Player 1)");
        informationHeading.setFont(Font.font("System", FontWeight.BOLD, 14));
        Label playerType = new Label(String.format("Player Type: %s", playerTypeName));
        Label initialLevel = new Label("Initial Level: " + GameSettings.getInstance().getGameLevel());
        gameStatus = new Label();
        scoreStatus = new Label();
        scoreStatus.setFont(Font.font("System", FontWeight.BOLD, 23));
        Label nextHeading = new Label("Next Tetromino:");
        nextHeading.setFont(Font.font("System", FontWeight.BOLD, 13));
        nextPreview = new TetrominoPreview();

        VBox information = new VBox(14,
                informationHeading, playerType, initialLevel, gameStatus,
                scoreStatus, nextHeading, nextPreview.node());
        information.setPadding(new Insets(10));
        information.setMinWidth(170);
        GameBoard board = engine.board();
        boardView = new GameBoardView(board, cellSize);
        HBox playArea = new HBox(0, information, boardView.node());
        playArea.setAlignment(Pos.TOP_CENTER);
        playArea.setBorder(new Border(new BorderStroke(
                Color.BLUE, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(2))));
        VBox content = new VBox(6, title, audioStatus, playArea);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(18, 28, 8, 28));
        startGame();
        return content;
    }

    @Override protected void attachHandlers(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.SPACE) {
                event.consume();
                return;
            }
            if (controller.isPaused()
                    && event.getCode() != KeyCode.P
                    && event.getCode() != KeyCode.M
                    && event.getCode() != KeyCode.N) return;
            switch (event.getCode()) {
                case P -> togglePause(System.nanoTime());
                case M -> toggleMusic();
                case N -> toggleSoundEffects();
                default -> { }
            }
            if (inputController != null) {
                playerKeys.actionFor(event.getCode()).ifPresent(inputController::handle);
            }
            render();
        });
    }

    private void startGame() {
        controller.start(System.nanoTime());
        AudioManager.getInstance().startForGame();
        gameLoop = new AnimationTimer() {
            @Override public void handle(long now) {
                controller.update(now);
                render();
            }
        };
        gameLoop.start();
    }

    private void togglePause(long now) {
        if (controller.isPaused()) {
            controller.resume(now);
        } else {
            controller.pause(now);
        }
    }

    private void stopGame() {
        gameEndHandled = true;
        controller.stop();
        if (gameLoop != null) gameLoop.stop();
        AudioManager.getInstance().stopForGame();
    }

    private void handleGameOver() {
        if (gameEndHandled) return;
        stopGame();
        if (!HighScoreQualification.qualifies(scores, engine.score())) {
            new MainMenuScreen(getStage()).show();
            return;
        }
        TextInputDialog dialog = new TextInputDialog(playerTypeName);
        dialog.initOwner(getStage());
        dialog.setTitle("Game Over");
        dialog.setHeaderText("Final score: " + engine.score());
        dialog.setContentText("Enter your name:");
        dialog.setOnHidden(event -> {
            String name = dialog.getResult();
            if (name != null) {
                name = name.trim();
                if (name.isEmpty()) name = playerTypeName;
                scores.addScore(new HighScoreEntry(name, engine.score(), scoreConfiguration));
            }
            new MainMenuScreen(getStage()).show();
        });
        dialog.show();
    }

    private void toggleMusic() {
        GameSettings settings = GameSettings.getInstance();
        settings.setMusicOn(!settings.isMusicOn());
        AudioManager.getInstance().updateMusicState();
        updateAudioStatus();
    }

    private void toggleSoundEffects() {
        GameSettings settings = GameSettings.getInstance();
        settings.setSoundEffectsOn(!settings.isSoundEffectsOn());
        updateAudioStatus();
    }

    private void updateAudioStatus() {
        if (audioStatus == null) return;
        GameSettings settings = GameSettings.getInstance();
        audioStatus.setText("Music: " + onOrOff(settings.isMusicOn()).toUpperCase()
                + "   Sound: " + onOrOff(settings.isSoundEffectsOn()).toUpperCase());
    }

    private String onOrOff(boolean enabled) {
        return enabled ? "On" : "Off";
    }

    private void render() {
        if (gameStatus != null) {
            gameStatus.setText("Current Level: " + GameSettings.getInstance().getGameLevel()
                    + "\n\nLines Erased: " + engine.clearedRows());
        }
        if (scoreStatus != null) scoreStatus.setText("Score: " + engine.score());
        if (nextPreview != null) nextPreview.render(engine.nextShape());
        if (boardView != null) boardView.render(engine, controller.fallFraction(), controller.isPaused());
        if (!controller.isPaused() && !engine.isRunning() && !gameEndHandled) {
            handleGameOver();
        }
    }
}
