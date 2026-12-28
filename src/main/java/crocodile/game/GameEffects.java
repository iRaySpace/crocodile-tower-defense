package crocodile.game;

import static crocodile.engine.graphics.Renderer.fade;
import static crocodile.game.GameScene.TITLE_FONT;
import static java.lang.Math.PI;
import static java.lang.Math.cos;
import static java.lang.Math.sin;

import java.util.Random;

import crocodile.engine.graphics.Align;
import crocodile.engine.graphics.Effects;
import crocodile.engine.graphics.Renderer;
import crocodile.game.sprite.tower.TowerArt;
import crocodile.game.sprite.tower.TowerType;
import crocodile.game.ui.Hud;
import crocodile.game.utils.Vec2;

/// Short-lived visuals that show what just happened on the map. Measured in
/// tiles, like the map.
public final class GameEffects {

    /// At most two red flashes a second, however many crocs get through. Faster
    /// flashing can harm people.
    private static final double FLASH_SECONDS = 0.5;

    private final Vec2 hut;
    private final Vec2 mapCentre;
    private final Random random;
    private final Effects effects;
    private double time;
    private double flashOver;

    public GameEffects(Vec2 hut, Vec2 mapCentre) {
        this.hut = hut;
        this.mapCentre = mapCentre;
        this.random = new Random();
        this.effects = new Effects();
    }

    public void paint(Renderer renderer, double time) {
        this.time = time;
        this.effects.paint(renderer, time);
    }

    public void show(GameEvent event) {
        switch (event) {
        case GameEvent.Hit(TowerType by, Vec2 at, double radius) -> showHit(by, at, radius);
        case GameEvent.Beaten(var croc, Vec2 at) -> {
            scatter(at, 7, 0.4, 0.13, 0.5, 0xFFF4F0E4);
            label("+" + croc.reward, at, 22, Hud.COINS);
        }
        case GameEvent.HeartsLost(int count) -> {
            label("-" + count, this.hut, 40, Hud.DANGER);
            if (this.time >= this.flashOver) {
                this.flashOver = this.time + FLASH_SECONDS;
                this.effects.add(FLASH_SECONDS,
                        (renderer, t) -> renderer.path().box(0, 0, 2 * this.mapCentre.x(), 2 * this.mapCentre.y(), 0)
                                .fill(fade(Hud.DANGER, 0.35 * (1 - t))));
            }
        }
        case GameEvent.WaveCleared(int bonus) ->
            label("Wave cleared!  +" + bonus, new Vec2(this.mapCentre.x(), 2.2), 44, Hud.COINS);
        }
    }

    private void showHit(TowerType by, Vec2 at, double radius) {
        switch (by) {
        case SPEAR -> burst(at, 0.3, 0xFFFFFFFF);
        case HARPOON -> burst(at, 0.45, 0xFFFFF3C4);
        case ARCHER -> scatter(at, 5, 0.25, 0.05, 0.3, 0xFFF1DDB4);
        case NET -> this.effects.add(0.7, (renderer, t) -> renderer.at(at.x(), at.y(), 0, 1,
                () -> TowerArt.paintMesh(renderer, radius * Math.min(1, 0.45 + t * 4), 0.8 * (1 - t))));
        case FIRE -> flames(at, radius);
        }
    }

    /// Flames, long and short, that rush out to the edge of the radius.
    private void flames(Vec2 at, double radius) {
        double turn = this.random.nextDouble(PI);
        this.effects.add(0.4, (renderer, t) -> renderer.faded(0.9 * (1 - t), () -> {
            for (int i = 0; i < 16; i++) {
                double length = radius * (i % 2 == 0 ? 0.42 : 0.26);
                double from = (radius - length) * (0.45 + 0.55 * t);
                double angle = turn + i * PI / 8 + 0.12 * sin(i * 5);
                renderer.at(at.x() + from * cos(angle), at.y() + from * sin(angle), angle, 1,
                        () -> TowerArt.paintFlame(renderer, length));
            }
        }));
    }

    /// Lines shooting outwards, for a hard hit.
    private void burst(Vec2 at, double reach, int colour) {
        double turn = this.random.nextDouble(PI);
        this.effects.add(0.22, (renderer, t) -> {
            renderer.path();
            for (int i = 0; i < 7; i++) {
                double angle = turn + i * 2 * PI / 7;
                double from = reach * (0.3 + 0.5 * t);
                double to = reach * (0.5 + 0.5 * t);
                renderer.line(at.x() + from * cos(angle), at.y() + from * sin(angle), at.x() + to * cos(angle),
                        at.y() + to * sin(angle));
            }
            renderer.stroke(fade(colour, 1 - t), 0.05);
        });
    }

    /// Drops flying apart and shrinking.
    private void scatter(Vec2 at, int count, double reach, double size, double seconds, int colour) {
        double[] angles = this.random.doubles(count, 0, 2 * PI).toArray();
        this.effects.add(seconds, (renderer, t) -> {
            renderer.path();
            for (int i = 0; i < count; i++) {
                double distance = reach * (1 - (1 - t) * (1 - t)) * (0.6 + 0.4 * i / count);
                renderer.circle(at.x() + distance * cos(angles[i]), at.y() + distance * sin(angles[i]), size * (1 - t));
            }
            renderer.fill(fade(colour, 1 - t * t));
        });
    }

    /// Text that floats up and fades.
    private void label(String text, Vec2 at, double size, int colour) {
        this.effects.add(size > 30 ? 1.8 : 0.9,
                (renderer, t) -> renderer.at(at.x(), at.y() - 0.3 - 0.6 * t, 0, 1.0 / GameScene.TILE, () -> {
                    double alpha = 1 - t * t * t;
                    renderer.text(TITLE_FONT, text, 0, size * 0.06, size, fade(0xFF14241C, alpha), Align.CENTER);
                    renderer.text(TITLE_FONT, text, 0, 0, size, fade(colour, alpha), Align.CENTER);
                }));
    }
}
