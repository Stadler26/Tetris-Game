package tetris.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SharedTetrominoSequenceTest {
    @Test
    void playersReceiveTheSameShapesWhenOneRunsAhead() {
        SharedTetrominoSequence sequence = new SharedTetrominoSequence(2, new Random(42));
        TetrominoSource firstPlayer = sequence.sourceFor(0);
        TetrominoSource secondPlayer = sequence.sourceFor(1);

        List<TetrominoShape> firstShapes = takeShapes(firstPlayer, 20);
        List<TetrominoShape> secondShapes = takeShapes(secondPlayer, 20);

        assertEquals(firstShapes, secondShapes);
    }

    @Test
    void eachRequestReturnsANewTetrominoInstance() {
        SharedTetrominoSequence sequence = new SharedTetrominoSequence(2, new Random(7));

        Tetromino first = sequence.sourceFor(0).next();
        Tetromino second = sequence.sourceFor(1).next();

        assertEquals(first.shape(), second.shape());
        assertNotSame(first, second);
    }

    @Test
    void rejectsInvalidPlayerIndexes() {
        SharedTetrominoSequence sequence = new SharedTetrominoSequence(2);

        assertThrows(IllegalArgumentException.class, () -> sequence.sourceFor(-1));
        assertThrows(IllegalArgumentException.class, () -> sequence.sourceFor(2));
    }

    @Test
    void rejectsAnInvalidPlayerCount() {
        assertThrows(IllegalArgumentException.class, () -> new SharedTetrominoSequence(0));
    }

    private List<TetrominoShape> takeShapes(TetrominoSource source, int count) {
        return IntStream.range(0, count)
                .mapToObj(index -> source.next().shape())
                .toList();
    }
}
