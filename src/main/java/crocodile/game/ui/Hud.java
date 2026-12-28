package crocodile.game.ui;

import static crocodile.engine.graphics.Renderer.fade;
import static crocodile.game.GameScene.TEXT_FONT;
import static crocodile.game.GameScene.TITLE_FONT;

import crocodile.engine.graphics.Align;
import crocodile.engine.graphics.Renderer;
import crocodile.engine.input.Input;
import crocodile.game.Game;
import crocodile.game.GameScene;
import crocodile.game.sprite.croc.CrocArt;
import crocodile.game.sprite.croc.CrocType;
import crocodile.game.sprite.hut.HutArt;
import crocodile.game.sprite.tower.Tower;
import crocodile.game.sprite.tower.TowerArt;
import crocodile.game.sprite.tower.TowerType;
import crocodile.game.sprite.tower.TowerType.Stats;
import crocodile.game.utils.Phase;
import crocodile.game.utils.Session;
import crocodile.game.utils.Wave;

/// The status bar, the shop and the title and end screens.
///
/// A new one is made for every frame, so a button is drawn and checked for
/// clicks in the same place.
public final class Hud {

    public static final int LIME = 0xFFB4E55A;
    public static final int COINS = 0xFFFFCF4D;
    public static final int DANGER = 0xFFFF6F5E;
    private static final int TEXT = 0xFFF3F6E8;
    private static final int MUTED = 0xFFA3BDAE;
    private static final int INK = 0xFF14281F;
    private static final int PANEL = 0xFF10231C;
    private static final int CARD = 0xFF1D3B30;
    private static final int CARD_HOVER = 0xFF2A5444;
    private static final int GAIN = 0xFF8FE388;
    private static final int BABY = 0xFFFFC9A8;

    private static final int SHOP_LEFT = GameScene.MAP_WIDTH + 12;
    private static final int SHOP_WIDTH = GameScene.WIDTH - GameScene.MAP_WIDTH - 24;
    private static final int DETAILS_TOP = 400;
    private static final double CARD_HEADING = -0.5;

    private final Renderer renderer;
    private final Input input;
    private final Session session;
    private final Game game;
    private final double time;
    private TowerType hoveredCard;

    public Hud(Renderer renderer, Input input, Session session, double time) {
        this.renderer = renderer;
        this.input = input;
        this.session = session;
        this.game = session.game();
        this.time = time;
    }

    public void paint() {
        paintStatusBar();
        paintShop();
        paintDetails();
        paintWaveButton();
        paintNotes();
        if (this.session.isOnTitle()) {
            paintTitleScreen();
        } else if (this.game.isOver()) {
            paintEndScreen();
        }
    }

    // --- Status bar ---

    private void paintStatusBar() {
        this.renderer.path().box(0, 0, GameScene.WIDTH, GameScene.MAP_TOP, 0).fill(PANEL);
        HutArt.paintHeart(this.renderer, 38, 33, 16, HutArt.HEART);
        this.renderer.text(TITLE_FONT, String.valueOf(this.game.hearts()), 64, 33, 32,
                this.game.hearts() > 3 ? TEXT : DANGER, Align.LEFT);
        paintCoin(152, 32, 16);
        this.renderer.text(TITLE_FONT, String.valueOf(this.game.coins()), 178, 33, 32, COINS, Align.LEFT);
        this.renderer.text(TITLE_FONT, "Wave " + this.game.waveNumber() + " / " + this.game.waveCount(),
                GameScene.MAP_WIDTH / 2.0, 23, 26, TEXT, Align.CENTER);
        this.renderer.text(TEXT_FONT, babyNews(this.game.wavesLeft()), GameScene.MAP_WIDTH / 2.0, 48, 15, BABY,
                Align.CENTER);
        if (button(808, 12, 64, 40, this.session.speed() + "x", CARD, TEXT, this.session.isPlaying())) {
            this.session.cycleSpeed();
        }
        if (button(884, 12, 124, 40, this.session.isPaused() ? "Resume" : "Pause", CARD, TEXT,
                this.session.isPlaying())) {
            this.session.togglePause();
        }
    }

