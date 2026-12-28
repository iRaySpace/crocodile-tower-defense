package crocodile.game.ui;

import static crocodile.engine.graphics.Renderer.fade;
import static crocodile.game.GameScene.TEXT_FONT;
import static java.lang.Math.PI;
import static java.lang.Math.clamp;
import static java.lang.Math.sin;

import crocodile.engine.graphics.Align;
import crocodile.engine.graphics.Renderer;
import crocodile.game.Game;
import crocodile.game.GameEffects;
import crocodile.game.GameScene;
import crocodile.game.sprite.croc.Croc;
import crocodile.game.sprite.croc.CrocArt;
import crocodile.game.sprite.croc.CrocType;
import crocodile.game.sprite.hut.HutArt;
import crocodile.game.sprite.projectile.Projectile;
import crocodile.game.sprite.swamp.Swamp;
import crocodile.game.sprite.swamp.SwampArt;
import crocodile.game.sprite.tower.Tower;
import crocodile.game.sprite.tower.TowerArt;
import crocodile.game.sprite.tower.TowerType;
import crocodile.game.utils.Cell;
import crocodile.game.utils.Session;
import crocodile.game.utils.Vec2;

/// Paints the map and everything on it, measured in tiles from the top
/// left corner.
public final class Map {

    private static final double SWING_SECONDS = 0.28;

    private final SwampArt swampArt;
    private final GameEffects effects;
    private final Vec2 hut;
    private double time;

    public Map(Swamp swamp) {
        this.hut = swamp.trail().at(swamp.trail().length());
        this.swampArt = new SwampArt(swamp);
        this.effects = new GameEffects(this.hut, new Vec2(swamp.cols() / 2.0, swamp.rows() / 2.0));
    }

    /// @param hovered the tile under the mouse, or null
    public void paint(Renderer renderer, Session session, Cell hovered, double deltaTime) {
        this.time += deltaTime;
        Game game = session.game();
        this.swampArt.paintGround(renderer, this.time);
        game.crocs().stream().filter(croc -> croc.type().swims).forEach(croc -> paintSwimmer(renderer, croc));
        this.swampArt.paintBridges(renderer);
        renderer.at(this.hut.x(), this.hut.y(), 0, 1, () -> HutArt.paint(renderer, game.hearts(), this.time));
        if (session.selected() != null) {
            paintRange(renderer, session.selected(), 0xFFFFFFFF);
        }
        game.crocs().stream().filter(croc -> !croc.type().swims).forEach(croc -> paintWalker(renderer, croc));
        game.towers().forEach(tower -> paintTower(renderer, tower));
        this.swampArt.paintTrees(renderer, this.time);
        game.projectiles().forEach(projectile -> paintProjectile(renderer, projectile));
        game.crocs().forEach(croc -> paintHealth(renderer, croc));
        if (session.placing() != null && hovered != null) {
            paintPlacement(renderer, game, session.placing(), hovered);
        }
        game.drainEvents().forEach(this.effects::show);
        this.effects.paint(renderer, this.time);
    }

    // --- Towers ---

    private void paintTower(Renderer renderer, Tower tower) {
        double swing = thereAndBack(tower.sinceAttack() / SWING_SECONDS);
        double ready = tower.sinceAttack() / tower.stats().period();
        double ownTime = this.time + tower.cell().col(); // So that not everything moves in step.
        renderer.at(tower.position().x(), tower.position().y(), 0, 1, () -> {
            TowerArt.paintFooting(renderer, tower.onStilts(), ownTime);
            TowerArt.paint(renderer, tower.type(), tower.level(), tower.heading(), swing, ready, ownTime);
        });
    }

    /// Goes from 0 to 1 and back to 0 as t goes from 0 to 1.
    private static double thereAndBack(double t) {
        return t < 1 ? sin(PI * t) : 0;
    }

    private void paintRange(Renderer renderer, Tower tower, int colour) {
        renderer.path().circle(tower.position().x(), tower.position().y(), tower.range()).fill(fade(colour, 0.13))
                .stroke(fade(colour, 0.7), 0.03);
    }

