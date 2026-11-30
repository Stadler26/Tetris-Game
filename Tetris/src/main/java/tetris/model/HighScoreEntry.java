package tetris.model;



public record HighScoreEntry (String name, int score, String configuration) {
    public HighScoreEntry {
        if (configuration == null || configuration.isBlank()) configuration = "---";
    }

    public HighScoreEntry(String name, int score) {
        this(name, score, "---");
    }

    public static String configurationFor(GameSettings settings, PlayerType playerType, boolean twoPlayer) {
        return settings.getFieldWidth() + "x" + settings.getFieldHeight()
                + "(" + settings.getGameLevel() + ") " + playerType.displayName()
                + (twoPlayer ? " 2-player" : " Single");
    }

}

