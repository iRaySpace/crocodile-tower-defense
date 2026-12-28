package crocodile.game;

import crocodile.game.sprite.croc.CrocType;
import crocodile.game.sprite.tower.TowerType;
import crocodile.game.utils.Vec2;

/// Something that happened in the game and that the player should notice.
public sealed interface GameEvent {
    /// An attack landed. The radius is 0 unless it hit an area.
    record Hit(TowerType by, Vec2 at, double radius) implements GameEvent {}

    record Beaten(CrocType croc, Vec2 at) implements GameEvent {}

    record HeartsLost(int count) implements GameEvent {}

    record WaveCleared(int bonus) implements GameEvent {}
}
