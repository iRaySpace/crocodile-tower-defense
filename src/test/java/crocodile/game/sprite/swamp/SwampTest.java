package crocodile.game.sprite.swamp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import crocodile.game.utils.Cell;
import crocodile.game.utils.Route;
import crocodile.game.utils.Tile;
import crocodile.game.utils.Vec2;
import org.junit.jupiter.api.Test;

class SwampTest {
    private static final Swamp BENT = new Swamp(
        "S#.~",
        ".#.T",
        ".==H",
        "Rrrr");

    @Test
    void trailFollowsTheTilesFromTheStartToTheHut() {
        Route trail = BENT.trail();

        assertEquals(5, trail.length());
        assertEquals(new Vec2(0.5, 0.5), trail.at(0));
        assertEquals(new Vec2(1.5, 1), trail.at(1.5));
        assertEquals(new Vec2(3.5, 2.5), trail.at(5));
    }

    @Test
    void positionsBeyondEitherEndOfARouteStayOnTheRoute() {
        assertEquals(new Vec2(0.5, 0.5), BENT.trail().at(-1));
        assertEquals(new Vec2(3.5, 2.5), BENT.trail().at(99));
    }

    @Test
    void riverFollowsItsOwnTilesToTheHut() {
        Route river = BENT.river();

        assertEquals(4, river.length());
        assertEquals(new Vec2(0.5, 3.5), river.at(0));
        assertEquals(new Vec2(3.5, 3.5), river.at(3));
        assertEquals(new Vec2(3.5, 2.5), river.at(4));
    }

    @Test
    void riverGoesStraightOnUnderAWideBridge() {
        Swamp swamp = new Swamp(
            ".R..",
            "S==H",
            ".rrr");

        assertEquals(5, swamp.river().length());
        assertEquals(new Vec2(1.5, 2.5), swamp.river().at(2));
    }

    @Test
    void riverOnTheRealMapIsAShortcutThroughTheWater() {
        Swamp swamp = Swamp.standard();
        Route river = swamp.river();

        for (Vec2 point : river.points().subList(0, river.points().size() - 1)) {
            Tile tile = swamp.tile(Cell.containing(point));
            assertTrue(tile == Tile.WATER || tile == Tile.BRIDGE, tile + " at " + point);
        }
        assertEquals(swamp.trail().at(99), river.at(99));
        assertTrue(river.length() < swamp.trail().length() / 2);
    }

    @Test
    void onlyGrassAndWaterCanBeBuiltOn() {
        assertTrue(BENT.buildable(new Cell(2, 0)), "grass");
        assertTrue(BENT.buildable(new Cell(3, 0)), "water");
        assertFalse(BENT.buildable(new Cell(0, 0)), "trail");
        assertFalse(BENT.buildable(new Cell(1, 2)), "bridge");
        assertFalse(BENT.buildable(new Cell(3, 1)), "tree");
        assertFalse(BENT.buildable(new Cell(3, 2)), "hut");
        assertFalse(BENT.buildable(new Cell(-1, 0)), "left of the map");
        assertFalse(BENT.buildable(new Cell(0, 4)), "below the map");
    }

    @Test
    void brokenMapsAreRejected() {
        new Swamp("S#H", "Rrr"); // This one is fine.
        assertThrows(IllegalArgumentException.class, () -> new Swamp("##H", "Rrr"), "no trail start");
        assertThrows(IllegalArgumentException.class, () -> new Swamp("S#H", "rrr"), "no river start");
        assertThrows(IllegalArgumentException.class, () -> new Swamp("S.H", "Rrr"), "gap in the trail");
        assertThrows(IllegalArgumentException.class, () -> new Swamp("S#H", "R.r"), "gap in the river");
        assertThrows(IllegalArgumentException.class, () -> new Swamp("S#H?", "Rrr."), "unknown symbol");
    }
}
