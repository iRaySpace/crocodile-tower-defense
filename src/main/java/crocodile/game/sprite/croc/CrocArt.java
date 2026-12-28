package crocodile.game.sprite.croc;

import static crocodile.engine.graphics.Renderer.fade;
import static java.lang.Math.sin;

import crocodile.engine.graphics.Renderer;
import crocodile.game.sprite.swamp.SwampArt;

/// Paints the crocodiles from above. They face right and are centred on the
/// origin, measured in tiles.
///
/// There can be dozens of them, and every separate shape that is filled costs
/// draw calls. So all teeth on one side are a single jagged shape, and small
/// details such as claws are short strokes.
public final class CrocArt {

    private static final int MOUTH = 0xFFC9505C;
    private static final int TEETH = 0xFFFFFBEF;
    private static final double HINGE = 0.1;

    /// What tells one kind of croc from another. All but the size is for a croc
    /// about one tile long, and the snout is measured from the hinge of the jaw.
    private record Look(double size, int light, int skin, int dark, double snoutLength, double snoutWidth,
            double girth) {
    }

    private static Look lookOf(CrocType type) {
        return switch (type) {
        case SNAPPER -> new Look(0.68, 0xFF86CF5E, 0xFF4F9E3F, 0xFF23552A, 0.36, 0.085, 1);
        case DASHER -> new Look(0.52, 0xFFFFC07A, 0xFFE5793A, 0xFF7C3412, 0.29, 0.085, 0.9);
        case IRONBACK -> new Look(0.76, 0xFFB4BFCE, 0xFF6C7A8C, 0xFF29323E, 0.32, 0.1, 1.15);
        case GHARIAL -> new Look(0.84, 0xFFD5DC9A, 0xFF98A45C, 0xFF4A5528, 0.47, 0.04, 0.88);
        case SALTIE -> new Look(1.4, 0xFFC7A06C, 0xFF8E6538, 0xFF4B3016, 0.32, 0.115, 1.2);
        };
    }

    private CrocArt() {
    }

    /// @param stride how far the legs are into their movement, in radians
    /// @param swimming whether it lies in the water, with its legs out of sight
    public static void paint(Renderer renderer, CrocType type, double stride, boolean swimming) {
        Look look = lookOf(type);
        renderer.at(0, 0, 0, look.size, () -> {
            double jaw = Math.max(0, sin(stride * 0.25));
            paintTail(renderer, look, sin(stride * 0.5));
            if (!swimming) {
                paintLegs(renderer, look, stride);
            }
            if (type == CrocType.IRONBACK) {
                paintSpikes(renderer, look);
            }
            renderer.path().ellipse(-0.08, 0, 0.23, 0.15 * look.girth)
                    .fillRadial(-0.08, -0.03, 0.02, 0.24, look.light, look.skin).stroke(look.dark, 0.022);
            if (type == CrocType.SALTIE) {
                renderer.path().ellipse(-0.17, 0.09, 0.06, 0.035).ellipse(0.02, -0.1, 0.05, 0.03)
                        .ellipse(-0.05, 0.11, 0.03, 0.02).fill(0xB04B3016);
            }
            if (swimming) {
                renderer.path().ellipse(-0.26, 0, 0.36, 0.19).fillRadial(-0.28, 0, 0.12, 0.34,
                        fade(SwampArt.DEEP_WATER, 0.75), fade(SwampArt.DEEP_WATER, 0));
            }
            paintRidges(renderer, look);
            paintHead(renderer, look, jaw);
            if (type == CrocType.GHARIAL) {
                renderer.at(HINGE, 0, -jaw * 0.5, 1,
                        () -> renderer.path().circle(look.snoutLength, 0, 0.05)
                                .fillRadial(look.snoutLength, -0.02, 0.01, 0.06, look.light, look.skin)
                                .stroke(look.dark, 0.018));
            }
        });
    }

    public static void paintShadow(Renderer renderer, CrocType type) {
        double size = lookOf(type).size;
        renderer.path().ellipse(-0.05 * size, 0, 0.5 * size, 0.2 * size).fill(0x48201408);
    }

    /// @param sway which way the tail swings, from -1 to 1
    private static void paintTail(Renderer renderer, Look look, double sway) {
        double base = 0.11 * look.girth;
        double tip = 0.09 * sway;
        double bend = -tip * 0.6;
        renderer.path().moveTo(-0.2, -base).curveTo(-0.42, bend - 0.07, -0.68, tip)
                .curveTo(-0.42, bend + 0.07, -0.2, base).closed().fill(look.skin).stroke(look.dark, 0.022);
        renderer.path();
        for (int i = 0; i < 4; i++) {
            double t = i / 5.0;
            double y = bend * 0.45 * (1 - t) + tip * t * t;
            renderer.line(-0.33 - 0.27 * t, y, -0.35 - 0.27 * t, y);
        }
        renderer.stroke(look.dark, 0.026);
    }

