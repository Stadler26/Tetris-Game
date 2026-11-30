package tetris.model;



import javafx.scene.paint.Color;

/** Single source of truth for each tetromino's colour and unique rotations. */
public enum TetrominoShape {
    I(Color.CYAN, cells(1, 0, 1, 1, 1, 2, 1, 3), cells(0, 2, 1, 2, 2, 2, 3, 2)),
    J(Color.BLUE, cells(0, 0, 1, 0, 1, 1, 1, 2), cells(0, 1, 0, 2, 1, 1, 2, 1),
            cells(1, 0, 1, 1, 1, 2, 2, 2), cells(0, 1, 1, 1, 2, 0, 2, 1)),
    L(Color.ORANGE, cells(0, 2, 1, 0, 1, 1, 1, 2), cells(0, 1, 1, 1, 2, 1, 2, 2),
            cells(1, 0, 1, 1, 1, 2, 2, 0), cells(0, 0, 0, 1, 1, 1, 2, 1)),
    O(Color.YELLOW, cells(0, 1, 0, 2, 1, 1, 1, 2)),
    S(Color.GREEN, cells(0, 1, 0, 2, 1, 0, 1, 1), cells(0, 1, 1, 1, 1, 2, 2, 2)),
    T(Color.PURPLE, cells(0, 1, 1, 0, 1, 1, 1, 2), cells(0, 1, 1, 1, 1, 2, 2, 1),
            cells(1, 0, 1, 1, 1, 2, 2, 1), cells(0, 1, 1, 0, 1, 1, 2, 1)),
    Z(Color.RED, cells(0, 0, 0, 1, 1, 1, 1, 2), cells(0, 2, 1, 1, 1, 2, 2, 1));

    private final Color color;
    private final int[][][] rotations;

    TetrominoShape(Color color, int[][]... rotations) {
        this.color = color;
        this.rotations = rotations;
    }

    public Color color() { return color; }
    int rotationCount() { return rotations.length; }
    public int[][] cellsAt(int rotation) { return rotations[rotation]; }

    public int[][] serverCellsAt(int rotation) {
        int minHeight = 5;
        int minLength = 5;
        int maxHeight = 0;
        int maxLength = 0;
        int[][] shape = rotations[rotation];
        for (int i = 0; i < shape.length; i++) {
            minHeight = Math.min(minHeight, shape[i][0]);
            minLength = Math.min(minLength, shape[i][1]);
            maxHeight = Math.max(maxHeight, shape[i][0]+1);
            maxLength = Math.max(maxLength, shape[i][1]+1);
        }

        int[][] newShape = new int[maxHeight-minHeight][maxLength-minLength];
        for (int i = 0; i < shape.length; i++) {
            newShape[shape[i][0]-minHeight][shape[i][1]-minLength] = 1;
        }
        return newShape;
    }

    private static int[][] cells(int... coordinates) {
        if (coordinates.length != 8) throw new IllegalArgumentException("A tetromino requires four cells");
        int[][] cells = new int[4][2];
        for (int index = 0; index < cells.length; index++) {
            cells[index][0] = coordinates[index * 2];
            cells[index][1] = coordinates[index * 2 + 1];
        }
        return cells;
    }

    public static int colorToInt(Color color) {
        for (TetrominoShape shape : TetrominoShape.values()) {
            if (shape.color == color) { return shape.ordinal(); }
        }
        return -1;
    }
}
