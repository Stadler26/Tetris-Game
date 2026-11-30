package tetris.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Gives each player an independent cursor over one shared random shape sequence.
 * A faster player can request more pieces without changing the pieces that a
 * slower player will receive.
 */
public final class SharedTetrominoSequence {
    private static final TetrominoShape[] SHAPES = TetrominoShape.values();

    private final List<TetrominoShape> sequence = new ArrayList<>();
    private final int[] positions;
    private final Random random;

    public SharedTetrominoSequence(int playerCount) {
        this(playerCount, new Random());
    }

    public SharedTetrominoSequence(int playerCount, Random random) {
        if (playerCount < 1) {
            throw new IllegalArgumentException("playerCount must be at least one");
        }
        positions = new int[playerCount];
        this.random = Objects.requireNonNull(random, "random");
    }

    public TetrominoSource sourceFor(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= positions.length) {
            throw new IllegalArgumentException("Invalid player index: " + playerIndex);
        }
        return () -> new ShapeTetromino(nextShape(playerIndex));
    }

    private TetrominoShape nextShape(int playerIndex) {
        int position = positions[playerIndex]++;
        while (sequence.size() <= position) {
            sequence.add(SHAPES[random.nextInt(SHAPES.length)]);
        }
        return sequence.get(position);
    }
}
