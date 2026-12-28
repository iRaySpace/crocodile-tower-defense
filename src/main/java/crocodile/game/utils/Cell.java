package crocodile.game.utils;

import java.util.List;

/// The grid position of one tile.
public record Cell(int col, int row) {
    public static Cell containing(Vec2 point) {
        return new Cell((int) Math.floor(point.x()), (int) Math.floor(point.y()));
    }

    public Vec2 centre() {
        return new Vec2(col + 0.5, row + 0.5);
    }

    public List<Cell> neighbours() {
        return List.of(new Cell(col + 1, row), new Cell(col, row + 1), new Cell(col - 1, row), new Cell(col, row - 1));
    }
}
