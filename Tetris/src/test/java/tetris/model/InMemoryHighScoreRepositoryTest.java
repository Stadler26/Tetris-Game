package tetris.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryHighScoreRepositoryTest {
    private HighScoreRepository createEmptyRepository() {
        HighScoreRepository repository = new InMemoryHighScoreRepository();
        repository.clearScores();
        return repository;
    }

    @Test
    void addsHighScoreWithNameAndScore() {
        HighScoreRepository repository = createEmptyRepository();
        HighScoreEntry entry = new HighScoreEntry("Jovana", 600);

        repository.addScore(entry);

        assertEquals(List.of(entry), repository.findTopScores());
    }

    @Test
    void returnsScoresHighestToLowest() {
        HighScoreRepository repository = createEmptyRepository();
        HighScoreEntry low = new HighScoreEntry("Low", 100);
        HighScoreEntry high = new HighScoreEntry("High", 1000);
        HighScoreEntry middle = new HighScoreEntry("Middle", 300);
        repository.addScore(low);
        repository.addScore(high);
        repository.addScore(middle);

        assertEquals(List.of(high, middle, low), repository.findTopScores());
    }

    @Test
    void returnsOnlyTheTenHighestScores() {
        HighScoreRepository repository = createEmptyRepository();
        for (int score = 100; score <= 1200; score += 100) {
            repository.addScore(new HighScoreEntry("Player " + score, score));
        }

        List<HighScoreEntry> topScores = repository.findTopScores();

        assertEquals(10, topScores.size());
        for (int index = 0; index < 10; index++) {
            assertEquals(1200 - index * 100, topScores.get(index).score());
        }
    }

    @Test
    void clearsAllScores() {
        HighScoreRepository repository = createEmptyRepository();
        repository.addScore(new HighScoreEntry("Jovana", 600));
        repository.addScore(new HighScoreEntry("Tom", 300));

        repository.clearScores();

        assertTrue(repository.findTopScores().isEmpty());
    }

    @Test
    void canAddScoreAfterClearing() {
        HighScoreRepository repository = createEmptyRepository();
        repository.addScore(new HighScoreEntry("Old", 1000));
        repository.clearScores();
        HighScoreEntry newEntry = new HighScoreEntry("New", 100);

        repository.addScore(newEntry);

        assertEquals(List.of(newEntry), repository.findTopScores());
    }
}
