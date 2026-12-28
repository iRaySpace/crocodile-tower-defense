package crocodile.engine.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT;
import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.GLFW_RELEASE;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class MouseTest {
    private final FakeWindow window = new FakeWindow();
    private final Mouse mouse = new Mouse();

    @AfterEach
    void closeWindow() {
        window.close();
    }

    @Test
    void theFirstClickCountsEvenIfTheMouseNeverMoved() {
        window.moveMouseSilently(300, 200);
        mouse.init(window.handle);

        window.sendButton(GLFW_MOUSE_BUTTON_LEFT, GLFW_PRESS);

        assertTrue(mouse.click());
        assertMouseIsAt(300, 200);
    }

    @Test
    void aMoveWithoutAnEventCountsFromTheNextFrame() {
        mouse.init(window.handle);
        window.moveMouseSilently(300, 200);

        mouse.clear();

        assertMouseIsAt(300, 200);
    }

    @Test
    void aClickStaysWhereItWasMadeUntilTheNextFrame() {
        mouse.init(window.handle);
        window.moveMouse(300, 200);
        window.sendButton(GLFW_MOUSE_BUTTON_LEFT, GLFW_PRESS);
        window.moveMouse(500, 400);

        assertTrue(mouse.click());
        assertFalse(mouse.rightClick());
        assertMouseIsAt(300, 200);

        mouse.clear();
        assertFalse(mouse.click());
        assertMouseIsAt(500, 400);
    }

    @Test
    void onlyPressingAButtonIsAClick() {
        mouse.init(window.handle);
        window.sendButton(GLFW_MOUSE_BUTTON_RIGHT, GLFW_PRESS);
        assertTrue(mouse.rightClick());
        assertFalse(mouse.click());

        mouse.clear();
        window.sendButton(GLFW_MOUSE_BUTTON_RIGHT, GLFW_RELEASE);
        assertFalse(mouse.rightClick());
    }

    private void assertMouseIsAt(double x, double y) {
        assertEquals(x, mouse.x());
        assertEquals(y, mouse.y());
    }
}
