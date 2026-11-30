package tetris.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonHighScoreRepositoryTest {
    @TempDir
    Path temporaryDirectory;

    @ParameterizedTest
    @EnumSource(PlayerType.class)
    void playerConfigurationsSurviveReload(PlayerType playerType) {
        Path file = temporaryDirectory.resolve("player-settings.json");
        GameSettings settings = GameSettings.getInstance();
        String dimensions = settings.getFieldWidth() + "x" + settings.getFieldHeight()
                + "(" + settings.getGameLevel() + ") " + playerType.displayName();
        JsonHighScoreRepository repository = new JsonHighScoreRepository(file);
        repository.addScore(new HighScoreEntry("Single", 6500,
                HighScoreEntry.configurationFor(settings, playerType, false)));
        repository.addScore(new HighScoreEntry("Two", 600,
                HighScoreEntry.configurationFor(settings, playerType, true)));

        var reloaded = new JsonHighScoreRepository(file).findTopScores();
        assertEquals(dimensions + " Single", reloaded.get(0).configuration());
        assertEquals(dimensions + " 2-player", reloaded.get(1).configuration());
    }

    @Test
    void scoresSurviveRepositoryReload() {
        Path file = temporaryDirectory.resolve("settings.json");
        JsonHighScoreRepository repository = new JsonHighScoreRepository(file);
        HighScoreEntry entry = new HighScoreEntry("Player", 900, "12x15(1) Human Single");
        repository.addScore(entry);

        JsonHighScoreRepository reloaded = new JsonHighScoreRepository(file);

        assertEquals(List.of(entry), reloaded.findTopScores());
    }

    @Test
    void savingAndClearingScoresPreservesOtherJsonSettings() throws IOException {
        Path file = temporaryDirectory.resolve("settings.json");
        Files.writeString(file, """
                {
                  "fieldWidth": 12,
                  "musicOn": false
                }
                """);

        JsonHighScoreRepository repository = new JsonHighScoreRepository(file);
        repository.addScore(new HighScoreEntry("Player", 500));
        assertTrue(Files.readString(file).contains("\"fieldWidth\": 12"));
        assertTrue(Files.readString(file).contains("\"musicOn\": false"));

        repository.clearScores();

        assertTrue(Files.readString(file).contains("\"fieldWidth\": 12"));
        assertTrue(new JsonHighScoreRepository(file).findTopScores().isEmpty());
    }

    @Test
    void savingSettingsPreservesExistingScores() throws IOException {
        Path file = temporaryDirectory.resolve("settings.json");
        Files.writeString(file, """
                {
                  "highScores": [{"name": "Player", "score": 700}]
                }
                """);

        SettingsPersistence.save(GameSettings.getInstance(), file);

        assertEquals(List.of(new HighScoreEntry("Player", 700)),
                SettingsPersistence.loadScores(file));
    }
}
