package crocodile.game.utils;

/// A point on the map, measured in tiles.
public record Vec2(double x, double y) {
    public double distanceTo(Vec2 other) {
        return Math.hypot(other.x - x, other.y - y);
    }

    public double angleTo(Vec2 other) {
        return Math.atan2(other.y - y, other.x - x);
    }

    public Vec2 lerp(Vec2 other, double t) {
        return new Vec2(x + (other.x - x) * t, y + (other.y - y) * t);
    }

    /// Moves up to `step` towards the target without overshooting it.
    public Vec2 towards(Vec2 target, double step) {
        double distance = distanceTo(target);
        return distance <= step ? target : lerp(target, step / distance);
    }
}
