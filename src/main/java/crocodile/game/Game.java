package crocodile.game;

import crocodile.game.GameEvent.Beaten;
import crocodile.game.GameEvent.HeartsLost;
import crocodile.game.GameEvent.Hit;
import crocodile.game.GameEvent.WaveCleared;
import crocodile.game.sprite.croc.Croc;
import crocodile.game.sprite.croc.CrocType;
import crocodile.game.sprite.projectile.Projectile;
import crocodile.game.sprite.swamp.Swamp;
import crocodile.game.sprite.tower.Tower;
import crocodile.game.sprite.tower.TowerType;
import crocodile.game.utils.Cell;
import crocodile.game.utils.Phase;
import crocodile.game.utils.Tile;
import crocodile.game.utils.Vec2;
import crocodile.game.utils.Wave;
import crocodile.game.utils.Wave.Arrival;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Queue;

/// One playthrough: the rules, and everything that is on the map.
public final class Game {

    public static final int HEARTS = 10;
    private static final int STARTING_COINS = 170;
    private static final double TOUGHNESS_GROWTH = 1.12;
    private static final double NET_RADIUS = 1;
    private static final double LANE_WIDTH = 0.22;

    private final Swamp swamp;
    private final List<Wave> waves;
    private final List<Tower> towers = new ArrayList<>();
    private final List<Croc> crocs = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final Queue<Arrival> arrivals = new ArrayDeque<>();
    private final List<GameEvent> events = new ArrayList<>();
    private Phase phase = Phase.BUILDING;
    private int hearts = HEARTS;
    private int coins;
    private int wavesCleared;
    private double waveTime;
    private int crocsSeen;

    public Game() {
        this(Swamp.standard(), Wave.CAMPAIGN, STARTING_COINS);
    }

    Game(Swamp swamp, List<Wave> waves, int coins) {
        this.swamp = swamp;
        this.waves = waves;
        this.coins = coins;
    }

    // --- What the player can do
    // ---------------------------------------------------------------------------

    /// Builds a tower, or returns nothing if the tile is not free or there are not
    /// enough coins.
    public Optional<Tower> build(TowerType type, Cell cell) {
        if (isOver() || !canBuildOn(cell) || coins < type.cost) {
            return Optional.empty();
        }
        coins -= type.cost;
        Tower tower = plan(type, cell);
        towers.add(tower);
        return Optional.of(tower);
    }

    /// The tower as it would stand on this tile, facing the trail. It is not
    /// built yet.
    public Tower plan(TowerType type, Cell cell) {
        Vec2 centre = cell.centre();
        double heading = centre.angleTo(swamp.trail().pointNearest(centre));
        return new Tower(type, cell, swamp.tile(cell) == Tile.WATER, heading);
    }

    public boolean upgrade(Tower tower) {
        if (isOver() || tower.isMaxLevel() || coins < tower.upgradeCost()) {
            return false;
        }
        coins -= tower.upgradeCost();
        tower.upgrade();
        return true;
    }

    public void sell(Tower tower) {
        if (!isOver() && towers.remove(tower)) {
            coins += tower.refund();
        }
    }

    public boolean startWave() {
        if (phase != Phase.BUILDING) {
            return false;
        }
        phase = Phase.WAVE;
        waveTime = 0;
        arrivals.addAll(wave().arrivals());
        return true;
    }

    // --- The passing of time
    // --------------------------------------------------------------------------------

    public void update(double dt) {
        if (isOver()) {
            return;
        }
        waveTime += dt;
        letCrocsIn();
        moveCrocs(dt);
        for (Tower tower : towers) {
            act(tower, dt);
        }
        moveProjectiles(dt);
        crocs.removeIf(Croc::isGone);
        if (phase == Phase.WAVE && arrivals.isEmpty() && crocs.isEmpty()) {
            clearWave();
        }
    }

    private void letCrocsIn() {
        double toughness = Math.pow(TOUGHNESS_GROWTH, wavesCleared);
        while (!arrivals.isEmpty() && arrivals.peek().time() <= waveTime) {
            CrocType type = arrivals.remove().type();
            // Steps of 2.4 radians, the golden angle, keep neighbours apart. Salties fill
            // the trail by themselves.
            double lane = type == CrocType.SALTIE ? 0 : LANE_WIDTH * Math.sin(2.4 * crocsSeen++);
            crocs.add(new Croc(type, type.swims ? swamp.river() : swamp.trail(), lane, type.hp * toughness));
        }
    }

