package tetris.view;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.geometry.Rectangle2D;
import javafx.stage.Stage;
import tetris.controller.*;
import tetris.model.*;

import java.util.Optional;

/** Displays and coordinates a local human-versus-human game. */
public final class TwoPlayerGameScreen extends Screen {
    private static final int MAXIMUM_CELL_SIZE = 20;
    private static final double BOARD_GAP = 24;
    private static final double HORIZONTAL_PADDING = 32;
    private static final double WIDTH_ALLOWANCE = 400;
    // Space for the title/status rows plus the shared Back button and author footer.
    private static final double HEIGHT_ALLOWANCE = 210;
    private static final double WINDOW_WIDTH_ALLOWANCE = 24;
    private static final double WINDOW_HEIGHT_ALLOWANCE = 48;
    private static final double MINIMUM_TWO_PLAYER_WIDTH = AppConstants.SCREEN_WIDTH + 100;

    private final TwoPlayerGame game;
    private final String firstScoreConfiguration;
    private final String secondScoreConfiguration;
    private final PlayerType firstPlayerType;
    private final PlayerType secondPlayerType;
    private final PlayerController firstController;
    private final PlayerController secondController;
    private InputController firstInput;
    private InputController secondInput;
    private final KeyBindings firstKeys = KeyBindings.playerOne();
    private final KeyBindings secondKeys = KeyBindings.playerTwo();

    private GameBoardView firstBoardView;
    private GameBoardView secondBoardView;
    private Label firstStatus;
    private Label secondStatus;
    private Label firstScore;
    private Label secondScore;
    private Label audioStatus;
    private TetrominoPreview firstPreview;
    private TetrominoPreview secondPreview;
    private AnimationTimer gameLoop;
    private int cellSize = MAXIMUM_CELL_SIZE;
    private boolean paused;
    private boolean gameEndHandled;

    public TwoPlayerGameScreen(Stage stage) {
        this(stage, new TwoPlayerGame(GameSettings.getInstance()));
    }

    TwoPlayerGameScreen(Stage stage, TwoPlayerGame game) {
        super(stage);
        this.game = game;
        GameSettings settings = GameSettings.getInstance();
        firstPlayerType = settings.getPlayerOneType();
        secondPlayerType = settings.getPlayerTwoType();
        firstScoreConfiguration = HighScoreEntry.configurationFor(settings, settings.getPlayerOneType(), true);
        secondScoreConfiguration = HighScoreEntry.configurationFor(settings, settings.getPlayerTwoType(), true);
        int level = GameSettings.getInstance().getGameLevel();
        Runnable movementSound = () -> AudioManager.getInstance().playMoveSound();

        PlayerController firstPlayer = newController(GameSettings.getInstance().getPlayerOneType(), game.firstPlayer().engine(), level, movementSound);
        PlayerController secondPlayer = newController(GameSettings.getInstance().getPlayerTwoType(), game.secondPlayer().engine(), level, movementSound);
        firstController = firstPlayer;
        secondController = secondPlayer;
        if (firstPlayer instanceof InputController) { firstInput = (InputController) firstPlayer; }
        if (secondPlayer instanceof InputController) { secondInput = (InputController) secondPlayer; }
    }

    private PlayerController newController(PlayerType type, GameEngine engine, int level, Runnable movementSound) {
        GameController gameController = new GameController(engine, level, movementSound);
        return switch (type) {
            case HUMAN -> new HumanPlayerController(gameController);
            case AI -> new AIPlayerController(gameController, engine);
            case EXTERNAL -> new ExternalPlayerController(gameController, getStage());
        };
    }

    @Override
    protected boolean showBackButton() {
        return true;
    }

    @Override
    protected ScreenDimensions preferredDimensions() {
        Rectangle2D visualBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        ResponsiveLayout layout = layoutFor(
                game.firstPlayer().board().rows(),
                game.firstPlayer().board().columns(),
                visualBounds.getWidth() - WINDOW_WIDTH_ALLOWANCE,
                visualBounds.getHeight() - WINDOW_HEIGHT_ALLOWANCE
        );
        cellSize = layout.cellSize();
        return layout.dimensions();
    }

    static ScreenDimensions dimensionsFor(int rows, int columns) {
        return layoutFor(rows, columns, Double.MAX_VALUE, Double.MAX_VALUE).dimensions();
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
                (maximumWidth - BOARD_GAP - HORIZONTAL_PADDING - WIDTH_ALLOWANCE)
                        / (columns * 2)
        );
        int responsiveCellSize = Math.max(1, Math.min(
                MAXIMUM_CELL_SIZE,
                Math.min(heightLimitedCellSize, widthLimitedCellSize)
        ));