    /// Shows where the tower would go, how far it would reach and whether it may be
    /// built there.
    private void paintPlacement(Renderer renderer, Game game, TowerType type, Cell cell) {
        Tower plan = game.plan(type, cell);
        boolean allowed = game.canBuildOn(cell);
        int colour = allowed ? Hud.LIME : Hud.DANGER;
        paintRange(renderer, plan, colour);
        renderer.path().box(cell.col() + 0.03, cell.row() + 0.03, 0.94, 0.94, 0.12).fill(fade(colour, 0.35))
                .stroke(colour, 0.03);
        renderer.faded(0.75, () -> paintTower(renderer, plan));
        if (allowed && plan.onStilts()) {
            renderer.at(plan.position().x(), plan.position().y() - 0.72, 0, 1.0 / GameScene.TILE, () -> {
                renderer.path().box(-86, -13, 172, 26, 13).fill(0xE0103A40);
                renderer.text(TEXT_FONT, "On stilts: 20% more range", 0, 0, 13, 0xFFC9F4EE, Align.CENTER);
            });
        }
    }

    // --- Projectiles ---

    private void paintProjectile(Renderer renderer, Projectile projectile) {
        Vec2 at = projectile.position();
        if (projectile.from() == TowerType.NET) { // Thrown high, so it rises and falls on the way, and opens up.
            double height = 0.5 * thereAndBack(projectile.progress());
            double radius = 0.14 + 0.3 * projectile.progress();
            renderer.path().ellipse(at.x(), at.y(), radius, radius * 0.7).fill(0x40201408);
            renderer.at(at.x(), at.y() - height, this.time * 7, 1, () -> TowerArt.paintMesh(renderer, radius, 1));
        } else {
            renderer.at(at.x(), at.y(), projectile.heading(), 1, () -> {
                if (projectile.from() == TowerType.HARPOON) {
                    TowerArt.paintHarpoonShaft(renderer);
                } else {
                    TowerArt.paintArrow(renderer, 0);
                }
            });
        }
    }

    // --- Crocs ---

    private void paintWalker(Renderer renderer, Croc croc) {
        Vec2 at = croc.position();
        renderer.faded(arrival(croc), () -> {
            renderer.at(at.x() + 0.03, at.y() + 0.07, croc.heading(), 1,
                    () -> CrocArt.paintShadow(renderer, croc.type()));
            paintBody(renderer, croc);
        });
    }

    private void paintSwimmer(Renderer renderer, Croc croc) {
        Vec2 at = croc.position();
        renderer.faded(arrival(croc), () -> {
            double wag = 0.03 * sin(this.time * 6 + croc.maxHp());
            renderer.at(at.x(), at.y(), croc.heading(), 1, () -> renderer.path() // The waves it leaves behind.
                    .moveTo(0.5, 0).curveTo(0.05, -0.26, -0.7, -0.36 + wag).moveTo(0.5, 0)
                    .curveTo(0.05, 0.26, -0.7, 0.36 + wag).stroke(0x70FFFFFF, 0.03));
            paintBody(renderer, croc);
        });
    }

    private void paintBody(Renderer renderer, Croc croc) {
        renderer.at(croc.position().x(), croc.position().y(), croc.heading(), 1, () -> {
            CrocArt.paint(renderer, croc.type(), croc.travelled() * 14, croc.type().swims);
            if (croc.isSlowed()) {
                TowerArt.paintMesh(renderer, croc.type() == CrocType.SALTIE ? 0.62 : 0.36, 0.85);
            }
        });
    }

    /// How visible a croc is, from 0 to 1. They fade in where their way begins.
    private static double arrival(Croc croc) {
        return clamp(croc.travelled() / 0.5, 0, 1);
    }

    private void paintHealth(Renderer renderer, Croc croc) {
        double health = croc.hp() / croc.maxHp();
        if (health >= 1) {
            return;
        }
        boolean boss = croc.type() == CrocType.SALTIE;
        double width = boss ? 1 : 0.5;
        double left = croc.position().x() - width / 2;
        double top = croc.position().y() - (boss ? 0.62 : 0.4);
        renderer.path().box(left - 0.025, top - 0.025, width + 0.05, 0.13, 0.06).fill(0xD0141F1A);
        renderer.path().box(left, top, Math.max(0.08, width * health), 0.08, 0.04)
                .fill(health > 0.5 ? 0xFF8FD94F : health > 0.25 ? 0xFFFFC542 : Hud.DANGER);
    }
}