    static String babyNews(int wavesLeft) {
        return switch (wavesLeft) {
        case 0 -> "The baby is here!";
        case 1 -> "The baby is coming!";
        default -> "Baby due in " + wavesLeft + " waves";
        };
    }

    private void paintNotes() {
        String note = this.session.message();
        if (!note.isEmpty()) {
            this.renderer.path().box(GameScene.MAP_WIDTH / 2.0 - 180, GameScene.MAP_TOP + 12, 360, 36, 18)
                    .fill(0xE610231C);
            this.renderer.text(TEXT_FONT, note, GameScene.MAP_WIDTH / 2.0, GameScene.MAP_TOP + 30, 17, TEXT,
                    Align.CENTER);
        }
    }

    // --- Shop ---

    private void paintShop() {
        this.renderer.path().box(GameScene.MAP_WIDTH, 0, GameScene.WIDTH - GameScene.MAP_WIDTH, GameScene.HEIGHT, 0)
                .fill(PANEL);
        for (TowerType type : TowerType.values()) {
            paintCard(type, 12 + 77 * type.ordinal());
        }
    }

    private void paintCard(TowerType type, double top) {
        boolean hovered = this.session.isPlaying() && this.input.isOver(SHOP_LEFT, top, SHOP_WIDTH, 70);
        boolean affordable = this.game.coins() >= type.cost;
        if (hovered) {
            this.hoveredCard = type;
            if (this.input.click()) {
                this.session.pick(type);
            }
        }
        this.renderer.path().box(SHOP_LEFT, top, SHOP_WIDTH, 70, 10).fill(hovered ? CARD_HOVER : CARD);
        if (this.session.placing() == type) {
            this.renderer.stroke(LIME, 2.5);
        }
        this.renderer.faded(affordable ? 1 : 0.45, () -> {
            this.renderer.at(SHOP_LEFT + 43, top + 37, 0, 54,
                    () -> TowerArt.paint(this.renderer, type, 1, CARD_HEADING, 0, 1, this.time));
            this.renderer.text(TITLE_FONT, type.title, SHOP_LEFT + 84, top + 18, 20, TEXT, Align.LEFT);
            this.renderer.paragraph(TEXT_FONT, type.description, SHOP_LEFT + 84, top + 32, 144, 12.5, MUTED,
                    Align.LEFT);
        });
        this.renderer.text(TEXT_FONT, String.valueOf(type.ordinal() + 1), SHOP_LEFT + 11, top + 14, 12, MUTED,
                Align.CENTER);
        paintCoin(SHOP_LEFT + 182, top + 18, 8);
        this.renderer.text(TITLE_FONT, String.valueOf(type.cost), SHOP_LEFT + 196, top + 18, 18,
                affordable ? COINS : DANGER, Align.LEFT);
    }

    // --- Details below the shop ---

    private void paintDetails() {
        this.renderer.path().box(SHOP_LEFT, DETAILS_TOP, SHOP_WIDTH, 218, 10).fill(INK);
        if (this.hoveredCard != null) {
            paintTypeDetails(this.hoveredCard);
        } else if (this.session.placing() != null) {
            paintTypeDetails(this.session.placing());
        } else if (this.session.selected() != null) {
            paintTowerDetails(this.session.selected());
        } else {
            paintWaveDetails();
        }
    }

    private void paintTypeDetails(TowerType type) {
        paintHeading(type.title);
        Stats stats = type.stats(1);
        paintStat(0, "Damage", format(stats.damage()), TEXT);
        paintStat(1, "Attacks per second", format(1 / stats.period()), TEXT);
        paintStat(2, "Range in tiles", format(stats.range()), TEXT);
        paintStat(3, "Hits swimmers", type.hitsSwimmers ? "Yes" : "No", type.hitsSwimmers ? GAIN : DANGER);
        this.renderer.paragraph(TEXT_FONT, "In water it stands on stilts and reaches 20% further.", SHOP_LEFT + 14,
                DETAILS_TOP + 166, SHOP_WIDTH - 28, 13, MUTED, Align.LEFT);
    }

