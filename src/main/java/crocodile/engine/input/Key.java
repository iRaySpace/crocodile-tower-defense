package crocodile.engine.input;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_1;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_2;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_3;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_4;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_5;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_F;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_P;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_S;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_U;

/// A key by name. Keys that are not listed here are ignored.
public enum Key {

    ONE(GLFW_KEY_1),
    TWO(GLFW_KEY_2),
    THREE(GLFW_KEY_3),
    FOUR(GLFW_KEY_4),
    FIVE(GLFW_KEY_5),
    F(GLFW_KEY_F),
    P(GLFW_KEY_P),
    S(GLFW_KEY_S),
    U(GLFW_KEY_U),
    SPACE(GLFW_KEY_SPACE),
    ENTER(GLFW_KEY_ENTER),
    ESCAPE(GLFW_KEY_ESCAPE);

    private final int code;

    Key(int code) {
        this.code = code;
    }

    /// The key with this GLFW code, or null if it has no name here.
    static Key of(int code) {
        for (Key key : values()) {
            if (key.code == code) {
                return key;
            }
        }
        return null;
    }

}
