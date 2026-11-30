package tetris.view;

/** Immutable, validated dimensions requested by an application screen. */
public record ScreenDimensions(double width, double height) {
    public ScreenDimensions {
        if (!Double.isFinite(width) || !Double.isFinite(height)
                || width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive and finite");
        }
    }
}
