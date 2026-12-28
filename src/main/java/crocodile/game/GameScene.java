package crocodile.game;

import crocodile.engine.graphics.Font;
import crocodile.engine.graphics.Renderer;
import crocodile.engine.input.Input;
import crocodile.engine.input.Key;
import crocodile.engine.scene.Scene;
import crocodile.game.sprite.swamp.Swamp;
import crocodile.game.sprite.tower.TowerType;
import crocodile.game.ui.Hud;
import crocodile.game.ui.Map;
import crocodile.game.utils.Cell;
import crocodile.game.utils.Session;
import crocodile.game.utils.Vec2;

/// Everything inside the window: the map with a status bar above it and the
/// shop on the right.
public final class GameScene implements Scene {

    public static final int WIDTH = 1280;
    public static final int HEIGHT = 704;
    public static final int TILE = 64;
    public static final int MAP_TOP = 64;
    public static final int MAP_WIDTH = 1024;

    public static final Font TITLE_FONT = new Font("/fonts/LilitaOne-Regular.ttf");
    public static final Font TEXT_FONT = new Font("/fonts/VarelaRound-Regular.ttf");

    private static final int BACKGROUND_ARGB = 0xFF0A1714;

    private final Session session;
    private final Map map;

    private double time;

    public GameScene() {
        this.session = new Session();
        this.map = new Map(this.session.game().swamp());
    }

    @Override
    public int getBackgroundArgb() {
        return BACKGROUND_ARGB;
    }

    @Override
    public void render(Renderer renderer, Input input, double deltaTime) {
        this.time += deltaTime;

        input.keys().forEach(this::press);
        if (input.rightClick()) {
            this.session.cancel();
        }
        Cell hovered = hoveredTile(input);
        if (input.click() && hovered != null) {
            this.session.clickTile(hovered);
        }

        this.session.update(deltaTime);

        renderer.clipped(0, MAP_TOP, MAP_WIDTH, HEIGHT - MAP_TOP, () -> renderer.at(0, MAP_TOP, 0, TILE,
                () -> this.map.paint(renderer, this.session, hovered, deltaTime)));
        new Hud(renderer, input, this.session, this.time).paint();
    }

    /// The tile under the mouse, or null if there is none or no game is
    /// being played.
    private Cell hoveredTile(Input input) {
        Swamp swamp = this.session.game().swamp();
        Cell cell = Cell.containing(new Vec2(input.x() / TILE, (input.y() - MAP_TOP) / TILE));
        return this.session.isPlaying() && swamp.contains(cell) ? cell : null;
    }

    private void press(Key key) {
        switch (key) {
            case ONE, TWO, THREE, FOUR, FIVE ->
                this.session.pick(TowerType.values()[key.ordinal() - Key.ONE.ordinal()]);
            case U -> this.session.upgradeSelected();
            case S -> this.session.sellSelected();
            case SPACE -> this.session.startWave();
            case F -> this.session.cycleSpeed();
            case P -> this.session.togglePause();
            case ESCAPE -> this.session.cancel();
            case ENTER -> {
                if (!this.session.isPlaying()) {
                    this.session.play();
                }
            }
            default -> {
            }
        }
    }

}
