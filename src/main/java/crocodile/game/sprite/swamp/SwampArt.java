package crocodile.game.sprite.swamp;

import static crocodile.engine.graphics.Renderer.fade;
import static java.lang.Math.PI;
import static java.lang.Math.cos;
import static java.lang.Math.sin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import crocodile.engine.graphics.Renderer;
import crocodile.game.utils.Cell;
import crocodile.game.utils.Tile;
import crocodile.game.utils.Vec2;

/// Paints the map: grass, river, trail, bridges and trees. Everything is
/// measured in tiles.
public final class SwampArt {

    public static final int DEEP_WATER = 0xFF2F8A93;

    private final Swamp swamp;
    private final List<Cell> water;
    private final List<Vec2> bankBumps;
    private final List<Cell> bridges;
    private final List<Cell> trees;
    private final List<Vec2> patches;
    private final List<Vec2> tufts;
    private final List<Vec2> flowers;
    private final List<Vec2> pebbles;
    private final List<Vec2> lilyPads;
    private final List<Vec2> cattails;

    public SwampArt(Swamp swamp) {
        this.swamp = swamp;
        this.water = new ArrayList<>();
        this.bankBumps = new ArrayList<>();
        this.bridges = new ArrayList<>();
        this.trees = new ArrayList<>();
        this.patches = new ArrayList<>();
        this.tufts = new ArrayList<>();
        this.flowers = new ArrayList<>();
        this.pebbles = new ArrayList<>();
        this.lilyPads = new ArrayList<>();
        this.cattails = new ArrayList<>();

        for (int row = 0; row < swamp.rows(); row++) {
            for (int col = 0; col < swamp.cols(); col++) {
                Cell cell = new Cell(col, row);
                switch (swamp.tile(cell)) {
                case WATER -> this.water.add(cell);
                case BRIDGE -> this.bridges.add(cell);
                case TREE -> this.trees.add(cell);
                case GRASS, TRAIL, HUT -> {
                }
                }
            }
        }
        scatterDecorations(new Random(11)); // Seeded, so that the swamp looks the same every time.
    }

    private void scatterDecorations(Random random) {
        for (int i = 0; i < 1400; i++) {
            Vec2 spot = new Vec2(random.nextDouble() * this.swamp.cols(), random.nextDouble() * this.swamp.rows());
            Tile tile = this.swamp.tile(Cell.containing(spot));
            if (tile == Tile.GRASS) {
                if (i % 20 == 0) {
                    this.patches.add(spot);
                } else if (i % 9 == 0) {
                    this.flowers.add(spot);
                } else if (i % 3 == 0) {
                    this.tufts.add(spot);
                }
            } else if (tile == Tile.TRAIL && i % 2 == 0) {
                this.pebbles.add(spot);
            }
        }
        for (Cell cell : this.water) {
            Vec2 centre = cell.centre();
            for (int i = 0; i < 4; i++) {
                double angle = (i + random.nextDouble()) * PI / 2;
                Cell behind = Cell.containing(new Vec2(centre.x() + 0.65 * cos(angle), centre.y() + 0.65 * sin(angle)));
                if (!isRiver(behind.col(), behind.row())) { // In the middle of the river nobody would see it.
                    this.bankBumps.add(new Vec2(centre.x() + 0.36 * cos(angle), centre.y() + 0.36 * sin(angle)));
                }
            }
            if (random.nextInt(5) < 2) {
                this.lilyPads.add(new Vec2(centre.x() + random.nextDouble(-0.25, 0.25),
                        centre.y() + random.nextDouble(-0.25, 0.25)));
            }
            for (int side = -1; side <= 1; side += 2) {
                Cell bank = new Cell(cell.col() + side, cell.row());
                if (this.swamp.contains(bank) && this.swamp.tile(bank) == Tile.GRASS && random.nextInt(3) > 0) {
                    this.cattails.add(new Vec2(centre.x() + side * 0.62, centre.y() + random.nextDouble(-0.1, 0.4)));
                }
            }
        }
    }

    // --- Ground ---

    public void paintGround(Renderer renderer, double time) {
        paintGrass(renderer);
        paintWater(renderer, time);
        paintTrail(renderer);
        paintCattails(renderer, time);
    }

