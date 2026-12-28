package crocodile.engine.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_S;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN;
import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.GLFW_RELEASE;
import static org.lwjgl.glfw.GLFW.GLFW_REPEAT;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class KeyboardTest {
    private final FakeWindow window = new FakeWindow();
    private final Keyboard keyboard = new Keyboard();

    KeyboardTest() {
        keyboard.init(window.handle);
    }

    @AfterEach
    void closeWindow() {
        window.close();
    }

    @Test
    void onlyPressesOfListedKeysCount() {
        window.sendKey(GLFW_KEY_S, GLFW_PRESS);
        window.sendKey(GLFW_KEY_S, GLFW_REPEAT);
        window.sendKey(GLFW_KEY_S, GLFW_RELEASE);
        window.sendKey(GLFW_KEY_UNKNOWN, GLFW_PRESS);
        window.sendKey(GLFW_KEY_ENTER, GLFW_PRESS);

        assertEquals(List.of(Key.S, Key.ENTER), keyboard.keys());
    }

    @Test
    void clearingKeepsTheKeysThatWereAlreadyHandedOut() {
        window.sendKey(GLFW_KEY_S, GLFW_PRESS);
        List<Key> keys = keyboard.keys();

        keyboard.clear(); // The engine does this before the scene sees the keys.

        assertEquals(List.of(Key.S), keys);
        assertTrue(keyboard.keys().isEmpty());
    }
}
