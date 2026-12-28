package crocodile.engine.window;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class WindowFitTest {
    private static final WindowConfig CONFIG = new WindowConfig("Test", 1280, 704);

    @Test
    void sceneFillsAWindowOfTheSameShape() {
        assertEquals(new WindowFit(1, 0, 0), WindowFit.into(CONFIG, CONFIG.width(), CONFIG.height()));
        assertEquals(new WindowFit(0.5, 0, 0), WindowFit.into(CONFIG, CONFIG.width() / 2.0, CONFIG.height() / 2.0));
    }

    @Test
    void sceneIsCentredInAWindowOfAnotherShape() {
        assertEquals(new WindowFit(1, 300, 0), WindowFit.into(CONFIG, CONFIG.width() + 600, CONFIG.height()));
        assertEquals(new WindowFit(1, 0, 200), WindowFit.into(CONFIG, CONFIG.width(), CONFIG.height() + 400));
    }
}
