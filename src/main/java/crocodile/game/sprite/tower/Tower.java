package crocodile.game.sprite.tower;

import crocodile.game.sprite.croc.Croc;
import crocodile.game.sprite.tower.TowerType.Stats;
import crocodile.game.utils.Cell;
import crocodile.game.utils.Vec2;

/// A tower on the map, with the person in it.
public final class Tower {
    private static final double STILTS_VIEW = 1.2;
    private static final double REFUND_RATE = 0.7;
    private static final double TURN_SPEED = 9;

    private final TowerType type;
    private final Cell cell;
    private final boolean onStilts;
    private int level = 1;
    private int spent;
    private double cooldown;
    private double heading;

    public Tower(TowerType type, Cell cell, boolean onStilts, double heading) {
        this.type = type;
        this.cell = cell;
        this.onStilts = onStilts;
        this.heading = heading;
        this.spent = type.cost;
    }

    public void upgrade() {
        spent += upgradeCost();
        level++;
    }

    public boolean canReach(Croc croc) {
        return !croc.isGone() && type.canHit(croc.type()) && position().distanceTo(croc.position()) <= range();
    }

    public void rest(double dt) {
        cooldown = Math.max(0, cooldown - dt);
    }

    /// Turns towards the target and returns whether it is time to attack it.
    public boolean aim(Croc target, double dt) {
        double turn = Math.IEEEremainder(position().angleTo(target.position()) - heading, 2 * Math.PI);
        heading += Math.clamp(turn, -TURN_SPEED * dt, TURN_SPEED * dt);
        if (cooldown > 0) {
            return false;
        }
        cooldown = stats().period();
        return true;
    }

    public TowerType type() {
        return type;
    }

    public Cell cell() {
        return cell;
    }

    public Vec2 position() {
        return cell.centre();
    }

    /// Whether it stands in the water.
    public boolean onStilts() {
        return onStilts;
    }

    public int level() {
        return level;
    }

    public boolean isMaxLevel() {
        return level == TowerType.MAX_LEVEL;
    }

    public Stats stats() {
        return type.stats(level);
    }

    /// Reach in tiles. Nothing blocks the view over the water, so towers on stilts reach further.
    public double range() {
        return stats().range() * (onStilts ? STILTS_VIEW : 1);
    }

    /// The price of the next level.
    public int upgradeCost() {
        return type.cost * (level + 1) / 2;
    }

    public int refund() {
        return (int) (spent * REFUND_RATE);
    }

    /// The direction its person faces, in radians.
    public double heading() {
        return heading;
    }

    /// Seconds since the last attack. Stops counting when the tower is ready for the next one.
    public double sinceAttack() {
        return stats().period() - cooldown;
    }
}
