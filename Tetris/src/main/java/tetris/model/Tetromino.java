package tetris.model;



import javafx.scene.paint.Color;

public abstract class Tetromino implements Movable {
    private final TetrominoShape shape;

    protected int row;
    protected int col;
    protected int rotation;
    protected int index;

    protected Tetromino(TetrominoShape shape) {
        this.shape = shape;
    }

    private int[][] getCells() {
        return shape.cellsAt(rotation);
    }

    public int[][] getServerCells() {
        return shape.serverCellsAt(rotation);
    }

    public int getServerCol() {
        int leftmost = 10;
        for (Position cell : cells()) {
            int column = this.col + cell.col();
            leftmost = Math.min(leftmost, column);
        }
        return leftmost;
    }

    @Override
    public void moveLeft() {
        col--;
    }

    @Override
    public void moveRight() {
        col++;
    }

    @Override
    public void moveDown() {
        row++;
    }

    public void moveUp() { row--; }

    @Override
    public void rotateClockwise() {
        rotation = (rotation + 1) % shape.rotationCount();
    }

    public void rotateCounterClockwise() {
        rotation = (rotation - 1 + shape.rotationCount()) % shape.rotationCount();
    }

    public void moveTo(int row, int column) {
        this.row = row;
        this.col = column;
    }

    public int row() { return row; }
    public int column() { return col; }
    public int rotationCount() { return shape.rotationCount(); }
    public TetrominoShape shape() { return shape; }
    public Color color() { return shape.color(); }
    public int rotation() { return rotation; }

    public void setIndex(int index) { this.index = index; }
    public int getIndex() { return index; }

    public Position[] cells() {
        int[][] state = getCells();
        Position[] cells = new Position[state.length];
        for (int i = 0; i < state.length; i++) cells[i] = new Position(state[i][0], state[i][1]);
        return cells;
    }
}
