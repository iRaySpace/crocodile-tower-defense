package crocodile.engine.window;

/// The size is the scene's own. The window opens at that size, and the scene
/// is scaled to fit when it is resized.
public final record WindowConfig(String title, int width, int height) {
}