        double boardWidth = columns * responsiveCellSize;
        double boardHeight = rows * responsiveCellSize;
        double width = Math.min(maximumWidth, Math.max(
                MINIMUM_TWO_PLAYER_WIDTH,
                boardWidth * 2 + BOARD_GAP + HORIZONTAL_PADDING + WIDTH_ALLOWANCE
        ));
        double height = Math.min(maximumHeight, Math.max(
                AppConstants.SCREEN_HEIGHT,
                boardHeight + HEIGHT_ALLOWANCE
        ));
        return new ResponsiveLayout(new ScreenDimensions(width, height), responsiveCellSize);
    }

    record ResponsiveLayout(ScreenDimensions dimensions, int cellSize) {}

    @Override
    protected Parent buildContent() {
        Label title = new Label("Play");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));

        GameSettings settings = GameSettings.getInstance();
        audioStatus = new Label("Music: " + onOrOff(settings.isMusicOn())
                + "   Sound: " + onOrOff(settings.isSoundEffectsOn()));

        firstStatus = new Label();
        secondStatus = new Label();
        firstBoardView = new GameBoardView(game.firstPlayer().board(), cellSize);
        secondBoardView = new GameBoardView(game.secondPlayer().board(), cellSize);

        firstScore = new Label();
        secondScore = new Label();
        firstPreview = new TetrominoPreview();
        secondPreview = new TetrominoPreview();

        HBox firstPlayerPane = createPlayerPane(
                "Player 1",
                settings.getPlayerOneType().toString(),
                firstStatus,
                firstScore,
                firstPreview,
                firstBoardView
        );
        HBox secondPlayerPane = createPlayerPane(
                "Player 2",
                settings.getPlayerTwoType().toString(),
                secondStatus,
                secondScore,
                secondPreview,
                secondBoardView
        );
        HBox boards = new HBox(24, firstPlayerPane, secondPlayerPane);
        boards.setAlignment(Pos.TOP_CENTER);

        VBox content = new VBox(6, title, audioStatus, boards);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(12, 16, 6, 16));
        startGame();
        return content;
    }

    private HBox createPlayerPane(String playerName, String playerType, Label status,
                                  Label score, TetrominoPreview preview,
                                  GameBoardView boardView) {
        Label heading = new Label("Game Info (" + playerName + ")");
        heading.setFont(Font.font("System", FontWeight.BOLD, 14));
        Label type = new Label("Player Type: " + displayPlayerType(playerType));
        Label initialLevel = new Label(
                "Initial Level: " + GameSettings.getInstance().getGameLevel());
        score.setFont(Font.font("System", FontWeight.BOLD, 23));
        Label nextHeading = new Label("Next Tetromino:");
        nextHeading.setFont(Font.font("System", FontWeight.BOLD, 13));

        VBox information = new VBox(14, heading, type, initialLevel, status,
                score, nextHeading, preview.node());
        information.setPadding(new Insets(10));
        information.setMinWidth(170);

        HBox pane = new HBox(0, information, boardView.node());
        pane.setAlignment(Pos.TOP_CENTER);
        pane.setBorder(new Border(new BorderStroke(
                Color.BLUE, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(2))));
        return pane;
    }

    private String displayPlayerType(String playerType) {
        String lowerCase = playerType.toLowerCase();
        return Character.toUpperCase(lowerCase.charAt(0)) + lowerCase.substring(1);
    }

    private String onOrOff(boolean enabled) {
        return enabled ? "ON" : "OFF";
    }

    private void toggleSoundEffects() {
        GameSettings settings = GameSettings.getInstance();
        settings.setSoundEffectsOn(!settings.isSoundEffectsOn());
        audioStatus.setText("Music: " + onOrOff(settings.isMusicOn())
                + "   Sound: " + onOrOff(settings.isSoundEffectsOn()));
    }

    @Override
    protected void attachHandlers(Scene scene) {
        // An event filter receives arrow keys before focused JavaFX controls can
        // consume them for focus traversal or button navigation.
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            KeyCode key = event.getCode();
            if (key == KeyCode.SPACE) {
                event.consume();
                return;
            }
            boolean handled = false;
            if (key == KeyCode.P) {
                togglePause(System.nanoTime());
                handled = true;
            } else if (key == KeyCode.N) {
                toggleSoundEffects();
                handled = true;
            } else if (!paused) {
                var firstAction = firstKeys.actionFor(key);
                var secondAction = secondKeys.actionFor(key);
                if (firstInput != null) firstAction.ifPresent(firstInput::handle);
                if (secondInput != null) secondAction.ifPresent(secondInput::handle);
                handled = firstAction.isPresent() || secondAction.isPresent();
            }
            if (handled) {
                event.consume();
                renderBoth();
            }
        });
    }

    @Override
    protected void handleBackButton() {
        if (gameEndHandled) return;
        if (!game.firstPlayer().isRunning() && !game.secondPlayer().isRunning()) {
            handleGameOver();
            return;
        }
        boolean previouslyPaused = paused;
        pauseBoth(System.nanoTime());
        renderBoth();
        if (confirmEndGame()) {
            handleGameOver();
        } else if (!previouslyPaused) {
            resumeBoth(System.nanoTime());
        }
    }

    private boolean confirmEndGame() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(getStage());
        alert.setTitle("End Game");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to end the two-player game?");
        ButtonType no = new ButtonType("No");
        ButtonType yes = new ButtonType("Yes");
        alert.getButtonTypes().setAll(no, yes);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == yes;
    }

    private void startGame() {
        long now = System.nanoTime();
        firstController.start(now);
        secondController.start(now);
        paused = false;
        AudioManager.getInstance().startForGame();
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long currentTime) {
                firstController.update(currentTime);
                secondController.update(currentTime);
                renderBoth();
            }
        };
        gameLoop.start();
    }

    private void togglePause(long now) {
        if (paused) {
            resumeBoth(now);
        } else {
            pauseBoth(now);
        }
    }

    private void pauseBoth(long now) {
        firstController.pause(now);
        secondController.pause(now);
        paused = true;
    }

    private void resumeBoth(long now) {
        firstController.resume(now);
        secondController.resume(now);
        paused = false;
    }

    private void stopGame() {
        gameEndHandled = true;
        firstController.stop();
        secondController.stop();
        if (gameLoop != null) {
            gameLoop.stop();
        }
        AudioManager.getInstance().stopForGame();
    }

    private void renderBoth() {
        updateStatus(firstStatus, game.firstPlayer());
        updateStatus(secondStatus, game.secondPlayer());
        updateScoreAndPreview(firstScore, firstPreview, game.firstPlayer());
        updateScoreAndPreview(secondScore, secondPreview, game.secondPlayer());
        if (firstBoardView != null) {
            firstBoardView.render(
                    game.firstPlayer().engine(),
                    firstController.fallFraction(),
                    firstController.isPaused()
            );
        }
        if (secondBoardView != null) {
            secondBoardView.render(
                    game.secondPlayer().engine(),
                    secondController.fallFraction(),
                    secondController.isPaused()
            );
        }
        if (!paused
                && !game.firstPlayer().isRunning()
                && !game.secondPlayer().isRunning()
                && !gameEndHandled) {
            handleGameOver();
        }
    }

    private void updateStatus(Label label, GameSession session) {
        if (label == null) {
            return;
        }
        label.setText("Current Level: " + GameSettings.getInstance().getGameLevel()
                + "\n\nLines Erased: " + session.engine().clearedRows());
    }

    private void updateScoreAndPreview(Label score, TetrominoPreview preview,
                                       GameSession session) {
        if (score != null) score.setText("Score: " + session.engine().score());
        if (preview != null) preview.render(session.engine().nextShape());
    }

    private void handleGameOver() {
        if (gameEndHandled) return;
        stopGame();
        // Save the higher score first so the next player is checked against the final cutoff.
        int first = game.firstPlayer().engine().score() >= game.secondPlayer().engine().score() ? 1 : 2;
        savePlayerScore(first, 3 - first);
    }

    private void savePlayerScore(int playerNumber, int nextPlayer) {
        if (playerNumber == 0) {
            new MainMenuScreen(getStage()).show();
            return;
        }
        PlayerType type = playerNumber == 1 ? firstPlayerType : secondPlayerType;
        int score = playerNumber == 1 ? game.firstPlayer().engine().score() : game.secondPlayer().engine().score();
        String configuration = playerNumber == 1 ? firstScoreConfiguration : secondScoreConfiguration;
        HighScoreRepository scores = tetris.TetrisApplication.getHighScoreRepository();
        if (!HighScoreQualification.qualifies(scores, score)) {
            savePlayerScore(nextPlayer, 0);
            return;
        }
        if (type != PlayerType.HUMAN) {
            scores.addScore(new HighScoreEntry(type.displayName(), score, configuration));
            savePlayerScore(nextPlayer, 0);
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.initOwner(getStage());
        dialog.setTitle("Game Over");
        dialog.setHeaderText("Player " + playerNumber + " final score: " + score);
        dialog.setContentText("Enter your name:");
        dialog.setOnHidden(event -> {
            String name = dialog.getResult();
            if (name != null) {
                name = name.trim();
                if (name.isEmpty()) name = type.displayName();
                scores.addScore(new HighScoreEntry(name, score, configuration));
            }
            savePlayerScore(nextPlayer, 0);
        });
        dialog.show();
    }

}
