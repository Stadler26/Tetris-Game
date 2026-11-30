package tetris.model;

import java.util.Objects;


/** Coordinates Tetris use cases without depending on JavaFX controls or timing. */
public final class GameEngine {
    private final GameBoard board;
    private final TetrominoSource pieceSource;
    private Tetromino activePiece;
    private Tetromino nextPiece;
    private boolean running;
    private int clearedRows;
    private int score;
    private int pieceIndex = 0;

    public GameEngine(GameBoard board, TetrominoSource pieceSource) {
        this.board = Objects.requireNonNull(board, "board");
        this.pieceSource = Objects.requireNonNull(pieceSource, "pieceSource");
    }

    public void start() { running = true; spawn(); }
    public void stop() { running = false; }
    public boolean isRunning() { return running; }
    public GameBoard board() { return board; }
    public Tetromino activePiece() { return activePiece; }
    public TetrominoShape nextShape() {
        return nextPiece == null ? null : nextPiece.shape();
    }
    public int clearedRows() { return clearedRows; }
    public int score() { return score; }

    /** @return true when the active piece was able to move horizontally. */
    public boolean moveHorizontal(int direction) {
        if (!running || direction == 0) return false;
        if (direction < 0) activePiece.moveLeft(); else activePiece.moveRight();
        if (!board.canPlace(activePiece)) {
            if (direction < 0) activePiece.moveRight(); else activePiece.moveLeft();
            return false;
        }
        return true;
    }

    public void rotate() {
        if (!running) return;
        activePiece.rotateClockwise();
        if (!board.canPlace(activePiece)) activePiece.rotateCounterClockwise();
    }

    public void stepDown() {
        if (!running) return;
        if (board.canMoveDown(activePiece)) activePiece.moveDown();
        if (!board.canMoveDown(activePiece)) lockAndSpawn();
    }

    private void lockAndSpawn() {
        int rowsErased = board.lock(activePiece);
        clearedRows += rowsErased;
        score += switch (rowsErased) {
            case 1 -> 100;
            case 2 -> 300;
            case 3 -> 600;
            case 4 -> 1000;
            default -> 0;
        };
        spawn();
    }

    private void spawn() {
        if (nextPiece == null) nextPiece = pieceSource.next();
        activePiece = nextPiece;
        nextPiece = pieceSource.next();
        activePiece.setIndex(++pieceIndex);
        activePiece.moveTo(0, board.columns() / 2 - 2);
        if (!board.canPlace(activePiece)) running = false;
    }
}
