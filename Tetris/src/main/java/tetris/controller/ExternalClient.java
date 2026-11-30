package tetris.controller;

import javafx.scene.control.Alert;
import javafx.stage.Stage;
import tetris.model.GameSettings;
import tetris.model.OpMove;
import tetris.model.PureGame;
import tetris.model.SocketClient;

import java.util.Objects;

public class ExternalClient {
    private final GameController controller;
    private final Stage stage;
    private int opColumn = -1;
    private int opRotate = -1;
    private int index = 0;
    private long lastUpdate = 0;

    public ExternalClient(GameController controller, Stage stage) {
        this.controller = controller;
        this.stage = stage;
    }

    public void tick(long now) {
        if (now - lastUpdate > 100_000_000L) {
            lastUpdate = now;
            int newIndex = controller.engine().activePiece().getIndex();
            if (newIndex != index) {
                index = newIndex;
                getOpMove(now);
            }
            moveToOpMove();
        }
    }

    public void getOpMove(long now) {
        final PureGame pg = new PureGame(GameSettings.getInstance().getFieldHeight(), GameSettings.getInstance().getFieldWidth());
        int[][] cells = controller.board().getIntCells();
        pg.setCells(cells);
        int[][] shape = controller.engine().activePiece().getServerCells();
        pg.setCurrentShape(shape);
        pg.setNextShape(Objects.requireNonNull(controller.engine().nextShape()).serverCellsAt(0));
        OpMove opMove = SocketClient.sendObject(pg);
        if (opMove != null) {
            opColumn = opMove.opX();
            opRotate = opMove.opRotate();
            GameSettings.getInstance().setShowError(true);
        }
        else {
            index = -1;
            showError(now);
        }
    }

    private void moveToOpMove() {
        if (opColumn != -1 && opRotate != -1 && index != -1) {
            boolean moved = false;

            final int rotation = controller.engine().activePiece().rotation();
            if (rotation != opRotate) {
                controller.rotate();
                moved = true;
            }

            final int column = controller.engine().activePiece().getServerCol();
            if (column > opColumn) {
                controller.moveHorizontally(-1);
                moved = true;
            }
            if (column < opColumn) {
                controller.moveHorizontally(1);
                moved = true;
            }

            if (!moved) {
                controller.moveDown();
            }
        }
    }

    private void showError(long now) {
        GameSettings settings = GameSettings.getInstance();
        if (settings.getShowError()) {
            settings.setShowError(false);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(stage);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("You need to start TetrisServer to use external player mode.");
            alert.show();
        }
    }
}
