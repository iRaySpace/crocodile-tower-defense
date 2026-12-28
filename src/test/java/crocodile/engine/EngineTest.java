package crocodile.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import crocodile.engine.graphics.Font;
import crocodile.engine.window.WindowConfig;
import org.junit.jupiter.api.Test;

class EngineTest {
    @Test
    void aMissingFontIsNamedAndTheEngineStillCloses() {
        try (Engine engine = new Engine(new WindowConfig("Test", 1280, 704), null)) {
            Font missing = new Font("/fonts/missing.ttf");
            Exception error = assertThrows(RuntimeException.class, () -> engine.readFont(missing));
            assertEquals(missing.name(), error.getMessage());
        }
    }
}
