package tetris.view;

import javafx.scene.canvas.Canvas;
import tetris.model.GameBoard;
import tetris.model.GameEngine;

import java.util.Objects;

/** Reusable JavaFX view for rendering one game board. */
public final class GameBoardView {
    private final Canvas canvas;
    private final GameRenderer renderer;

    public GameBoardView(GameBoard board, int cellSize) {
        Objects.requireNonNull(board, "board");
        if (cellSize < 1) {
            throw new IllegalArgumentException("cellSize must be positive");
        }
        canvas = new Canvas(board.columns() * cellSize, board.rows() * cellSize);
        renderer = new GameRenderer(canvas.getGraphicsContext2D(), cellSize);
    }

    public Canvas node() {
        return canvas;
    }

    public void render(GameEngine engine, double fallFraction, boolean paused) {
        renderer.render(engine, fallFraction, paused);
    }
}
