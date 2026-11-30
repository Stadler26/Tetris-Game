package tetris.model;

public class PureGame {
    private final int width;
    private final int height;
    private final int[][] cells;
    private int[][] currentShape;
    private int[][] nextShape;

    public PureGame(final int height, final int width) {
        this.height = height;
        this.width = width;
        this.cells = new int[height][width];
    }

    public void setCells(final int[][] cells) {
        for (int y = 0; y < this.height; ++y) {
            for (int x = 0; x < this.width; ++x) {
                this.cells[y][x] = ((cells[y][x] != -1) ? 1 : 0);
            }
        }
    }

    public void setCurrentShape(final int[][] currentShape) {
        this.currentShape = currentShape;
    }

    public void setNextShape(final int[][] nextShape) {
        this.nextShape = nextShape;
    }
}
