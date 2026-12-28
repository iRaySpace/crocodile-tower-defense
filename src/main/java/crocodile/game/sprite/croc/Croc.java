package crocodile.game.sprite.croc;

import crocodile.game.utils.Route;
import crocodile.game.utils.Vec2;

/// A crocodile on its way to the hut.
public final class Croc {
    private static final double SLOWED_SPEED = 0.5;
    private static final double SLOW_SECONDS = 2.4;

    private final CrocType type;
    private final Route route;
    private final double lane;
    private final double maxHp;
    private double hp;
    private double travelled;
    private double slowedFor;
    private double heading;
    private Vec2 position;

    /// @param lane how far to the side of its route it keeps, so that crocs do not hide one another
    public Croc(CrocType type, Route route, double lane, double maxHp) {
        this.type = type;
        this.route = route;
        this.lane = lane;
        this.maxHp = maxHp;
        this.hp = maxHp;
        walk(0);
    }

    public void walk(double dt) {
        travelled += type.speed * (isSlowed() ? SLOWED_SPEED : 1) * dt;
        slowedFor -= dt;
        // Looking a little back and ahead eases the turn around corners.
        heading = route.at(travelled - 0.2).angleTo(route.at(travelled + 0.2));
        Vec2 middle = route.at(travelled);
        position = new Vec2(middle.x() - lane * Math.sin(heading), middle.y() + lane * Math.cos(heading));
    }

    public void hurt(double damage) {
        hp -= damage;
    }

    public void slow() {
        slowedFor = SLOW_SECONDS;
    }

    public CrocType type() {
        return type;
    }

    public double hp() {
        return hp;
    }

    public double maxHp() {
        return maxHp;
    }

    public boolean isSlowed() {
        return slowedFor > 0;
    }

    public Vec2 position() {
        return position;
    }

    /// Distance covered so far.
    public double travelled() {
        return travelled;
    }

    /// The direction it faces, in radians.
    public double heading() {
        return heading;
    }

    /// Distance left to the hut.
    public double remaining() {
        return route.length() - travelled;
    }

    public boolean isAtHut() {
        return remaining() <= 0;
    }

    /// Whether it has been beaten or has reached the hut.
    public boolean isGone() {
        return hp <= 0 || isAtHut();
    }
}
