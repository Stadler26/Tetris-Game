package tetris.model;



import java.util.Random;

public final class RandomTetrominoFactory implements TetrominoFactory {
    private final Random random;
    private static final TetrominoShape[] SHAPES = TetrominoShape.values();

    public RandomTetrominoFactory() { this(new Random()); }

    RandomTetrominoFactory(Random random) { this.random = random; }

    @Override
    public Tetromino create() {
        return new DefinedTetromino(SHAPES[random.nextInt(SHAPES.length)]);
    }

    private static final class DefinedTetromino extends Tetromino {
        private DefinedTetromino(TetrominoShape shape) { super(shape); }
    }
}
