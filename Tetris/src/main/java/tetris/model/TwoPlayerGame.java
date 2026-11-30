package tetris.model;

import java.util.Objects;

/** Coordinates two independent sessions that share only their piece order. */
public final class TwoPlayerGame {
    private static final int PLAYER_COUNT = 2;

    private final GameSession firstPlayer;
    private final GameSession secondPlayer;

    public TwoPlayerGame(GameSettings settings) {
        this(settings, new SharedTetrominoSequence(PLAYER_COUNT));
    }

    TwoPlayerGame(GameSettings settings, SharedTetrominoSequence sequence) {
        Objects.requireNonNull(settings, "settings");
        Objects.requireNonNull(sequence, "sequence");

        firstPlayer = createSession(
                "Player 1",
                settings.getFieldHeight(),
                settings.getFieldWidth(),
                sequence.sourceFor(0)
        );
        secondPlayer = createSession(
                "Player 2",
                settings.getFieldHeight(),
                settings.getFieldWidth(),
                sequence.sourceFor(1)
        );
    }

    TwoPlayerGame(int rows, int columns, SharedTetrominoSequence sequence) {
        Objects.requireNonNull(sequence, "sequence");
        firstPlayer = createSession("Player 1", rows, columns, sequence.sourceFor(0));
        secondPlayer = createSession("Player 2", rows, columns, sequence.sourceFor(1));
    }

    private GameSession createSession(
            String playerName,
            int rows,
            int columns,
            TetrominoSource source
    ) {
        GameBoard board = new GameBoard(rows, columns);
        return new GameSession(playerName, new GameEngine(board, source));
    }

    public GameSession firstPlayer() {
        return firstPlayer;
    }

    public GameSession secondPlayer() {
        return secondPlayer;
    }

    public void start() {
        firstPlayer.start();
        secondPlayer.start();
    }

    public void stop() {
        firstPlayer.stop();
        secondPlayer.stop();
    }
}
