package crocodile.game.sprite.swamp;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import crocodile.game.utils.Cell;
import crocodile.game.utils.Route;
import crocodile.game.utils.Tile;

/// The map: a grid of tiles and the two routes crocs take to the hut.
public final class Swamp {

    private final Tile[][] tiles;
    private final Route trail;
    private final Route river;

    /// Reads a map with one string per row: `.` grass, `~` water, `T` tree, `=` bridge and `H` the hut.
    /// The trail runs from `S` along `#` to the hut. Swimmers go from `R` along `r`, which is water too.
    public Swamp(String... rows) {
        tiles = new Tile[rows.length][rows[0].length()];
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[0].length(); col++) {
                tiles[row][col] = tileFor(rows[row].charAt(col));
            }
        }
        trail = trace('S', "#=H", rows);
        river = trace('R', "r=H", rows);
    }

    /// The map the game is played on.
    public static Swamp standard() {
        return new Swamp(
            "..T....R~...T...",
            "S###..~r~.#####.",
            "...#..~r..#...#.",
            ".~.#..~r..#.~.#T",
            "~~.###==###~~.#.",
            "~.....~r...~..#.",
            "..####==#######.",
            "T.#..~~r........",
            "..###===#####H..",
            "....T~~rrrrrrr~~");
    }

    private static Tile tileFor(char symbol) {
        return switch (symbol) {
            case '.' -> Tile.GRASS;
            case '~', 'R', 'r' -> Tile.WATER;
            case 'T' -> Tile.TREE;
            case '#', 'S' -> Tile.TRAIL;
            case '=' -> Tile.BRIDGE;
            case 'H' -> Tile.HUT;
            default -> throw new IllegalArgumentException("Unknown map symbol: " + symbol);
        };
    }

    /// Goes from `start` to the hut over tiles with one of the given symbols. It turns only where it cannot go
    /// straight on, so that the river passes below a wide bridge instead of following it.
    private Route trace(char start, String symbols, String[] rows) {
        List<Cell> way = new ArrayList<>(List.of(find(start, rows)));
        while (tile(way.getLast()) != Tile.HUT) {
            Cell here = way.getLast();
            Cell before = way.size() > 1 ? way.get(way.size() - 2) : here;
            Cell ahead = new Cell(2 * here.col() - before.col(), 2 * here.row() - before.row());
            way.add(Stream.concat(Stream.of(ahead), here.neighbours().stream())
                .filter(next -> contains(next) && symbols.indexOf(rows[next.row()].charAt(next.col())) >= 0 && !way.contains(next))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("The way from " + start + " breaks off at " + here)));
        }
        return new Route(way.stream().map(Cell::centre).toList());
    }

    private static Cell find(char symbol, String[] rows) {
        for (int row = 0; row < rows.length; row++) {
            int col = rows[row].indexOf(symbol);
            if (col >= 0) {
                return new Cell(col, row);
            }
        }
        throw new IllegalArgumentException("The map has no " + symbol);
    }

    public int cols() {
        return tiles[0].length;
    }

    public int rows() {
        return tiles.length;
    }

    public boolean contains(Cell cell) {
        return cell.col() >= 0 && cell.col() < cols() && cell.row() >= 0 && cell.row() < rows();
    }

    public Tile tile(Cell cell) {
        return tiles[cell.row()][cell.col()];
    }

    public boolean buildable(Cell cell) {
        return contains(cell) && (tile(cell) == Tile.GRASS || tile(cell) == Tile.WATER);
    }

    /// The way crocs walk.
    public Route trail() {
        return trail;
    }

    /// The shortcut for crocs that swim.
    public Route river() {
        return river;
    }
}
