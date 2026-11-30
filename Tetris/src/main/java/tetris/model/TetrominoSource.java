package tetris.model;

/** Supplies a fresh tetromino whenever the game engine needs a new piece. */
@FunctionalInterface
public interface TetrominoSource {
    Tetromino next();
}
