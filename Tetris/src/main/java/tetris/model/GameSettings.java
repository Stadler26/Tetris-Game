package tetris.model;



/** Mutable application settings shared by configuration and game creation. */
public final class GameSettings {
    private static final GameSettings INSTANCE = new GameSettings();

    private int fieldWidth = 10;
    private int fieldHeight = 20;
    private int gameLevel = 1;
    private boolean musicOn = true;
    private boolean soundEffectsOn = true;
    private boolean extendModeOn;
    private PlayerType playerOneType = PlayerType.HUMAN;
    private PlayerType playerTwoType = PlayerType.HUMAN;
    private boolean showError = true;

    private GameSettings() {
        SettingsPersistence.loadInto(this);
    }

    public static GameSettings getInstance() { return INSTANCE; }
    public int getFieldWidth() { return fieldWidth; }
    public void setFieldWidth(int value) {
        fieldWidth = clamp(value, 5, 15);
        save();
    }
    public int getFieldHeight() { return fieldHeight; }
    public void setFieldHeight(int value) {
        fieldHeight = clamp(value, 15, 30);
        save();
    }
    public int getGameLevel() { return gameLevel; }
    public void setGameLevel(int value) {
        gameLevel = clamp(value, 1, 10);
        save();
    }
    public boolean isMusicOn() { return musicOn; }
    public void setMusicOn(boolean value) {
        musicOn = value;
        save();
    }
    public boolean isSoundEffectsOn() { return soundEffectsOn; }
    public void setSoundEffectsOn(boolean value) {
        soundEffectsOn = value;
        save();
    }
    public boolean isAiPlayOn() { return playerOneType == PlayerType.AI; }
    public void setAiPlayOn(boolean value) {
        playerOneType = value ? PlayerType.AI : PlayerType.HUMAN;
        save();
    }
    public boolean isExtendModeOn() { return extendModeOn; }
    public void setExtendModeOn(boolean value) {
        extendModeOn = value;
        save();
    }
    public PlayerType getPlayerOneType() { return playerOneType; }
    public void setPlayerOneType(PlayerType value) {
        playerOneType = java.util.Objects.requireNonNull(value, "value");
        save();
    }
    public PlayerType getPlayerTwoType() { return playerTwoType; }
    public void setPlayerTwoType(PlayerType value) {
        playerTwoType = java.util.Objects.requireNonNull(value, "value");
        save();
    }

    public boolean getShowError() { return showError; }
    public void setShowError(boolean value) { showError = value; }

    /* Used only while loading so a valid file does not trigger one write per setting. */
    void restore(int width, int height, int level, boolean music, boolean soundEffects,
                 boolean aiPlay, boolean extendMode,
                 PlayerType restoredPlayerOneType, PlayerType restoredPlayerTwoType) {
        fieldWidth = clamp(width, 5, 15);
        fieldHeight = clamp(height, 15, 30);
        gameLevel = clamp(level, 1, 10);
        musicOn = music;
        soundEffectsOn = soundEffects;
        extendModeOn = extendMode;
        playerOneType = restoredPlayerOneType != null
                ? restoredPlayerOneType
                : (aiPlay ? PlayerType.AI : PlayerType.HUMAN);
        playerTwoType = restoredPlayerTwoType != null
                ? restoredPlayerTwoType
                : PlayerType.HUMAN;
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private void save() {
        SettingsPersistence.save(this);
    }
}
