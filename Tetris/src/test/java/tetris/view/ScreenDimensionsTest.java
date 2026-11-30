package tetris.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScreenDimensionsTest {
    @Test
    void acceptsPositiveFiniteDimensions() {
        ScreenDimensions dimensions = new ScreenDimensions(900, 700);

        assertEquals(900, dimensions.width());
        assertEquals(700, dimensions.height());
    }

    @Test
    void rejectsInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new ScreenDimensions(0, 600));
        assertThrows(IllegalArgumentException.class, () -> new ScreenDimensions(-1, 600));
        assertThrows(IllegalArgumentException.class, () -> new ScreenDimensions(600, Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> new ScreenDimensions(Double.POSITIVE_INFINITY, 600));
    }

    @Test
    void twoPlayerScreenIsWiderThanTheNormalScreen() {
        ScreenDimensions dimensions = TwoPlayerGameScreen.dimensionsFor(20, 10);

        assertTrue(dimensions.width() > AppConstants.SCREEN_WIDTH);
        assertTrue(dimensions.height() >= AppConstants.SCREEN_HEIGHT);
    }

    @Test
    void largerBoardsRequestLargerWindows() {
        ScreenDimensions normalBoard = TwoPlayerGameScreen.dimensionsFor(20, 10);
        ScreenDimensions largeBoard = TwoPlayerGameScreen.dimensionsFor(30, 15);

        assertTrue(largeBoard.width() > normalBoard.width());
        assertTrue(largeBoard.height() > normalBoard.height());
    }

    @Test
    void rejectsInvalidBoardDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> TwoPlayerGameScreen.dimensionsFor(0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> TwoPlayerGameScreen.dimensionsFor(20, 0));
    }

    @Test
    void largestBoardFitsWithinA768PixelDisplayAndKeepsFooterVisible() {
        TwoPlayerGameScreen.ResponsiveLayout layout =
                TwoPlayerGameScreen.layoutFor(30, 15, 1342, 720);

        assertTrue(layout.dimensions().height() <= 720);
        assertTrue(layout.dimensions().width() <= 1342);
        assertEquals(17, layout.cellSize());
        assertTrue(30 * layout.cellSize() + 210 <= layout.dimensions().height());
    }

    @Test
    void normalBoardRetainsTheMaximumCellSizeWhenSpaceIsAvailable() {
        TwoPlayerGameScreen.ResponsiveLayout layout =
                TwoPlayerGameScreen.layoutFor(20, 10, 1342, 720);

        assertEquals(20, layout.cellSize());
    }

    @Test
    void rejectsInvalidAvailableDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> TwoPlayerGameScreen.layoutFor(30, 15, 0, 720));
        assertThrows(IllegalArgumentException.class,
                () -> TwoPlayerGameScreen.layoutFor(30, 15, 1342, Double.NaN));
    }

    @Test
    void largestSinglePlayerBoardKeepsItsFooterInsideA768PixelDisplay() {
        GameScreen.ResponsiveLayout layout = GameScreen.layoutFor(30, 15, 1342, 720);

        assertTrue(layout.dimensions().height() <= 720);
        assertTrue(layout.dimensions().width() <= 1342);
        assertEquals(17, layout.cellSize());
        assertTrue(30 * layout.cellSize() + 200 <= layout.dimensions().height());
    }

    @Test
    void normalSinglePlayerBoardRetainsItsMaximumCellSize() {
        GameScreen.ResponsiveLayout layout = GameScreen.layoutFor(20, 10, 1342, 720);

        assertEquals(24, layout.cellSize());
    }
}
