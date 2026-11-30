package tetris.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** High-score repository persisted alongside game settings in the user's JSON file. */
public final class JsonHighScoreRepository implements HighScoreRepository {
    private final Path file;
    private final List<HighScoreEntry> scores;

    public JsonHighScoreRepository() {
        this.file = null;
        this.scores = new ArrayList<>(SettingsPersistence.loadScores());
    }

    JsonHighScoreRepository(Path file) {
        this.file = file;
        this.scores = new ArrayList<>(SettingsPersistence.loadScores(file));
    }

    @Override
    public synchronized void addScore(HighScoreEntry entry) {
        scores.add(entry);
        save();
    }

    @Override
    public synchronized void clearScores() {
        scores.clear();
        save();
    }

    @Override
    public synchronized List<HighScoreEntry> findTopScores() {
        return scores.stream()
                .sorted(Comparator.comparingInt(HighScoreEntry::score).reversed())
                .limit(10)
                .toList();
    }

    private void save() {
        if (file == null) {
            SettingsPersistence.saveScores(scores);
        } else {
            SettingsPersistence.saveScores(file, scores);
        }
    }
}
