package crocodile.game.sprite.tower;

import static java.lang.Math.PI;
import static java.lang.Math.cos;
import static java.lang.Math.sin;

import crocodile.engine.graphics.Renderer;

/// Paints the towers from above, each with a person on top. Centred on the
/// origin and measured in tiles.
public final class TowerArt {

    private static final int OUTLINE = 0xFF3E2A18;
    private static final int WOOD = 0xFF9A6D3F;
    private static final int ROPE = 0xFFEFE0B8;
    private static final int STEEL = 0xFFD5DCE4;

    private TowerArt() {
    }

    /// @param heading the direction the person faces
    /// @param swing   how far the person is into an attack: 0 at its start and end,
    ///                1 halfway
    /// @param ready   how ready the next attack is, from 0 to 1
    public static void paint(Renderer renderer, TowerType type, int level, double heading, double swing, double ready,
            double time) {
        paintPlatform(renderer, colourOf(type), level, time);
        renderer.at(0, 0, heading, 1, () -> {
            switch (type) {
            case SPEAR -> paintSpear(renderer, swing);
            case ARCHER -> paintArcher(renderer, ready);
            case NET -> paintNet(renderer, swing, ready);
            case HARPOON -> paintHarpoon(renderer, swing, ready);
            case FIRE -> paintFire(renderer, swing, time);
            }
        });
    }

    /// The colour of the clothes and the flags.
    private static int colourOf(TowerType type) {
        return switch (type) {
        case SPEAR -> 0xFFD9534F;
        case ARCHER -> 0xFF4FA35A;
        case NET -> 0xFF4A90D9;
        case HARPOON -> 0xFF8E6BC4;
        case FIRE -> 0xFFF08A3C;
        };
    }

    // --- Platform ---

    /// What is below the platform: a shadow, and in the water the poles that
    /// carry it.
    public static void paintFooting(Renderer renderer, boolean onStilts, double time) {
        if (!onStilts) {
            renderer.path().box(-0.42, -0.36, 0.94, 0.94, 0.1).fill(0x48201408);
            return;
        }
        renderer.path().box(-0.36, -0.26, 0.9, 0.9, 0.12).fill(0x58103A40);
        renderer.path();
        for (int side = -1; side <= 1; side += 2) {
            renderer.line(side * 0.36, -0.36, side * 0.5, -0.49).line(side * 0.36, 0.36, side * 0.5, 0.55);
        }
        renderer.stroke(OUTLINE, 0.11).stroke(WOOD, 0.065);
        double grown = time * 0.5 % 1;
        double width = 0.07 + 0.1 * grown;
        double height = 0.05 + 0.07 * grown;
        renderer.path();
        for (int side = -1; side <= 1; side += 2) {
            renderer.ellipse(side * 0.5, -0.49, width, height).ellipse(side * 0.5, 0.55, width, height);
        }
        renderer.stroke(Renderer.fade(0xB0FFFFFF, 1 - grown), 0.02);
    }

    /// Planks inside a frame of logs. The posts turn from wood to silver to gold,
    /// and each new level adds a flag.
    private static void paintPlatform(Renderer renderer, int colour, int level, double time) {
        renderer.path().box(-0.4, -0.4, 0.8, 0.8, 0.04).fill(0xFFC9995F);
        renderer.path();
        for (int i = 1; i < 6; i++) {
            renderer.line(-0.4 + i * 0.8 / 6, -0.38, -0.4 + i * 0.8 / 6, 0.38);
        }
        renderer.stroke(0xFF9C7140, 0.016);
        renderer.path().box(-0.46, -0.43, 0.92, 0.1, 0.05).box(-0.46, 0.33, 0.92, 0.1, 0.05).fill(WOOD).stroke(OUTLINE,
                0.02);
        renderer.path().box(-0.43, -0.46, 0.1, 0.92, 0.05).box(0.33, -0.46, 0.1, 0.92, 0.05).fill(WOOD).stroke(OUTLINE,
                0.02);
        int posts = level == 1 ? 0xFFC9995F : level == 2 ? 0xFFE9EEF2 : 0xFFFFD447;
        renderer.path().circle(-0.38, -0.38, 0.06).circle(0.38, -0.38, 0.06).circle(-0.38, 0.38, 0.06)
                .circle(0.38, 0.38, 0.06).fill(posts).stroke(OUTLINE, 0.02);
        for (int flag = 1; flag < level; flag++) {
            double x = flag == 1 ? -0.38 : 0.38;
            double wave = 0.03 * sin(time * 5 + flag);
            renderer.path().moveTo(x, -0.38).curveTo(x + 0.1, -0.5 + wave, x + 0.2, -0.46 + wave)
                    .lineTo(x + 0.17, -0.36 + wave).curveTo(x + 0.1, -0.38 + wave, x, -0.3).closed().fill(colour)
                    .stroke(OUTLINE, 0.016);
        }
    }

