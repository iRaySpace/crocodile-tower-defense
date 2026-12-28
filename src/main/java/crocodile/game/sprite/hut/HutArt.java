package crocodile.game.sprite.hut;

import static java.lang.Math.PI;
import static java.lang.Math.cos;
import static java.lang.Math.sin;

import java.util.Random;

import crocodile.engine.graphics.Renderer;

/// Paints the hut, the mother in it and the baby. Everything is centred on the
/// origin; the hut is measured in tiles.
public final class HutArt {

    public static final int HEART = 0xFFF0566B;
    private static final int OUTLINE = 0xFF3E2A18;
    private static final int SKIN = 0xFFDDA77B;
    private static final int HAIR = 0xFF3A241A;
    private static final int POSTS = 10;

    private HutArt() {
    }

    /// The hut from above, with its roof open. The fence around it has one post for
    /// every heart that is left.
    public static void paint(Renderer renderer, int hearts, double time) {
        renderer.path().ellipse(0.05, 0.09, 0.78, 0.76).fill(0x40201408);
        renderer.path().circle(0, 0, 0.74).fillRadial(0, 0, 0.4, 0.74, 0xFFD9B87E, 0xFFBF9A5F);
        paintFence(renderer, hearts);
        renderer.path().circle(0, 0, 0.5).fill(0xFFA87B3E).stroke(OUTLINE, 0.02);
        Random random = new Random(5);
        for (int colour : new int[] { 0xFFE2BE6C, 0xFFC99B4B, 0xFFF1D58C }) { // The thatch of the roof.
            renderer.path();
            for (int i = 0; i < 26; i++) {
                double angle = (i + random.nextDouble()) * 2 * PI / 26;
                renderer.line(0.39 * cos(angle), 0.39 * sin(angle), 0.53 * cos(angle + 0.05), 0.53 * sin(angle + 0.05));
            }
            renderer.stroke(colour, 0.03);
        }
        renderer.path().circle(0, 0, 0.375).fillRadial(0, 0, 0.1, 0.375, 0xFFB98A5A, 0xFF8A5F38).stroke(OUTLINE, 0.022);
        paintMother(renderer, time);
    }

    private static void paintFence(Renderer renderer, int hearts) {
        renderer.path().circle(0, 0, 0.65).stroke(0x803E2A18, 0.03);
        for (int i = 0; i < POSTS; i++) {
            double angle = PI + (i + 0.5) * 2 * PI / POSTS; // The trail comes in between the first post and the last.
            double x = 0.65 * cos(angle);
            double y = 0.65 * sin(angle);
            if (i < hearts) {
                renderer.path().circle(x, y, 0.072).fill(0xFF9A6D3F).stroke(OUTLINE, 0.02);
                renderer.path().circle(x, y, 0.032).fill(0xFFDDB27A);
            } else {
                renderer.path().circle(x, y, 0.035).fill(0xFF6E4A28);
            }
        }
    }

    /// The mother in bed, with her hands on her belly and a small heart beating
    /// inside it.
    private static void paintMother(Renderer renderer, double time) {
        renderer.path().box(-0.17, -0.31, 0.34, 0.62, 0.05).fill(0xFFF6EFE0).stroke(OUTLINE, 0.018);
        renderer.path().box(-0.12, -0.29, 0.24, 0.13, 0.05).fill(0xFFFFFFFF).stroke(0xFFC9BCA6, 0.012);
        renderer.path().ellipse(0, -0.18, 0.095, 0.105).ellipse(-0.06, -0.12, 0.04, 0.07)
                .ellipse(0.06, -0.12, 0.04, 0.07).fill(HAIR);
        renderer.path().circle(0, -0.185, 0.066).fill(SKIN);
        renderer.path().moveTo(-0.045, -0.19).curveTo(-0.03, -0.175, -0.015, -0.19).moveTo(0.015, -0.19)
                .curveTo(0.03, -0.175, 0.045, -0.19).moveTo(-0.02, -0.155).curveTo(0, -0.138, 0.02, -0.155)
                .stroke(0xFF5E3524, 0.011);
        renderer.path().box(-0.16, -0.09, 0.32, 0.39, 0.06).fill(0xFF6FB7C9).stroke(0xFF2F6676, 0.016);
        renderer.path().ellipse(0, 0.05, 0.125, 0.12).fillRadial(-0.03, 0.01, 0.01, 0.14, 0xFFC4E9F1, 0xFF6FB7C9)
                .stroke(0xFF2F6676, 0.014);
        renderer.path().ellipse(-0.115, 0.02, 0.035, 0.028).ellipse(0.115, 0.02, 0.035, 0.028).fill(SKIN);
        double beat = 1 + 0.16 * Math.max(0, sin(time * 5.5));
        paintHeart(renderer, 0, 0.05, 0.05 * beat, HEART);
    }

    /// A heart around (x, y); `size` is about half its height.
    public static void paintHeart(Renderer renderer, double x, double y, double size, int colour) {
        renderer.path().circle(x - size * 0.52, y - size * 0.35, size * 0.6)
                .circle(x + size * 0.52, y - size * 0.35, size * 0.6).moveTo(x - size * 1.06, y - size * 0.08)
                .lineTo(x, y + size * 1.05).lineTo(x + size * 1.06, y - size * 0.08).lineTo(x, y - size * 0.5).closed()
                .fill(colour);
    }

    /// The newborn baby, wrapped in a blanket and rocked to sleep. About two
    /// units wide.
    public static void paintBaby(Renderer renderer, double time) {
        renderer.at(0, 0, 0.06 * sin(time * 1.6), 1, () -> {
            renderer.path().moveTo(-0.95, 0.35).curveTo(-0.9, -0.3, -0.2, -0.42).curveTo(0.6, -0.5, 0.95, 0.05)
                    .curveTo(1.1, 0.4, 0.75, 0.52).curveTo(0, 0.75, -0.95, 0.35).closed()
                    .fillRadial(0.1, -0.05, 0.1, 1.05, 0xFFFFF3C2, 0xFFF3C75E).stroke(OUTLINE, 0.045);
            renderer.path().moveTo(-0.88, 0.2).curveTo(-0.2, 0.5, 0.35, 0.5).moveTo(-0.62, -0.1)
                    .curveTo(-0.1, 0.2, 0.28, 0.35).stroke(0xFFD9A443, 0.035);
            renderer.path().circle(0.45, -0.02, 0.42).fill(0xFFFFF8DC).stroke(OUTLINE, 0.04); // The hood.
            renderer.path().circle(0.47, 0, 0.32).fill(SKIN).stroke(0xFF9C6A45, 0.02);
            renderer.path().moveTo(0.4, -0.3).curveTo(0.44, -0.42, 0.54, -0.33).curveTo(0.5, -0.24, 0.42, -0.24)
                    .stroke(HAIR, 0.035);
            renderer.path().ellipse(0.3, 0.09, 0.055, 0.04).ellipse(0.64, 0.09, 0.055, 0.04).fill(0x90F0808A);
            renderer.path().moveTo(0.27, 0).curveTo(0.33, 0.06, 0.39, 0).moveTo(0.55, 0).curveTo(0.61, 0.06, 0.67, 0)
                    .stroke(0xFF4A2C1E, 0.028);
            renderer.path().moveTo(0.4, 0.14).curveTo(0.47, 0.22, 0.54, 0.14).stroke(0xFFB0505A, 0.028);
        });
    }
}