    private void paintGrass(Renderer renderer) {
        renderer.path().box(0, 0, this.swamp.cols(), this.swamp.rows(), 0).fillVertical(0, this.swamp.rows(),
                0xFF86B858, 0xFF679E45);
        for (int i = 0; i < this.patches.size(); i++) {
            Vec2 patch = this.patches.get(i);
            int tint = i % 2 == 0 ? 0xFF4E8A3A : 0xFFA6CC6A;
            renderer.path().circle(patch.x(), patch.y(), 1.1).fillRadial(patch.x(), patch.y(), 0, 1.1, fade(tint, 0.35),
                    fade(tint, 0));
        }
        renderer.path();
        for (Vec2 tuft : this.tufts) {
            for (int blade = -1; blade <= 1; blade++) {
                renderer.moveTo(tuft.x() + 0.025 * blade, tuft.y()).curveTo(tuft.x() + 0.03 * blade, tuft.y() - 0.09,
                        tuft.x() + 0.075 * blade, tuft.y() - 0.13 + 0.03 * Math.abs(blade));
            }
        }
        renderer.stroke(0x9948803A, 0.024);
        int[] petals = { 0xFFFFF7E0, 0xFFFFD95E, 0xFFF3A6C8 };
        for (int kind = 0; kind < petals.length; kind++) {
            renderer.path();
            for (int i = kind; i < this.flowers.size(); i += petals.length) {
                renderer.circle(this.flowers.get(i).x(), this.flowers.get(i).y(), 0.035);
            }
            renderer.fill(petals[kind]);
        }
    }

    private void paintWater(Renderer renderer, double time) {
        // Each layer is the same river, a little narrower than the last, from muddy bank to deep water.
        riverShape(renderer, 0.13).fill(0xFF7A6242);
        riverShape(renderer, 0.05).fill(0xFF62BFA9);
        riverShape(renderer, -0.05).fill(0xFF3FA39F);
        riverShape(renderer, -0.2).fill(DEEP_WATER);

        renderer.path();
        for (Cell cell : this.water) {
            double phase = cell.col() * 1.7 + cell.row() * 2.9;
            for (int i = 0; i < 2; i++) {
                double x = cell.col() + 0.2 + 0.35 * i + 0.08 * sin(time * 0.8 + phase + i * 2);
                double y = cell.row() + 0.3 + 0.4 * i + 0.04 * cos(time * 0.6 + phase);
                renderer.moveTo(x, y).curveTo(x + 0.09, y - 0.07, x + 0.18, y).curveTo(x + 0.25, y + 0.05, x + 0.31, y);
            }
        }
        renderer.stroke(0x50FFFFFF, 0.025);

        for (int i = 0; i < this.lilyPads.size(); i++) {
            Vec2 pad = this.lilyPads.get(i);
            double bob = 0.02 * sin(time + i);
            renderer.path().moveTo(pad.x(), pad.y() + bob).arc(pad.x(), pad.y() + bob, 0.15, i, i + 5.6).closed()
                    .fill(0xFF5DAE4F).stroke(0xFF3C7F3A, 0.018);
            if (i % 2 == 0) {
                renderer.path();
                for (int petal = 0; petal < 5; petal++) {
                    double angle = petal * 2 * PI / 5;
                    renderer.circle(pad.x() + 0.04 * cos(angle), pad.y() + bob + 0.04 * sin(angle), 0.03);
                }
                renderer.fill(0xFFF9B7D3).path().circle(pad.x(), pad.y() + bob, 0.025).fill(0xFFFFE27A);
            }
        }
    }

    /// The outline of all water tiles together, grown by `margin` on every side.
    private Renderer riverShape(Renderer renderer, double margin) {
        renderer.path();
        for (List<Cell> cells : List.of(this.water, this.bridges)) {
            for (Cell cell : cells) {
                renderer.box(cell.col() - margin, cell.row() - margin, 1 + 2 * margin, 1 + 2 * margin, 0.38 + margin);
                boolean right = isRiver(cell.col() + 1, cell.row());
                boolean below = isRiver(cell.col(), cell.row() + 1);
                if (right) {
                    renderer.box(cell.col() + 0.5, cell.row() - margin, 1, 1 + 2 * margin, 0);
                }
                if (below) {
                    renderer.box(cell.col() - margin, cell.row() + 0.5, 1 + 2 * margin, 1, 0);
                }
                if (right && below && isRiver(cell.col() + 1, cell.row() + 1)) {
                    renderer.box(cell.col() + 0.5, cell.row() + 0.5, 1, 1, 0);
                }
                if (cell.row() == 0) { // The river comes in from above the map.
                    renderer.box(cell.col() - margin, -0.5, (right ? 1.5 : 1) + 2 * margin, 1, 0);
                }
            }
        }
        if (margin > -0.1) { // Only the banks are bumpy, not the deep water.
            for (Vec2 bump : this.bankBumps) {
                renderer.circle(bump.x(), bump.y(), 0.25 + margin);
            }
        }
        return renderer;
    }