    // --- People ---

    /// Shoulders, arms and head at (x, 0), looking right. The hands are where the
    /// weapon is held.
    private static void paintPerson(Renderer renderer, double x, int clothes, int skin, int hair, double leftX,
            double leftY, double rightX, double rightY) {
        renderer.path().ellipse(x - 0.03, 0, 0.09, 0.165).fill(clothes).stroke(OUTLINE, 0.02);
        renderer.path().moveTo(x, -0.12).curveTo(x + 0.06, -0.17, leftX, leftY).moveTo(x, 0.12)
                .curveTo(x + 0.06, 0.17, rightX, rightY).stroke(OUTLINE, 0.095).stroke(clothes, 0.062);
        renderer.path().circle(leftX, leftY, 0.036).circle(rightX, rightY, 0.036).fill(skin).stroke(OUTLINE, 0.014);
        renderer.path().circle(x + 0.01, 0, 0.1).fill(hair).stroke(OUTLINE, 0.02);
        renderer.path().ellipse(x + 0.065, 0, 0.04, 0.062).fill(skin);
    }

    /// A villager with a straw hat, thrusting a long spear.
    private static void paintSpear(Renderer renderer, double swing) {
        double reach = 0.34 * swing;
        renderer.path().line(-0.24 + reach, 0.13, 0.44 + reach, 0.13).stroke(OUTLINE, 0.05).stroke(0xFFB98A52, 0.026);
        renderer.path().moveTo(0.42 + reach, 0.085).lineTo(0.6 + reach, 0.13).lineTo(0.42 + reach, 0.175).closed()
                .fill(STEEL).stroke(OUTLINE, 0.016);
        paintPerson(renderer, 0, colourOf(TowerType.SPEAR), 0xFFC98E62, 0xFF2A1C14, 0.24 + reach * 0.6, 0.1,
                0.04 + reach, 0.13);
        renderer.path().circle(0, 0, 0.165).fillRadial(-0.02, -0.03, 0.01, 0.17, 0xFFFBE9A9, 0xFFDDB964).stroke(OUTLINE,
                0.018);
        renderer.path();
        for (int i = 0; i < 10; i++) {
            renderer.line(0.03 * cos(i * PI / 5), 0.03 * sin(i * PI / 5), 0.15 * cos(i * PI / 5),
                    0.15 * sin(i * PI / 5));
        }
        renderer.stroke(0x90A07830, 0.012);
    }

    /// An archer in a hood, drawing the bow as the next arrow gets ready.
    private static void paintArcher(Renderer renderer, double ready) {
        double string = 0.17 - 0.17 * ready;
        renderer.path().moveTo(0.17, -0.27).lineTo(string, 0).lineTo(0.17, 0.27).stroke(0xFFF7F1DE, 0.012);
        renderer.path().moveTo(0.17, -0.27).curveTo(0.38, 0, 0.17, 0.27).stroke(OUTLINE, 0.055).stroke(0xFFB0713A,
                0.03);
        if (ready > 0.3) {
            paintArrow(renderer, string + 0.2);
        }
        paintPerson(renderer, -0.06, colourOf(TowerType.ARCHER), 0xFFF0C49A, 0xFF35703E, 0.26, -0.02, string, 0.02);
        renderer.path().moveTo(-0.1, -0.075).lineTo(-0.24, 0).lineTo(-0.1, 0.075).closed().fill(0xFF35703E)
                .stroke(OUTLINE, 0.016);
        renderer.path().circle(-0.05, 0, 0.085).fill(0xFF35703E);
        renderer.path().ellipse(0.005, 0, 0.04, 0.06).fill(0xFFF0C49A);
    }

    /// An arrow around (x, 0), also used in flight.
    public static void paintArrow(Renderer renderer, double x) {
        renderer.path().line(x - 0.18, 0, x + 0.12, 0).stroke(OUTLINE, 0.04).stroke(0xFFE3C28C, 0.02);
        renderer.path().moveTo(x + 0.1, -0.04).lineTo(x + 0.2, 0).lineTo(x + 0.1, 0.04).closed().fill(STEEL)
                .stroke(OUTLINE, 0.012);
        renderer.path();
        for (int side = -1; side <= 1; side += 2) { // The feathers at its end.
            renderer.line(x - 0.18, 0, x - 0.23, side * 0.04).line(x - 0.13, 0, x - 0.18, side * 0.04);
        }
        renderer.stroke(0xFFFDFBF2, 0.018);
    }

