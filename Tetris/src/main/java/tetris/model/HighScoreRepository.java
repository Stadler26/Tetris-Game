package tetris.model;



import java.util.List;

/** Data source boundary for high scores. */
public interface HighScoreRepository {
    void addScore(HighScoreEntry entry);
    void clearScores();
    List<HighScoreEntry> findTopScores();
}
