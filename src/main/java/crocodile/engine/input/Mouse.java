package crocodile.engine.input;

import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT;
import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.glfwGetCursorPos;
import static org.lwjgl.glfw.GLFW.glfwSetCursorPosCallback;
import static org.lwjgl.glfw.GLFW.glfwSetMouseButtonCallback;

public final class Mouse {

    private long window;

    private double mouseX;
    private double mouseY;

    private double clickX;
    private double clickY;

    private boolean click;
    private boolean rightClick;

    public void init(long window) {
        this.window = window;
        readPosition();

        glfwSetCursorPosCallback(window, (_, x, y) -> {
            mouseX = x;
            mouseY = y;
        });
        glfwSetMouseButtonCallback(window, (_, button, action, _) -> {
            if (action == GLFW_PRESS) {
                click |= button == GLFW_MOUSE_BUTTON_LEFT;
                rightClick |= button == GLFW_MOUSE_BUTTON_RIGHT;
                clickX = mouseX;
                clickY = mouseY;
            }
        });
    }

    /// In window units, like `y()`. A click counts where it was made, even if the mouse has moved on since.
    public double x() {
        return this.click || this.rightClick ? this.clickX : this.mouseX;
    }

    public double y() {
        return this.click || this.rightClick ? this.clickY : this.mouseY;
    }

    public boolean click() {
        return this.click;
    }

    public boolean rightClick() {
        return this.rightClick;
    }

    /// Forgets the clicks and asks where the mouse is now.
    public void clear() {
        this.click = false;
        this.rightClick = false;
        readPosition();
    }

    /// GLFW reports a click at any time, but a move only while the window is
    /// active. Without this, the first click could land in the wrong place.
    private void readPosition() {
        double[] x = new double[1];
        double[] y = new double[1];
        glfwGetCursorPos(this.window, x, y);
        this.mouseX = x[0];
        this.mouseY = y[0];
    }

}
