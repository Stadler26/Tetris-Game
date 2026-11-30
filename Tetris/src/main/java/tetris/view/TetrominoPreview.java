package tetris.view;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import tetris.model.Position;
import tetris.model.ShapeTetromino;
import tetris.model.Tetromino;
import tetris.model.TetrominoShape;

/** Draws the queued tetromino without owning any game rules. */
final class TetrominoPreview {
    private static final int CELL_SIZE = 20;
    private static final int PREVIEW_CELLS = 5;
    private final Canvas canvas = new Canvas(PREVIEW_CELLS * CELL_SIZE, 4 * CELL_SIZE);

    Canvas node() {
        return canvas;
    }

    void render(TetrominoShape shape) {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(Color.WHITE);
        graphics.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        graphics.setStroke(Color.LIGHTGRAY);
        graphics.strokeRect(0, 0, canvas.getWidth(), canvas.getHeight());
        if (shape == null) return;

        Tetromino tetromino = new ShapeTetromino(shape);
        for (Position cell : tetromino.cells()) {
            double x = (cell.col() + 0.5) * CELL_SIZE;
            double y = (cell.row() + 0.75) * CELL_SIZE;
            graphics.setFill(shape.color());
            graphics.fillRect(x, y, CELL_SIZE, CELL_SIZE);
            graphics.setStroke(Color.BLACK);
            graphics.strokeRect(x, y, CELL_SIZE, CELL_SIZE);
        }
    }
}
