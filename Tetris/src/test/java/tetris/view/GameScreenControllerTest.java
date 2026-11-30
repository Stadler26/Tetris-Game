package tetris.view;

import org.junit.jupiter.api.Test;
import tetris.controller.AIPlayerController;
import tetris.controller.ExternalPlayerController;
import tetris.controller.HumanPlayerController;
import tetris.controller.PlayerController;
import tetris.model.GameBoard;
import tetris.model.GameEngine;
import tetris.model.PlayerType;
import tetris.model.TShape;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class GameScreenControllerTest {
    @Test
    void createsHumanPlayerControllerForHumanPlayerType() {
        PlayerController controller = createController(PlayerType.HUMAN);

        assertInstanceOf(HumanPlayerController.class, controller);
    }

    @Test
    void createsAIPlayerControllerForAIPlayerType() {
        PlayerController controller = createController(PlayerType.AI);

        assertInstanceOf(AIPlayerController.class, controller);
    }

    @Test
    void createsExternalPlayerControllerForExternalPlayerType() {
        PlayerController controller = createController(PlayerType.EXTERNAL);

        assertInstanceOf(ExternalPlayerController.class, controller);
    }

    private PlayerController createController(PlayerType playerType) {
        return GameScreen.createPlayerController(createEngine(), 1, playerType, () -> { }, null);
    }

    private GameEngine createEngine() {
        return new GameEngine(new GameBoard(20, 10), TShape::new);
    }
}
