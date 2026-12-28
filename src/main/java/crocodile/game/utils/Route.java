package crocodile.game.utils;

import java.util.Comparator;
import java.util.List;

/// A line of straight segments, addressed by the distance walked from its start.
public final class Route {
    private final List<Vec2> points;
    private final double length;

    public Route(List<Vec2> points) {
        this.points = List.copyOf(points);
        double total = 0;
        for (int i = 1; i < points.size(); i++) {
            total += points.get(i - 1).distanceTo(points.get(i));
        }
        this.length = total;
    }

    public List<Vec2> points() {
        return points;
    }

    public double length() {
        return length;
    }

    /// The position after walking `distance`, kept between the two ends.
    public Vec2 at(double distance) {
        double left = Math.max(0, distance);
        for (int i = 1; i < points.size(); i++) {
            Vec2 from = points.get(i - 1);
            Vec2 to = points.get(i);
            double segment = from.distanceTo(to);
            if (left <= segment) {
                return from.lerp(to, left / segment);
            }
            left -= segment;
        }
        return points.getLast();
    }

    public Vec2 pointNearest(Vec2 position) {
        return points.stream().min(Comparator.comparingDouble(position::distanceTo)).orElseThrow();
    }
}