    /// Four legs. Each front foot steps together with the back foot on the
    /// other side.
    private static void paintLegs(Renderer renderer, Look look, double stride) {
        renderer.path();
        for (int side = -1; side <= 1; side += 2) {
            double step = side * 0.07 * sin(stride);
            renderer.moveTo(0.03, side * 0.1).curveTo(0.06 + step, side * 0.22, 0.13 + step, side * 0.23);
            renderer.moveTo(-0.2, side * 0.1).curveTo(-0.17 - step, side * 0.23, -0.25 - step, side * 0.25);
        }
        renderer.stroke(look.dark, 0.1).stroke(look.skin, 0.06);
        renderer.path();
        for (int side = -1; side <= 1; side += 2) {
            double step = side * 0.07 * sin(stride);
            for (int claw = -1; claw <= 1; claw++) {
                double frontY = side * 0.23 + claw * 0.031;
                double backY = side * 0.25 + claw * 0.031;
                renderer.line(0.165 + step, frontY, 0.19 + step, frontY).line(-0.285 - step, backY, -0.31 - step,
                        backY);
            }
        }
        renderer.stroke(TEETH, 0.02);
    }

    /// Bumps along the back.
    private static void paintRidges(Renderer renderer, Look look) {
        renderer.path();
        for (int i = 0; i < 5; i++) {
            for (int row = -1; row <= 1; row++) {
                double x = -0.24 + 0.072 * i - 0.02 * Math.abs(row);
                double y = row * 0.062 * look.girth;
                renderer.line(x - 0.008, y, x + 0.008, y);
            }
        }
        renderer.stroke(look.dark, 0.034);
    }

    private static void paintSpikes(Renderer renderer, Look look) {
        renderer.path();
        for (int side = -1; side <= 1; side += 2) {
            renderer.moveTo(-0.28, side * 0.09);
            addTips(renderer, 5, -0.28, side * 0.13, 0.08, side * 0.1);
            renderer.lineTo(0.12, side * 0.09).closed();
        }
        renderer.fill(look.light).stroke(look.dark, 0.016);
    }

    /// Continues a shape along y with `count` pointed tips, `step` apart and
    /// `height` high.
    private static void addTips(Renderer renderer, int count, double x, double y, double step, double height) {
        for (int i = 0; i < count; i++) {
            renderer.lineTo(x + (i + 0.4) * step, y + height).lineTo(x + (i + 1) * step, y);
        }
    }

    /// @param jaw from 0, shut, to 1, wide open
    private static void paintHead(Renderer renderer, Look look, double jaw) {
        double gape = jaw * 0.5;
        if (jaw > 0) {
            renderer.path().moveTo(HINGE - 0.02, 0).arc(HINGE, 0, look.snoutLength * 0.86, -gape, gape).closed()
                    .fill(MOUTH);
        }
        renderer.path().ellipse(HINGE - 0.01, 0, 0.1, 0.112 * look.girth).fill(look.skin).stroke(look.dark, 0.022);
        for (int side = -1; side <= 1; side += 2) {
            paintJaw(renderer, look, side, gape);
        }
        // Covers the seams between the head and the two halves of the snout.
        renderer.path().ellipse(HINGE - 0.01, 0, 0.085, 0.095 * look.girth);
        if (jaw == 0) {
            renderer.box(HINGE, -0.02, look.snoutLength - 0.01, 0.04, 0);
        }
        renderer.fill(look.skin);
        for (int side = -1; side <= 1; side += 2) {
            double y = side * 0.075 * look.girth;
            renderer.path().circle(HINGE + 0.01, y, 0.056).fill(look.light).stroke(look.dark, 0.018);
            renderer.path().circle(HINGE + 0.018, y, 0.037).fill(0xFFFFE65A);
            renderer.path().ellipse(HINGE + 0.024, y, 0.013, 0.03).fill(0xFF1B1B14);
        }
    }

    /// One half of the snout, swung open to its own side.
    private static void paintJaw(Renderer renderer, Look look, int side, double gape) {
        double length = look.snoutLength;
        double width = look.snoutWidth;
        renderer.at(HINGE, 0, side * gape, 1, () -> {
            int teeth = (int) ((length - 0.13) / 0.05);
            double gap = (length - 0.13) / teeth;
            renderer.path().moveTo(0.13, 0);
            addTips(renderer, teeth, 0.13, side * width * 0.8, gap, side * (0.2 * width + 0.032));
            renderer.lineTo(length, 0);
            if (gape > 0) {
                addTips(renderer, teeth, length, 0, -gap, -side * 0.045);
            }
            renderer.closed().fill(TEETH);
            renderer.path().moveTo(0, 0).lineTo(0, side * 0.1 * look.girth)
                    .curveTo(0.08, side * 0.1 * look.girth, 0.13, side * width)
                    .lineTo(length - 0.04, side * width * 0.92)
                    .curveTo(length + 0.02, side * width * 0.9, length + 0.02, 0).closed().fill(look.skin)
                    .stroke(look.dark, 0.018);
            renderer.path().circle(length - 0.025, side * width * 0.45, 0.012).fill(look.dark);
        });
    }
}
