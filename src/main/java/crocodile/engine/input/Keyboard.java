package crocodile.engine.input;

import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.glfwSetKeyCallback;

import java.util.List;
import java.util.ArrayList;

public final class Keyboard {

    private final List<Key> keys;

    public Keyboard() {
        this.keys = new ArrayList<>();
    }

    public void init(long window) {
        glfwSetKeyCallback(window, (_, code, _, action, _) -> {
            Key key = Key.of(code);
            if (action == GLFW_PRESS && key != null) {
                this.keys.add(key);
            }
        });
    }

    /// The keys pressed since the last `clear()`, in order.
    public List<Key> keys() {
        return List.copyOf(this.keys);
    }

    public void clear() {
        this.keys.clear();
    }

}
