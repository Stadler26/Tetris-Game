package tetris.view;

import tetris.model.GameBoard;
import tetris.model.GameEngine;
import tetris.model.Position;
import tetris.model.Tetromino;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

/** Renders game state; it contains no movement or collision rules. */
public final class GameRenderer {
    private static final double TWO_LINE_PAUSE_THRESHOLD = 220;

    private final GraphicsContext graphics;
    private final int cellSize;

    public GameRenderer(GraphicsContext graphics, int cellSize) {
        this.graphics = graphics;
        this.cellSize = cellSize;
    }

    public void render(GameEngine game, double fallFraction, boolean paused) {
        GameBoard board = game.board();
        double width = board.columns() * cellSize;
        double height = board.rows() * cellSize;
        graphics.setFill(Color.WHITE);
        graphics.fillRect(0, 0, width, height);

        for (int row = 0; row < board.rows(); row++) {
            for (int column = 0; column < board.columns(); column++) {
                drawCell(row, column, board.cellAt(row, column));
            }
        }

        Tetromino piece = game.activePiece();
        if (game.isRunning() && piece != null) {
            double fraction = board.canMoveDown(piece) ? fallFraction : 0;
            for (Position cell : piece.cells()) {
                drawCell(piece.row() + cell.row() + fraction, piece.column() + cell.col(), piece.color());
            }
        }
        if (paused) drawPauseOverlay(width, height);
        graphics.setStroke(Color.BLACK);
        graphics.strokeRect(0, 0, width, height);
    }

    private void drawCell(double row, int column, Color color) {
        if (color == null) return;
        double x = column * cellSize;
        double y = row * cellSize;
        graphics.setFill(color);
        graphics.fillRect(x, y, cellSize, cellSize);
        graphics.setStroke(Color.BLACK);
        graphics.strokeRect(x, y, cellSize, cellSize);
    }

    private void drawPauseOverlay(double width, double height) {
        double bannerHeight = height / 6;
        double centreY = height / 2;
        double horizontalPadding = width / 20;
        graphics.save();
        graphics.setFill(Color.rgb(0, 0, 0, 0.8));
        graphics.fillRect(0, centreY - bannerHeight / 2, width, bannerHeight);
        graphics.setFill(Color.WHITE);
        graphics.setFont(Font.font(
                "Serif", FontWeight.BOLD, FontPosture.ITALIC, Math.min(14, bannerHeight / 3)));
        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.setTextBaseline(VPos.CENTER);
        double textWidth = width - 2 * horizontalPadding;
        if (width < TWO_LINE_PAUSE_THRESHOLD) {
            double lineOffset = graphics.getFont().getSize() * 0.65;
            graphics.fillText("Game is paused,", width / 2, centreY - lineOffset, textWidth);
            graphics.fillText("press P to continue", width / 2, centreY + lineOffset, textWidth);
        } else {
            graphics.fillText(
                    "Game is paused, press P to continue",
                    width / 2,
                    centreY,
                    textWidth
            );
        }
        graphics.restore();
    }
}
