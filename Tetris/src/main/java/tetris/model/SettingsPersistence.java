package tetris.model;



import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads and writes the user's configuration and high scores in a JSON file. */
final class SettingsPersistence {
    private static final Path SETTINGS_FILE = Path.of(
            System.getProperty("user.home"), ".tetris", "settings.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private SettingsPersistence() {
    }

    static void loadInto(GameSettings settings) {
        if (!Files.isRegularFile(SETTINGS_FILE)) {
            return;
        }

        try {
            String json = Files.readString(SETTINGS_FILE, StandardCharsets.UTF_8);
            settings.restore(
                    integer(json, "fieldWidth", 10),
                    integer(json, "fieldHeight", 20),
                    integer(json, "gameLevel", 1),
                    bool(json, "musicOn", true),
                    bool(json, "soundEffectsOn", true),
                    bool(json, "aiPlayOn", false),
                    bool(json, "extendModeOn", false),
                    playerType(json, "playerOneType"),
                    playerType(json, "playerTwoType")
            );
        } catch (IOException | IllegalArgumentException ignored) {
            // Defaults remain available if the settings file is unreadable or malformed.
        }
    }

    static void save(GameSettings settings) {
        save(settings, SETTINGS_FILE);
    }

    static void save(GameSettings settings, Path file) {
        JsonObject json = readObject(file);
        json.addProperty("fieldWidth", settings.getFieldWidth());
        json.addProperty("fieldHeight", settings.getFieldHeight());
        json.addProperty("gameLevel", settings.getGameLevel());
        json.addProperty("musicOn", settings.isMusicOn());
        json.addProperty("soundEffectsOn", settings.isSoundEffectsOn());
        json.addProperty("aiPlayOn", settings.isAiPlayOn());
        json.addProperty("extendModeOn", settings.isExtendModeOn());
        json.addProperty("playerOneType", settings.getPlayerOneType().name());
        json.addProperty("playerTwoType", settings.getPlayerTwoType().name());
        writeObject(file, json);
    }

    static List<HighScoreEntry> loadScores() {
        return loadScores(SETTINGS_FILE);
    }

    static void saveScores(List<HighScoreEntry> scores) {
        saveScores(SETTINGS_FILE, scores);
    }

    static List<HighScoreEntry> loadScores(Path file) {
        JsonElement scoreData = readObject(file).get("highScores");
        if (scoreData == null || !scoreData.isJsonArray()) {
            return List.of();
        }

        List<HighScoreEntry> scores = new ArrayList<>();
        try {
            for (JsonElement item : scoreData.getAsJsonArray()) {
                HighScoreEntry entry = GSON.fromJson(item, HighScoreEntry.class);
                if (entry != null && entry.name() != null && entry.score() >= 0) {
                    scores.add(entry);
                }
            }
        } catch (JsonParseException | IllegalStateException exception) {
            return List.of();
        }
        return scores;
    }

    static void saveScores(Path file, List<HighScoreEntry> scores) {
        JsonObject json = readObject(file);
        JsonArray scoreData = GSON.toJsonTree(scores).getAsJsonArray();
        json.add("highScores", scoreData);
        writeObject(file, json);
    }

    private static JsonObject readObject(Path file) {
        if (!Files.isRegularFile(file)) {
            return new JsonObject();
        }
        try {
            JsonElement json = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            return json.isJsonObject() ? json.getAsJsonObject() : new JsonObject();
        } catch (IOException | JsonParseException exception) {
            return new JsonObject();
        }
    }

    private static void writeObject(Path file, JsonObject json) {
        Path parent = file.getParent();
        Path temporaryFile = null;
        try {
            Files.createDirectories(parent);
            temporaryFile = Files.createTempFile(parent, "settings-", ".tmp");
            Files.writeString(temporaryFile, GSON.toJson(json), StandardCharsets.UTF_8);
            try {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException exception) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            System.err.println("Could not save Tetris data: " + exception.getMessage());
        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException exception) {
                    System.err.println("Could not remove temporary Tetris data file: "
                            + exception.getMessage());
                }
            }
        }
    }

    private static int integer(String json, String key, int fallback) {
        Matcher matcher = valueFor(json, key, "(-?\\d+)");
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : fallback;
    }

    private static boolean bool(String json, String key, boolean fallback) {
        Matcher matcher = valueFor(json, key, "(true|false)");
        return matcher.find() ? Boolean.parseBoolean(matcher.group(1)) : fallback;
    }

    private static PlayerType playerType(String json, String key) {
        Matcher matcher = valueFor(json, key, "\\\"([A-Z]+)\\\"");
        if (!matcher.find()) {
            return null;
        }
        try {
            return PlayerType.valueOf(matcher.group(1));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static Matcher valueFor(String json, String key, String valuePattern) {
        return Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*" + valuePattern)
                .matcher(json);
    }
}