    private void paintTowerDetails(Tower tower) {
        paintHeading(tower.type().title);
        this.renderer.text(TITLE_FONT, "Level " + tower.level(), SHOP_LEFT + SHOP_WIDTH - 14, DETAILS_TOP + 22, 17,
                LIME, Align.RIGHT);
        double view = tower.range() / tower.stats().range();
        Stats now = tower.stats();
        Stats next = tower.isMaxLevel() ? now : tower.type().stats(tower.level() + 1);
        paintGrowingStat(0, "Damage", now.damage(), next.damage());
        paintGrowingStat(1, "Attacks per second", 1 / now.period(), 1 / next.period());
        paintGrowingStat(2, "Range in tiles", view * now.range(), view * next.range());
        if (tower.isMaxLevel()) {
            this.renderer.text(TEXT_FONT, "Fully upgraded", SHOP_LEFT + SHOP_WIDTH / 2.0, DETAILS_TOP + 141, 15, MUTED,
                    Align.CENTER);
        } else {
            int cost = tower.upgradeCost();
            if (button(SHOP_LEFT + 12, DETAILS_TOP + 122, SHOP_WIDTH - 24, 38, "Upgrade for " + cost, LIME, INK,
                    this.game.coins() >= cost)) {
                this.session.upgradeSelected();
            }
        }
        if (button(SHOP_LEFT + 12, DETAILS_TOP + 168, SHOP_WIDTH - 24, 38, "Sell for " + tower.refund(), CARD, TEXT,
                true)) {
            this.session.sellSelected();
        }
    }

    private void paintWaveDetails() {
        paintHeading(this.game.phase() == Phase.BUILDING ? "Next wave" : "This wave");
        int row = 0;
        for (Wave.Group group : this.game.wave().groups()) {
            double y = DETAILS_TOP + 66 + 52 * row++;
            this.renderer.at(SHOP_LEFT + 36, y, 0, group.type() == CrocType.SALTIE ? 30 : 52,
                    () -> CrocArt.paint(this.renderer, group.type(), this.time * 6, false));
            this.renderer.text(TITLE_FONT, group.count() + " x " + group.type().title, SHOP_LEFT + 74, y - 9, 18, TEXT,
                    Align.LEFT);
            this.renderer.text(TEXT_FONT, group.type().trait, SHOP_LEFT + 74, y + 10, 13, MUTED, Align.LEFT);
        }
    }

    private void paintHeading(String text) {
        this.renderer.text(TITLE_FONT, text, SHOP_LEFT + 14, DETAILS_TOP + 22, 22, TEXT, Align.LEFT);
    }

    private void paintGrowingStat(int row, String name, double now, double next) {
        double y = paintStat(row, name, format(now), TEXT);
        this.renderer.text(TITLE_FONT, gain(now, next), SHOP_LEFT + SHOP_WIDTH - 14, y, 15, GAIN, Align.RIGHT);
    }

    private double paintStat(int row, String name, String value, int colour) {
        double y = DETAILS_TOP + 52 + 25 * row;
        this.renderer.text(TEXT_FONT, name, SHOP_LEFT + 14, y, 14, MUTED, Align.LEFT);
        this.renderer.text(TITLE_FONT, value, SHOP_LEFT + 176, y, 16, colour, Align.RIGHT);
        return y;
    }

    /// How much a stat grows, going by the rounded numbers on screen. Empty if they
    /// look the same.
    static String gain(double now, double next) {
        double gain = rounded(next) - rounded(now);
        return gain > 0 ? "+" + format(gain) : "";
    }

    private static String format(double value) {
        double shown = rounded(value);
        return shown == Math.rint(shown) ? String.valueOf((int) shown) : String.valueOf(shown);
    }

    private static double rounded(double value) {
        return Math.round(value * 10) / 10.0;
    }

    // --- Wave button ---

    private void paintWaveButton() {
        boolean building = this.game.phase() == Phase.BUILDING;
        String label = building ? "Start wave " + this.game.waveNumber()
                : this.game.crocsLeft() + (this.game.crocsLeft() == 1 ? " croc left" : " crocs left");
        if (button(SHOP_LEFT, 630, SHOP_WIDTH, 62, label, LIME, INK, building && this.session.isPlaying())) {
            this.session.startWave();
        }
    }

