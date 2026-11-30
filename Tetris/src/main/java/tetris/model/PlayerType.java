package tetris.model;

/** Supported sources of input for a configured player. */
public enum PlayerType {
    HUMAN("Human"),
    AI("AI"),
    EXTERNAL("External");

    private final String displayName;

    PlayerType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
