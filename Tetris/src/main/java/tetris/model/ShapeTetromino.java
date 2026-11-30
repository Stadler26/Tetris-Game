package tetris.model;

import java.util.Objects;

/** A tetromino created from a supplied shape. */
public final class ShapeTetromino extends Tetromino {
    public ShapeTetromino(TetrominoShape shape) {
        super(Objects.requireNonNull(shape, "shape"));
    }
}
