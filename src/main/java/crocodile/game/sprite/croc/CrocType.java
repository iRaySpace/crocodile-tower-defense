package crocodile.game.sprite.croc;

/// The crocodiles that come for the hut.
public enum CrocType {
    SNAPPER("Snapper", "heads for the hut", 30, 1.3, 0, 6, 1, false),
    DASHER("Dasher", "fast, comes in packs", 26, 2.4, 0, 4, 1, false),
    IRONBACK("Ironback", "armour softens hits", 80, 0.9, 8, 12, 1, false),
    GHARIAL("Gharial", "swims down the river", 26, 1.0, 0, 9, 1, true),
    SALTIE("Saltie", "huge, costs 5 hearts", 700, 0.55, 10, 80, 5, false);

    public final String title;
    public final String trait;
    public final double hp;
    /// Tiles per second.
    public final double speed;
    /// Taken off the damage of every hit.
    public final double armour;
    /// Coins paid for beating it.
    public final int reward;
    /// Hearts it costs when it reaches the hut.
    public final int hearts;
    /// Whether it comes down the river instead of the trail.
    public final boolean swims;

    CrocType(String title, String trait, double hp, double speed, double armour, int reward, int hearts, boolean swims) {
        this.title = title;
        this.trait = trait;
        this.hp = hp;
        this.speed = speed;
        this.armour = armour;
        this.reward = reward;
        this.hearts = hearts;
        this.swims = swims;
    }
}
