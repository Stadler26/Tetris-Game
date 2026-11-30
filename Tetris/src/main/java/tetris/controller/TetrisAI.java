package tetris.controller;

import tetris.model.GameBoard;
import tetris.model.Position;
import tetris.model.ShapeTetromino;
import tetris.model.Tetromino;

import java.util.Objects;

/** Selects a placement using the lecturer-provided one-piece Tetris search. */
public final class TetrisAI {
    private static final int SPAWN_ROW = 0;

    private final BoardEvaluator evaluator = new BoardEvaluator();

    public Move findBestMove(GameBoard board, Tetromino activePiece) {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(activePiece, "activePiece");

        Move bestMove = null;
        int bestEvaluation = Integer.MIN_VALUE;

        for (int rotations = 0; rotations < activePiece.rotationCount(); rotations++) {
            ShapeTetromino rotatedPiece = createCandidate(activePiece, rotations, 0);
            int minimumColumn = minimumAnchorColumn(rotatedPiece);
            int maximumColumn = maximumAnchorColumn(board, rotatedPiece);

            for (int targetColumn = minimumColumn; targetColumn <= maximumColumn; targetColumn++) {
                ShapeTetromino candidate = createCandidate(activePiece, rotations, targetColumn);
                if (!board.canPlace(candidate)) {
                    continue;
                }

                while (board.canMoveDown(candidate)) {
                    candidate.moveDown();
                }

                GameBoard simulatedBoard = board.copy();
                int clearedLines = simulatedBoard.lock(candidate);
                int evaluation = evaluator.evaluate(simulatedBoard, clearedLines);

                if (bestMove == null || evaluation > bestEvaluation) {
                    bestMove = new Move(rotations, targetColumn);
                    bestEvaluation = evaluation;
                }
            }
        }

        return bestMove;
    }

    private ShapeTetromino createCandidate(Tetromino activePiece, int rotations, int column) {
        ShapeTetromino candidate = new ShapeTetromino(activePiece.shape());
        for (int rotation = 0; rotation < rotations; rotation++) {
            candidate.rotateClockwise();
        }
        candidate.moveTo(SPAWN_ROW, column);
        return candidate;
    }

    private int minimumAnchorColumn(Tetromino piece) {
        int minimumCellColumn = Integer.MAX_VALUE;
        for (Position cell : piece.cells()) {
            minimumCellColumn = Math.min(minimumCellColumn, cell.col());
        }
        return -minimumCellColumn;
    }

    private int maximumAnchorColumn(GameBoard board, Tetromino piece) {
        int maximumCellColumn = Integer.MIN_VALUE;
        for (Position cell : piece.cells()) {
            maximumCellColumn = Math.max(maximumCellColumn, cell.col());
        }
        return board.columns() - 1 - maximumCellColumn;
    }
}
