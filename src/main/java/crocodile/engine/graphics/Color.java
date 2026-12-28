package crocodile.engine.graphics;

public final class Color {

    public static float getRed(int argb) {
        return (argb >> 16 & 0xFF) / 255f;
    }

    public static float getGreen(int argb) {
        return (argb >> 8 & 0xFF) / 255f;
    }

    public static float getBlue(int argb) {
        return (argb & 0xFF) / 255f;
    }

}