    /// Whether there is water here. The river also runs on below the map.
    private boolean isRiver(int col, int row) {
        Cell cell = new Cell(col, Math.min(row, this.swamp.rows() - 1));
        return this.swamp.contains(cell)
                && (this.swamp.tile(cell) == Tile.WATER || this.swamp.tile(cell) == Tile.BRIDGE);
    }

    private void paintTrail(Renderer renderer) {
        List<Vec2> points = this.swamp.trail().points();
        renderer.path().moveTo(-1, points.getFirst().y()); // Crocs come in from the left.
        for (int i = 1; i < points.size(); i++) {
            Vec2 middle = points.get(i - 1).lerp(points.get(i), 0.5);
            renderer.curveTo(points.get(i - 1).x(), points.get(i - 1).y(), middle.x(), middle.y());
        }
        renderer.lineTo(points.getLast().x(), points.getLast().y());
        renderer.stroke(0xFF9A7A4C, 0.84).stroke(0xFFCBA871, 0.72).stroke(0xFFD6B680, 0.44);
        renderer.path();
        for (Vec2 pebble : this.pebbles) {
            renderer.ellipse(pebble.x(), pebble.y(), 0.035, 0.025);
        }
        renderer.fill(0x668A6A40);
    }

    /// Planks across the river, with a rope rail on either side. Swimmers pass
    /// below them.
    public void paintBridges(Renderer renderer) {
        renderer.path();
        for (Cell bridge : this.bridges) {
            renderer.box(bridge.col(), bridge.row() + 0.02, 1, 1, 0);
        }
        renderer.fill(0x66103A40);
        for (int shade = 0; shade < 2; shade++) {
            renderer.path();
            for (Cell bridge : this.bridges) {
                for (int plank = shade; plank < 5; plank += 2) {
                    renderer.box(bridge.col() + plank * 0.2 + 0.01, bridge.row() + 0.06 + 0.015 * (plank * 7 % 3), 0.18,
                            0.86, 0.03);
                }
            }
            renderer.fill(shade == 0 ? 0xFFA87B4A : 0xFF9A6D3F).stroke(0xFF6E4B29, 0.018);
        }
        renderer.path();
        for (Cell bridge : this.bridges) {
            renderer.line(bridge.col(), bridge.row() + 0.12, bridge.col() + 1, bridge.row() + 0.12).line(bridge.col(),
                    bridge.row() + 0.88, bridge.col() + 1, bridge.row() + 0.88);
        }
        renderer.stroke(0xFFE0C68F, 0.045);
    }

    private void paintCattails(Renderer renderer, double time) {
        List<Vec2> heads = new ArrayList<>();
        renderer.path();
        for (Vec2 root : this.cattails) {
            for (int i = -1; i <= 1; i++) {
                double x = root.x() + i * 0.07;
                double top = root.y() - 0.34 + 0.07 * Math.abs(i);
                double sway = 0.03 * sin(time * 1.3 + root.x() * 3 + i);
                renderer.moveTo(x, root.y()).curveTo(x, (root.y() + top) / 2, x + sway, top);
                heads.add(new Vec2(x + sway, top));
            }
        }
        renderer.stroke(0xFF4C7F36, 0.022).path();
        for (Vec2 head : heads) {
            renderer.ellipse(head.x(), head.y(), 0.022, 0.06);
        }
        renderer.fill(0xFF7A4B2A);
    }

    // --- Things that stand on the ground ---

    public void paintTrees(Renderer renderer, double time) {
        for (Cell cell : this.trees) {
            Vec2 centre = cell.centre();
            renderer.path().ellipse(centre.x() + 0.1, centre.y() + 0.16, 0.6, 0.52).fill(0x40102A10);
            for (int layer = 0; layer < 3; layer++) {
                double spread = 0.34 - 0.12 * layer;
                double sway = 0.012 * layer * sin(time * 0.9 + cell.col());
                renderer.path();
                for (int i = 0; i < 7; i++) {
                    double angle = i * 2 * PI / 7 + layer;
                    double x = centre.x() - 0.05 * layer + sway + spread * cos(angle);
                    double y = centre.y() - 0.06 * layer + spread * sin(angle);
                    renderer.circle(x, y, 0.24 - 0.04 * layer);
                }
                renderer.fill(new int[] { 0xFF2C6237, 0xFF3C7D42, 0xFF58A050 }[layer]);
            }
        }
    }
}
