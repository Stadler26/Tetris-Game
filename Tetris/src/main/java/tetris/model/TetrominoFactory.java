package tetris.model;



/** Creation abstraction kept for compatibility with existing factory clients. */
public interface TetrominoFactory extends TetrominoSource {
    Tetromino create();

    @Override
    default Tetromino next() {
        return create();
    }
}
