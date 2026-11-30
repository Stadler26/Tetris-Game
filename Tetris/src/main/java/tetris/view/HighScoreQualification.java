package tetris.view;

import tetris.model.HighScoreRepository;

/** Applies the leaderboard's existing-first tie policy before requesting a name. */
final class HighScoreQualification {
    private HighScoreQualification() {}

    static boolean qualifies(HighScoreRepository scores, int score) {
        return scores.findTopScores().stream()
                .filter(entry -> entry.score() >= score)
                .count() < 10;
    }
}