    private void moveCrocs(double dt) {
        for (Croc croc : crocs) {
            croc.walk(dt);
            if (croc.isAtHut()) {
                int lost = Math.min(hearts, croc.type().hearts);
                hearts -= lost;
                events.add(new HeartsLost(lost));
            }
        }
        if (hearts == 0) {
            phase = Phase.LOST;
        }
    }

    private void act(Tower tower, double dt) {
        tower.rest(dt);
        crocs.stream()
                .filter(tower::canReach)
                .min(Comparator.comparingDouble(Croc::remaining))
                .filter(target -> tower.aim(target, dt))
                .ifPresent(target -> attack(tower, target));
    }

    private void attack(Tower tower, Croc target) {
        switch (tower.type()) {
            case SPEAR -> {
                events.add(new Hit(tower.type(), target.position(), 0));
                hurt(target, tower.stats().damage() - target.type().armour);
            }
            case FIRE -> hurtAround(tower.type(), tower.position(), tower.range(), tower.stats().damage());
            case ARCHER, NET, HARPOON -> projectiles.add(new Projectile(tower, target));
        }
    }

    private void moveProjectiles(double dt) {
        for (Projectile projectile : projectiles) {
            projectile.fly(dt);
            if (projectile.hasLanded()) {
                land(projectile);
            }
        }
        projectiles.removeIf(Projectile::hasLanded);
    }

    private void land(Projectile projectile) {
        TowerType from = projectile.from();
        Croc target = projectile.target();
        if (from == TowerType.NET) {
            hurtAround(from, projectile.position(), NET_RADIUS, projectile.damage());
        } else {
            events.add(new Hit(from, projectile.position(), 0));
            hurt(target, projectile.damage() - (from == TowerType.HARPOON ? 0 : target.type().armour));
        }
    }

    private void hurtAround(TowerType by, Vec2 centre, double radius, double damage) {
        events.add(new Hit(by, centre, radius));
        for (Croc croc : crocs) {
            if (by.canHit(croc.type()) && centre.distanceTo(croc.position()) <= radius) {
                hurt(croc, damage - croc.type().armour);
                if (by == TowerType.NET) {
                    croc.slow();
                }
            }
        }
    }

    /// Every hit does at least 1 damage, however thick the armour.
    private void hurt(Croc croc, double damage) {
        if (croc.isGone()) {
            return;
        }
        croc.hurt(Math.max(1, damage));
        if (croc.isGone()) {
            coins += croc.type().reward;
            events.add(new Beaten(croc.type(), croc.position()));
        }
    }

    private void clearWave() {
        int bonus = waveBonus(waveNumber());

        events.add(new WaveCleared(bonus));
        coins += bonus;

        wavesCleared++;
        if (wavesCleared == waves.size()) {
            phase = Phase.WON;
        } else {
            phase = Phase.BUILDING;
        }
    }

    static int waveBonus(int waveNumber) {
        return 20 + 5 * waveNumber;
    }

    // --- What the player can see
    // ------------------------------------------------------------------------------

    public Swamp swamp() {
        return swamp;
    }

    public Phase phase() {
        return phase;
    }

    public boolean isOver() {
        return phase == Phase.WON || phase == Phase.LOST;
    }

    public int hearts() {
        return hearts;
    }

    public int coins() {
        return coins;
    }

    /// The number of the current wave, or of the next one while building.
    public int waveNumber() {
        return Math.min(wavesCleared + 1, waves.size());
    }

    public int waveCount() {
        return waves.size();
    }

    /// How many waves are not beaten yet, including the current one.
    public int wavesLeft() {
        return waves.size() - wavesCleared;
    }

    /// The current wave, or the next one while building.
    public Wave wave() {
        return waves.get(waveNumber() - 1);
    }

    /// How many crocs of the current wave are still on the map or on their way
    /// to it.
    public int crocsLeft() {
        return arrivals.size() + crocs.size();
    }

    public boolean canBuildOn(Cell cell) {
        return swamp.buildable(cell) && towerAt(cell).isEmpty();
    }

    public Optional<Tower> towerAt(Cell cell) {
        return towers.stream().filter(tower -> tower.cell().equals(cell)).findFirst();
    }

    public List<Tower> towers() {
        return Collections.unmodifiableList(towers);
    }

    public List<Croc> crocs() {
        return Collections.unmodifiableList(crocs);
    }

    public List<Projectile> projectiles() {
        return Collections.unmodifiableList(projectiles);
    }

    /// Returns everything that happened since the last call.
    public List<GameEvent> drainEvents() {
        List<GameEvent> drained = List.copyOf(events);
        events.clear();
        return drained;
    }
}