    /// A fisher with a headband, holding a net that is gathered up again after
    /// each throw.
    private static void paintNet(Renderer renderer, double swing, double ready) {
        double hands = 0.19 + 0.1 * swing;
        if (ready > 0.35) {
            renderer.at(0.27, 0, 0, ready, () -> paintMesh(renderer, 0.17, 1));
        }
        paintPerson(renderer, -0.05, colourOf(TowerType.NET), 0xFF8D5A3B, 0xFF1E1612, hands, -0.13, hands, 0.13);
        renderer.path().moveTo(-0.03, -0.1).curveTo(0.02, 0, -0.03, 0.1).stroke(0xFFFFFFFF, 0.032);
    }

    /// A round net around the origin, also used in flight and on the ground.
    public static void paintMesh(Renderer renderer, double radius, double alpha) {
        renderer.path().circle(0, 0, radius).circle(0, 0, radius * 0.66).circle(0, 0, radius * 0.33);
        for (int i = 0; i < 6; i++) {
            double x = radius * cos(i * PI / 6);
            double y = radius * sin(i * PI / 6);
            renderer.line(-x, -y, x, y);
        }
        renderer.stroke(Renderer.fade(OUTLINE, 0.55 * alpha), 0.034).stroke(Renderer.fade(ROPE, alpha), 0.018);
    }

    /// A harpooner behind a big crossbow on a stand.
    private static void paintHarpoon(Renderer renderer, double swing, double ready) {
        double recoil = -0.07 * swing;
        double string = 0.2 - 0.18 * ready;
        renderer.path().circle(0.06, 0, 0.14).fill(0xFF6F5A45).stroke(OUTLINE, 0.018);
        renderer.path().box(-0.14 + recoil, -0.055, 0.5, 0.11, 0.03).fill(WOOD).stroke(OUTLINE, 0.018);
        renderer.path().moveTo(0.2 + recoil, -0.31).lineTo(string + recoil, 0).lineTo(0.2 + recoil, 0.31)
                .stroke(0xFFF7F1DE, 0.014);
        renderer.path().moveTo(0.2 + recoil, -0.31).curveTo(0.42 + recoil, 0, 0.2 + recoil, 0.31).stroke(OUTLINE, 0.066)
                .stroke(0xFF7E8A98, 0.038);
        if (ready > 0.4) {
            renderer.at(string + 0.27, 0, 0, 1, () -> paintHarpoonShaft(renderer));
        }
        paintPerson(renderer, -0.24, colourOf(TowerType.HARPOON), 0xFFE2AE82, 0xFF6B2F1A, -0.09 + recoil, -0.075,
                -0.09 + recoil, 0.075);
    }

    /// A harpoon around the origin, also used in flight.
    public static void paintHarpoonShaft(Renderer renderer) {
        renderer.path().line(-0.26, 0, 0.2, 0).stroke(OUTLINE, 0.055).stroke(0xFFC7CED7, 0.03);
        renderer.path().moveTo(0.32, 0).lineTo(0.14, -0.075).lineTo(0.18, 0).lineTo(0.14, 0.075).closed().fill(STEEL)
                .stroke(OUTLINE, 0.016);
    }

    /// Someone feeding a fire in an iron bowl. The flames leap up with
    /// every attack.
    private static void paintFire(Renderer renderer, double swing, double time) {
        paintPerson(renderer, -0.21, colourOf(TowerType.FIRE), 0xFFA86F48, 0xFF2A1C14, -0.02, -0.17, -0.02, 0.17);
        renderer.path().circle(0.1, 0, 0.18).fill(0xFF3B3F47).stroke(0xFF1F2126, 0.024);
        renderer.path().circle(0.1, 0, 0.14).fillRadial(0.1, 0, 0.02, 0.14, 0xFFFFE27A, 0xFFD9481F);
        for (int i = 0; i < 6; i++) {
            double flicker = 0.75 + 0.25 * sin(time * 11 + i * 2.1) + 0.7 * swing;
            renderer.at(0.1, 0, i * PI / 3 + 0.3 * sin(time * 3 + i), flicker, () -> paintFlame(renderer, 0.17));
        }
    }

    /// A flame with its root at the origin, licking to the right. Also used for the
    /// burst of an attack.
    public static void paintFlame(Renderer renderer, double length) {
        paintTongue(renderer, length, 0.3, 0xE8F5742A);
        paintTongue(renderer, length * 0.62, 0.24, 0xF0FFD75A);
    }

    /// @param width half its width at the root, as a share of its length
    private static void paintTongue(Renderer renderer, double length, double width, int colour) {
        double y = length * width;
        renderer.path().moveTo(0, -y).curveTo(length * 0.7, -y * 1.2, length, 0).curveTo(length * 0.7, y * 1.2, 0, y)
                .closed().fill(colour);
    }
}
