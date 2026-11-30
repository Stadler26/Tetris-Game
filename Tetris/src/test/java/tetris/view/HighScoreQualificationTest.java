package tetris.view;

import org.junit.jupiter.api.Test;
import tetris.model.HighScoreEntry;
import tetris.model.InMemoryHighScoreRepository;

import static org.junit.jupiter.api.Assertions.*;

class HighScoreQualificationTest {
    @Test
    void acceptsScoresWhenThereAreVacanciesIncludingZero() {
        var scores = new InMemoryHighScoreRepository();
        assertTrue(HighScoreQualification.qualifies(scores, 0));
        for (int i = 0; i < 9; i++) scores.addScore(new HighScoreEntry("Existing", 100));
        assertTrue(HighScoreQualification.qualifies(scores, 0));
    }

    @Test
    void fullLeaderboardRequiresBeatingTenthPlace() {
        var scores = new InMemoryHighScoreRepository();
        for (int i = 1; i <= 10; i++) scores.addScore(new HighScoreEntry("Existing", i * 100));
        assertFalse(HighScoreQualification.qualifies(scores, 99));
        assertFalse(HighScoreQualification.qualifies(scores, 100));
        assertTrue(HighScoreQualification.qualifies(scores, 101));
    }

    @Test
    void secondPlayerUsesCutoffAfterFirstPlayerIsSaved() {
        var scores = new InMemoryHighScoreRepository();
        for (int i = 0; i < 9; i++) scores.addScore(new HighScoreEntry("Existing", 1000));
        assertTrue(HighScoreQualification.qualifies(scores, 500));
        scores.addScore(new HighScoreEntry("AI", 500));
        assertFalse(HighScoreQualification.qualifies(scores, 400));
    }
}
