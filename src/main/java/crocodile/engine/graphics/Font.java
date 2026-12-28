package crocodile.engine.graphics;

/// A font file, by its path on the classpath. The path can have at most 63
/// characters, because NanoVG finds the font by it.
public record Font(String name) {
}