    // --- Title and end ---

    private void paintTitleScreen() {
        this.renderer.path().box(0, 0, GameScene.WIDTH, GameScene.HEIGHT, 0).fill(0xC80B1A14);
        this.renderer.at(480, 172, 0, 480, () -> CrocArt.paint(this.renderer, CrocType.SNAPPER, this.time * 5, false));
        this.renderer.at(850, 172, 0, 170, () -> HutArt.paint(this.renderer, Game.HEARTS, this.time));
        paintBanner("CROCODILE", 352, 104, LIME);
        paintBanner("TOWER DEFENSE", 424, 46, TEXT);
        String[] lines = { "A baby is about to be born in the hut, and the crocs are on their way.",
                "Put people in towers to hold them off for " + this.game.waveCount()
                        + " waves, until the baby is here.",
                "Beaten crocs pay coins. Spears and fire cannot reach the crocs that swim.", };
        for (int i = 0; i < lines.length; i++) {
            this.renderer.text(TEXT_FONT, lines[i], GameScene.WIDTH / 2.0, 482 + 27 * i, 19, TEXT, Align.CENTER);
        }
        if (button(530, 566, 220, 58, "Play", LIME, INK, true)) {
            this.session.play();
        }
        this.renderer.text(TEXT_FONT,
                "1-5 pick a tower    U upgrade    S sell    Space start wave    F speed    P pause    Esc cancel",
                GameScene.WIDTH / 2.0, 660, 15, MUTED, Align.CENTER);
    }

    private void paintEndScreen() {
        boolean won = this.game.phase() == Phase.WON;
        this.renderer.path().box(0, 0, GameScene.WIDTH, GameScene.HEIGHT, 0).fill(0xC80B1A14);
        if (won) {
            this.renderer.at(630, 150, 0, 105, () -> HutArt.paintBaby(this.renderer, this.time));
        }
        paintBanner(won ? "THE BABY IS BORN!" : "THE CROCS BROKE IN", 270, 84, won ? LIME : DANGER);
        String summary = won
                ? "You held out for all " + this.game.waveCount() + " waves with " + this.game.hearts()
                        + (this.game.hearts() == 1 ? " heart" : " hearts") + " to spare."
                : "The family got away safely. You reached wave " + this.game.waveNumber() + " of "
                        + this.game.waveCount() + ".";
        this.renderer.text(TEXT_FONT, summary, GameScene.WIDTH / 2.0, 345, 23, TEXT, Align.CENTER);
        if (button(530, 400, 220, 58, "Play again", LIME, INK, true)) {
            this.session.play();
        }
    }

    private void paintBanner(String text, double y, double size, int colour) {
        this.renderer.text(TITLE_FONT, text, GameScene.WIDTH / 2.0, y + size * 0.06, size, 0xFF07120D, Align.CENTER);
        this.renderer.text(TITLE_FONT, text, GameScene.WIDTH / 2.0, y, size, colour, Align.CENTER);
    }

    // --- Pieces ---

    /// Paints a button and returns whether it was clicked in this frame.
    private boolean button(double x, double y, double width, double height, String label, int colour, int textColour,
            boolean enabled) {
        boolean hovered = enabled && this.input.isOver(x, y, width, height);
        this.renderer.path().box(x, y, width, height, 10).fill(enabled ? colour : fade(CARD, 0.6));
        if (hovered) {
            this.renderer.fill(0x30FFFFFF);
        }
        this.renderer.text(TITLE_FONT, label, x + width / 2, y + height / 2 + 1, Math.min(26, height * 0.46),
                enabled ? textColour : MUTED, Align.CENTER);
        return hovered && this.input.click();
    }

    private void paintCoin(double x, double y, double radius) {
        this.renderer.path().circle(x, y, radius)
                .fillRadial(x - radius * 0.3, y - radius * 0.3, 0, radius * 1.4, 0xFFFFE993, 0xFFE8A52B)
                .stroke(0xFF8A5A12, radius * 0.14);
        this.renderer.path().circle(x, y, radius * 0.6).stroke(0xFFBE7F1E, radius * 0.13);
    }
}
