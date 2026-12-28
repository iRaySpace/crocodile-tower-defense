package crocodile.engine.graphics;

/// Draws one effect, usually written as a lambda. `t` goes from 0 when the
/// effect starts to 1 when it ends.
public interface Painter {
    void paint(Renderer renderer, double t);
}
