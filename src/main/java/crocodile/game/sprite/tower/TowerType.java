package crocodile.game.sprite.tower;

import java.util.List;

import crocodile.game.sprite.croc.CrocType;

/// The towers the player can build, with one [Stats] per level.
public enum TowerType {
    SPEAR("Spear", "Stabs one croc at a time.", 50, false, 0,
        new Stats(15, 0.8, 1.5), new Stats(32, 0.75, 1.6), new Stats(62, 0.7, 1.7)),
    ARCHER("Archer", "Quick arrows. Weak against armour.", 75, true, 11,
        new Stats(5, 0.5, 2.5), new Stats(10, 0.45, 2.7), new Stats(18, 0.4, 2.9)),
    NET("Net", "Slows a whole group of crocs.", 75, true, 7,
        new Stats(4, 1.4, 2.3), new Stats(8, 1.25, 2.5), new Stats(14, 1.1, 2.7)),
    HARPOON("Harpoon", "Very long range. Ignores armour.", 150, true, 20,
        new Stats(32, 3.2, 3.7), new Stats(60, 3, 4.1), new Stats(108, 2.8, 4.5)),
    FIRE("Fire", "Burns every croc around it.", 100, false, 0,
        new Stats(26, 1.1, 1.5), new Stats(52, 1.05, 1.65), new Stats(105, 1, 1.8));

    /// Damage per hit, seconds between attacks and reach in tiles.
    public record Stats(double damage, double period, double range) {}

    public static final int MAX_LEVEL = 3;

    public final String title;
    public final String description;
    public final int cost;
    public final boolean hitsSwimmers;
    /// Tiles per second, or 0 for towers that do not shoot.
    public final double shotSpeed;
    private final List<Stats> levels;

    TowerType(String title, String description, int cost, boolean hitsSwimmers, double shotSpeed, Stats... levels) {
        this.title = title;
        this.description = description;
        this.cost = cost;
        this.hitsSwimmers = hitsSwimmers;
        this.shotSpeed = shotSpeed;
        this.levels = List.of(levels);
    }

    /// The stats at a level from 1 to [#MAX_LEVEL].
    public Stats stats(int level) {
        return levels.get(level - 1);
    }

    public boolean canHit(CrocType croc) {
        return hitsSwimmers || !croc.swims;
    }
}
