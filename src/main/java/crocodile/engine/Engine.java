package crocodile.engine;

import static org.lwjgl.glfw.GLFW.GLFW_CONTEXT_VERSION_MAJOR;
import static org.lwjgl.glfw.GLFW.GLFW_CONTEXT_VERSION_MINOR;
import static org.lwjgl.glfw.GLFW.GLFW_DONT_CARE;
import static org.lwjgl.glfw.GLFW.GLFW_OPENGL_CORE_PROFILE;
import static org.lwjgl.glfw.GLFW.GLFW_OPENGL_FORWARD_COMPAT;
import static org.lwjgl.glfw.GLFW.GLFW_OPENGL_PROFILE;
import static org.lwjgl.glfw.GLFW.GLFW_SCALE_TO_MONITOR;
import static org.lwjgl.glfw.GLFW.GLFW_TRUE;
import static org.lwjgl.glfw.GLFW.glfwCreateWindow;
import static org.lwjgl.glfw.GLFW.glfwDestroyWindow;
import static org.lwjgl.glfw.GLFW.glfwGetFramebufferSize;
import static org.lwjgl.glfw.GLFW.glfwGetTime;
import static org.lwjgl.glfw.GLFW.glfwGetWindowSize;
import static org.lwjgl.glfw.GLFW.glfwInit;
import static org.lwjgl.glfw.GLFW.glfwMakeContextCurrent;
import static org.lwjgl.glfw.GLFW.glfwPollEvents;
import static org.lwjgl.glfw.GLFW.glfwSetErrorCallback;
import static org.lwjgl.glfw.GLFW.glfwSetWindowSizeLimits;
import static org.lwjgl.glfw.GLFW.glfwSwapBuffers;
import static org.lwjgl.glfw.GLFW.glfwSwapInterval;
import static org.lwjgl.glfw.GLFW.glfwTerminate;
import static org.lwjgl.glfw.GLFW.glfwWindowHint;
import static org.lwjgl.glfw.GLFW.glfwWindowShouldClose;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Objects;

import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.system.MemoryUtil;

import crocodile.engine.graphics.Color;
import crocodile.engine.graphics.Font;
import crocodile.engine.graphics.Renderer;
import crocodile.engine.input.Input;
import crocodile.engine.input.Keyboard;
import crocodile.engine.input.Mouse;
import crocodile.engine.scene.Scene;
import crocodile.engine.window.WindowConfig;
import crocodile.engine.window.WindowFit;

public final class Engine implements AutoCloseable {

    /// Longest step the game takes at once, so that a stall does not make
    /// everything jump.
    private static final double MAX_STEP = 1 / 20.0;

    private final WindowConfig config;
    private final Scene scene;
    private final Keyboard keyboard;
    private final Mouse mouse;
    private final Renderer renderer;

    // NanoVG reads glyphs from these until close(), so they must not be collected.
    private final HashMap<Font, ByteBuffer> fonts;

    private long window;

    public Engine(WindowConfig config, Scene scene) {
        this.config = config;
        this.scene = scene;
        this.keyboard = new Keyboard();
        this.mouse = new Mouse();
        this.renderer = new Renderer();
        this.fonts = new HashMap<>();
    }

    public void init() {
        GLFWErrorCallback.createPrint(System.err).set();

        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        setWindowHints();
        this.window = glfwCreateWindow(config.width(), config.height(), config.title(), MemoryUtil.NULL,
                MemoryUtil.NULL);
        if (this.window == 0) {
            throw new IllegalStateException("Could not open a window with OpenGL 3.3");
        }

        glfwSetWindowSizeLimits(this.window, config.width() / 2, config.height() / 2, GLFW_DONT_CARE, GLFW_DONT_CARE);
        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);

        GL.createCapabilities();

        this.keyboard.init(this.window);
        this.mouse.init(this.window);
        this.renderer.init(this.fonts);
    }

    public void run() {
        double beginTime = glfwGetTime();
        double endTime;
        double deltaTime = 0;

        while (!glfwWindowShouldClose(this.window)) {
            glfwPollEvents();

            this.render(deltaTime);

            glfwSwapBuffers(this.window);

            endTime = glfwGetTime();
            deltaTime = Math.min(endTime - beginTime, MAX_STEP);
            beginTime = endTime;
        }
    }

    /// Reads a font from the classpath. Call it before `init()`.
    public void readFont(Font font) {
        String name = font.name();
        try (InputStream in = Objects.requireNonNull(Renderer.class.getResourceAsStream(name), name)) {
            byte[] bytes = in.readAllBytes();
            ByteBuffer buffer = BufferUtils.createByteBuffer(bytes.length).put(0, bytes);
            this.fonts.putIfAbsent(font, buffer);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    @Override
    public void close() {
        this.renderer.close();

        if (this.window != 0) {
            Callbacks.glfwFreeCallbacks(window);
            glfwDestroyWindow(window);
        }
        glfwTerminate();

        GLFWErrorCallback errors = glfwSetErrorCallback(null);
        if (errors != null) {
            errors.free();
        }
    }

    private void setWindowHints() {
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
        glfwWindowHint(GLFW_SCALE_TO_MONITOR, GLFW_TRUE);
    }

    /// Hands the collected input to the scene and paints it.
    private void render(double deltaTime) {
        int[] width = new int[1];
        int[] height = new int[1];
        int[] pixelWidth = new int[1];
        int[] pixelHeight = new int[1];
        glfwGetWindowSize(this.window, width, height);
        glfwGetFramebufferSize(this.window, pixelWidth, pixelHeight);
        if (width[0] == 0 || height[0] == 0) {
            return; // Minimized
        }

        WindowFit fit = WindowFit.into(this.config, width[0], height[0]);
        Input input = new Input((this.mouse.x() - fit.left()) / fit.scale(), (this.mouse.y() - fit.top()) / fit.scale(),
                this.mouse.click(), this.mouse.rightClick(), this.keyboard.keys());
        this.mouse.clear();
        this.keyboard.clear();

        GL11C.glViewport(0, 0, pixelWidth[0], pixelHeight[0]);

        int backgroundArgb = this.scene.getBackgroundArgb();
        GL11C.glClearColor(Color.getRed(backgroundArgb), Color.getGreen(backgroundArgb), Color.getBlue(backgroundArgb),
                1);
        GL11C.glClear(GL11C.GL_COLOR_BUFFER_BIT | GL11C.GL_STENCIL_BUFFER_BIT);

        this.renderer.begin(width[0], height[0], (double) pixelWidth[0] / width[0]);
        this.renderer.at(fit.left(), fit.top(), 0, fit.scale(),
                () -> this.scene.render(this.renderer, input, deltaTime));
        this.renderer.end();
    }
}
