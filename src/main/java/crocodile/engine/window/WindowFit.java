package crocodile.engine.window;

public final record WindowFit(double scale, double left, double top) {
    public static WindowFit into(WindowConfig config, double width, double height) {
        double scale = Math.min(width / config.width(), height / config.height());
        return new WindowFit(scale, (width - config.width() * scale) / 2, (height - config.height() * scale) / 2);
    }
}
