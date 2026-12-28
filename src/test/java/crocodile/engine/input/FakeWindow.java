package crocodile.engine.input;

import static org.lwjgl.glfw.GLFW.GLFW_CLIENT_API;
import static org.lwjgl.glfw.GLFW.GLFW_NO_API;
import static org.lwjgl.glfw.GLFW.GLFW_PLATFORM;
import static org.lwjgl.glfw.GLFW.GLFW_PLATFORM_NULL;
import static org.lwjgl.glfw.GLFW.glfwCreateWindow;
import static org.lwjgl.glfw.GLFW.glfwDestroyWindow;
import static org.lwjgl.glfw.GLFW.glfwInit;
import static org.lwjgl.glfw.GLFW.glfwInitHint;
import static org.lwjgl.glfw.GLFW.glfwSetCursorPos;
import static org.lwjgl.glfw.GLFW.glfwSetCursorPosCallback;
import static org.lwjgl.glfw.GLFW.glfwSetKeyCallback;
import static org.lwjgl.glfw.GLFW.glfwSetMouseButtonCallback;
import static org.lwjgl.glfw.GLFW.glfwTerminate;
import static org.lwjgl.glfw.GLFW.glfwWindowHint;

import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFWCursorPosCallback;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.system.Configuration;
import org.lwjgl.system.MemoryUtil;

/// A window that never appears, so the tests need no screen. They send the
/// events that GLFW would send.
final class FakeWindow implements AutoCloseable {
    final long handle;

    FakeWindow() {
        Configuration.GLFW_CHECK_THREAD0.set(false); // Only a real window on a Mac needs the first thread.
        glfwInitHint(GLFW_PLATFORM, GLFW_PLATFORM_NULL);
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }
        glfwWindowHint(GLFW_CLIENT_API, GLFW_NO_API);
        handle = glfwCreateWindow(1280, 704, "Test", MemoryUtil.NULL, MemoryUtil.NULL);
    }

    void moveMouse(double x, double y) {
        moveMouseSilently(x, y);
        GLFWCursorPosCallback callback = glfwSetCursorPosCallback(handle, null);
        glfwSetCursorPosCallback(handle, callback);
        callback.invoke(handle, x, y);
    }

    /// Moves the mouse without an event, as on a Mac while another window is active.
    void moveMouseSilently(double x, double y) {
        glfwSetCursorPos(handle, x, y);
    }

    void sendButton(int button, int action) {
        GLFWMouseButtonCallback callback = glfwSetMouseButtonCallback(handle, null);
        glfwSetMouseButtonCallback(handle, callback);
        callback.invoke(handle, button, action, 0);
    }

    void sendKey(int key, int action) {
        GLFWKeyCallback callback = glfwSetKeyCallback(handle, null);
        glfwSetKeyCallback(handle, callback);
        callback.invoke(handle, key, 0, action, 0);
    }

    @Override
    public void close() {
        Callbacks.glfwFreeCallbacks(handle);
        glfwDestroyWindow(handle);
        glfwTerminate();
    }
}
