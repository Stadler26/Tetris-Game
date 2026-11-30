package tetris.model;



import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** In-memory high-score store, primarily useful in tests. */
public final class InMemoryHighScoreRepository implements HighScoreRepository {
    private final List<HighScoreEntry> scores = new ArrayList<>();

    @Override
    public void addScore(HighScoreEntry entry) {
        scores.add(entry);
    }

    @Override
    public void clearScores() {
        scores.clear();
    }

    @Override
    public List<HighScoreEntry> findTopScores() {
        return scores.stream()
                .sorted(Comparator.comparingInt(HighScoreEntry::score).reversed())
                .limit(10)
                .toList();
    }
}
