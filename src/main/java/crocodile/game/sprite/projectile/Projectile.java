package crocodile.game.sprite.projectile;

import crocodile.game.sprite.croc.Croc;
import crocodile.game.sprite.tower.Tower;
import crocodile.game.sprite.tower.TowerType;
import crocodile.game.utils.Vec2;

/// Something shot or thrown at a croc. It follows its target and lands where the target was last seen.
public final class Projectile {
    private final TowerType from;
    private final double damage;
    private final Vec2 origin;
    private final Croc target;
    private Vec2 position;

    public Projectile(Tower tower, Croc target) {
        this.from = tower.type();
        this.damage = tower.stats().damage();
        this.origin = tower.position();
        this.target = target;
        this.position = origin;
    }

    public void fly(double dt) {
        position = position.towards(target.position(), from.shotSpeed * dt);
    }

    public boolean hasLanded() {
        return position.equals(target.position());
    }

    public double damage() {
        return damage;
    }

    public Croc target() {
        return target;
    }

    public TowerType from() {
        return from;
    }

    public Vec2 position() {
        return position;
    }

    public double heading() {
        return origin.angleTo(target.position());
    }

    /// How much of the way it has covered, from 0 to 1.
    public double progress() {
        double done = origin.distanceTo(position);
        return done / (done + position.distanceTo(target.position()));
    }
}
