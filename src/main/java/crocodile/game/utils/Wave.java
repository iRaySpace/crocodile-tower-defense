package crocodile.game.utils;

import static crocodile.game.sprite.croc.CrocType.DASHER;
import static crocodile.game.sprite.croc.CrocType.GHARIAL;
import static crocodile.game.sprite.croc.CrocType.IRONBACK;
import static crocodile.game.sprite.croc.CrocType.SALTIE;
import static crocodile.game.sprite.croc.CrocType.SNAPPER;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import crocodile.game.sprite.croc.CrocType;

/// One wave of crocs, made of groups that may overlap in time.
public record Wave(List<Group> groups) {
    /// `count` crocs of one type, `spacing` seconds apart, the first one `delay` seconds into the wave.
    public record Group(CrocType type, int count, double spacing, double delay) {}

    /// The second at which one croc enters the map.
    public record Arrival(CrocType type, double time) {}

    /// The waves of a full game, in order.
    public static final List<Wave> CAMPAIGN = List.of(
        of(new Group(SNAPPER, 6, 1.2, 0)),
        of(new Group(SNAPPER, 10, 0.9, 0)),
        of(new Group(SNAPPER, 6, 1, 0), new Group(DASHER, 8, 0.5, 5)),
        of(new Group(IRONBACK, 4, 2, 0), new Group(SNAPPER, 8, 0.8, 4)),
        of(new Group(GHARIAL, 6, 1.5, 0), new Group(SNAPPER, 8, 0.8, 3)),
        of(new Group(DASHER, 22, 0.35, 0)),
        of(new Group(IRONBACK, 8, 1.4, 0), new Group(GHARIAL, 6, 1.2, 6)),
        of(new Group(SALTIE, 1, 1, 0), new Group(SNAPPER, 14, 0.7, 2)),
        of(new Group(GHARIAL, 10, 1, 0), new Group(DASHER, 20, 0.35, 5)),
        of(new Group(IRONBACK, 14, 1, 0), new Group(SNAPPER, 14, 0.6, 4)),
        of(new Group(DASHER, 40, 0.25, 0), new Group(GHARIAL, 8, 1, 4)),
        of(new Group(SALTIE, 2, 6, 0), new Group(IRONBACK, 12, 1, 3)),
        of(new Group(GHARIAL, 15, 0.7, 0), new Group(SNAPPER, 30, 0.4, 3)),
        of(new Group(IRONBACK, 20, 0.7, 0), new Group(DASHER, 40, 0.25, 6)),
        of(new Group(SALTIE, 4, 5, 0), new Group(GHARIAL, 16, 0.8, 4), new Group(SNAPPER, 24, 0.5, 8)));

    private static Wave of(Group... groups) {
        return new Wave(List.of(groups));
    }

    /// Every croc of the wave, in the order they show up.
    public List<Arrival> arrivals() {
        return groups.stream()
            .flatMap(group -> IntStream.range(0, group.count())
                .mapToObj(i -> new Arrival(group.type(), group.delay() + i * group.spacing())))
            .sorted(Comparator.comparingDouble(Arrival::time))
            .toList();
    }
}
