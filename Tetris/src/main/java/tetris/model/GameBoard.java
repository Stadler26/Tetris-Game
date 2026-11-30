package tetris.model;



import javafx.scene.paint.Color;

/** Owns board occupancy, collision detection, locking and row clearing. */
public final class GameBoard {
    private final Color[][] cells;

    public GameBoard(int rows, int columns) {
        if (rows < 1 || columns < 1) throw new IllegalArgumentException("Board dimensions must be positive");
        cells = new Color[rows][columns];
    }

    public int rows() { return cells.length; }
    public int columns() { return cells[0].length; }
    public Color cellAt(int row, int column) { return cells[row][column]; }

    /** Returns an independent board containing the same occupied cells. */
    public GameBoard copy() {
        GameBoard copy = new GameBoard(rows(), columns());
        for (int row = 0; row < rows(); row++) {
            copy.cells[row] = cells[row].clone();
        }
        return copy;
    }

    public boolean canPlace(Tetromino piece) {
        for (Position cell : piece.cells()) {
            int row = piece.row() + cell.row();
            int column = piece.column() + cell.col();
            if (column < 0 || column >= columns() || row >= rows()) return false;
            if (row >= 0 && cells[row][column] != null) return false;
        }
        return true;
    }

    public boolean canMoveDown(Tetromino piece) {
        piece.moveDown();
        boolean valid = canPlace(piece);
        piece.moveUp();
        return valid;
    }

    public int lock(Tetromino piece) {
        for (Position cell : piece.cells()) {
            int row = piece.row() + cell.row();
            int column = piece.column() + cell.col();
            if (row >= 0 && row < rows() && column >= 0 && column < columns()) {
                cells[row][column] = piece.color();
            }
        }
        return clearFullRows();
    }

    private int clearFullRows() {
        int writeRow = rows() - 1;
        int cleared = 0;
        for (int readRow = rows() - 1; readRow >= 0; readRow--) {
            if (isFull(readRow)) {
                cleared++;
            } else {
                cells[writeRow--] = cells[readRow].clone();
            }
        }
        while (writeRow >= 0) cells[writeRow--] = new Color[columns()];
        return cleared;
    }

    private boolean isFull(int row) {
        for (Color cell : cells[row]) if (cell == null) return false;
        return true;
    }

    public int[][] getIntCells() {
        final int[][] intCells = new int[cells.length][cells[0].length];
        for (int i = 0; i < cells.length; i++) {
            for (int j = 0; j < cells[i].length; j++) {
                intCells[i][j] = (cells[i][j] != null) ? 1 : -1;
            }
        }
        return intCells;
    }
}
