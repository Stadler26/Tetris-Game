package tetris.view;

import tetris.model.GameSettings;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.AudioClip;

import java.net.URL;

/** Owns the looping background-music player used during a game. */
public final class AudioManager {
    private static final String BACKGROUND_MUSIC =
            "/audio/2021-08-16_-_8_Bit_Adventure_-_www.FesliyanStudios.com.mp3";
    private static final String MENU_SOUND = "/audio/menu.mp3";
    private static final String MOVE_SOUND = "/audio/move.mp3";
    private static final AudioManager INSTANCE = new AudioManager();

    private MediaPlayer musicPlayer;
    private AudioClip menuSound;
    private AudioClip moveSound;
    private boolean gameActive;

    private AudioManager() {
    }

    public static AudioManager getInstance() {
        return INSTANCE;
    }

    /** Starts (or resumes) music when a game opens, if the preference permits it. */
    public void startForGame() {
        gameActive = true;
        updateMusicState();
    }

    /** Stops music when the current game ends. */
    public void stopForGame() {
        gameActive = false;
        if (musicPlayer != null) {
            musicPlayer.stop();
        }
    }

    /** Applies the current music preference without playing music outside a game. */
    public void updateMusicState() {
        if (!gameActive) {
            return;
        }

        if (GameSettings.getInstance().isMusicOn()) {
            if (createPlayerIfNeeded()) {
                musicPlayer.play();
            }
        } else if (musicPlayer != null) {
            musicPlayer.pause();
        }
    }

    /** Plays the shared menu sound when sound effects are enabled. */
    public void playMenuSound() {
        if (!GameSettings.getInstance().isSoundEffectsOn()) {
            return;
        }
        if (menuSound == null) {
            menuSound = createSoundEffect(MENU_SOUND);
        }
        if (menuSound != null) {
            menuSound.play();
        }
    }

    /** Plays the movement sound after a successful horizontal block movement. */
    public void playMoveSound() {
        if (!GameSettings.getInstance().isSoundEffectsOn()) {
            return;
        }
        if (moveSound == null) {
            moveSound = createSoundEffect(MOVE_SOUND);
        }
        if (moveSound != null) {
            moveSound.play();
        }
    }

    private boolean createPlayerIfNeeded() {
        if (musicPlayer != null) {
            return true;
        }

        URL resource = AudioManager.class.getResource(BACKGROUND_MUSIC);
        if (resource == null) {
            System.err.println("Background music resource was not found: " + BACKGROUND_MUSIC);
            return false;
        }

        try {
            musicPlayer = new MediaPlayer(new Media(resource.toExternalForm()));
            musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            musicPlayer.setOnError(() -> System.err.println(
                    "Background music could not be played: " + musicPlayer.getError()));
            return true;
        } catch (RuntimeException exception) {
            System.err.println("Background music could not be loaded: " + exception.getMessage());
            return false;
        }
    }

    private AudioClip createSoundEffect(String resourcePath) {
        URL resource = AudioManager.class.getResource(resourcePath);
        if (resource == null) {
            System.err.println("Sound-effect resource was not found: " + resourcePath);
            return null;
        }

        try {
            return new AudioClip(resource.toExternalForm());
        } catch (RuntimeException exception) {
            System.err.println("Sound effect could not be loaded: " + exception.getMessage());
            return null;
        }
    }
}
