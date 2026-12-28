package crocodile.game.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import crocodile.game.Game;
import crocodile.game.sprite.tower.TowerType;
import org.junit.jupiter.api.Test;

class SessionTest {
    private static final Cell GRASS = new Cell(4, 5);
    private static final Cell TRAIL = new Cell(4, 4);

    private final Session session = new Session();

    SessionTest() {
        session.play();
    }

    @Test
    void placingATowerBuildsItAndEndsPlacing() {
        session.pick(TowerType.SPEAR);
        session.clickTile(GRASS);

        assertNull(session.placing());
        assertTrue(session.game().towerAt(GRASS).isPresent());
    }

    @Test
    void aBadTileKeepsPlacingAndSaysWhy() {
        session.pick(TowerType.SPEAR);
        session.clickTile(TRAIL);

        assertEquals(TowerType.SPEAR, session.placing());
        assertFalse(session.message().isEmpty());
        assertTrue(session.game().towers().isEmpty());
    }

    @Test
    void pickingTheSameTowerAgainPutsItBack() {
        session.pick(TowerType.SPEAR);
        session.pick(TowerType.SPEAR);

        assertNull(session.placing());
    }

    @Test
    void aTowerThatCostsTooMuchCannotBePicked() {
        session.pick(TowerType.HARPOON);
        session.clickTile(GRASS);

        session.pick(TowerType.HARPOON);

        assertNull(session.placing());
        assertFalse(session.message().isEmpty());
    }

    @Test
    void clickingATowerSelectsItAndClickingElsewhereDeselectsIt() {
        session.pick(TowerType.SPEAR);
        session.clickTile(GRASS);

        session.clickTile(GRASS);
        assertNotNull(session.selected());
        assertEquals(GRASS, session.selected().cell());

        session.clickTile(TRAIL);
        assertNull(session.selected());
    }

    @Test
    void cancellingStopsPlacingAndClearsTheSelection() {
        session.pick(TowerType.SPEAR);
        session.cancel();
        assertNull(session.placing());

        session.pick(TowerType.SPEAR);
        session.clickTile(GRASS);
        session.clickTile(GRASS);
        assertNotNull(session.selected());
        session.cancel();
        assertNull(session.selected());
    }

    @Test
    void sellingClearsTheSelection() {
        session.pick(TowerType.SPEAR);
        session.clickTile(GRASS);
        session.clickTile(GRASS);

        session.sellSelected();

        assertNull(session.selected());
        assertTrue(session.game().towers().isEmpty());
    }

    @Test
    void timeStandsStillWhilePausedAndRunsFasterWhenSpedUp() {
        session.startWave();
        session.togglePause();
        session.update(1);
        assertTrue(session.game().crocs().isEmpty());

        session.togglePause();
        session.update(0.5);
        double normal = session.game().crocs().getFirst().travelled();
        session.cycleSpeed();
        session.update(0.5);

        assertEquals(3 * normal, session.game().crocs().getFirst().travelled(), 1e-9);
    }

    @Test
    void speedCyclesBackToNormal() {
        session.cycleSpeed();
        session.cycleSpeed();
        assertEquals(3, session.speed());

        session.cycleSpeed();
        assertEquals(1, session.speed());
    }

    @Test
    void playingAgainStartsAFreshGame() {
        Game first = session.game();
        session.startWave();
        for (int second = 0; first.phase() != Phase.LOST && second < 10_000; second++) {
            session.update(0.1);
            session.startWave();
        }
        assertEquals(Phase.LOST, first.phase());

        session.play();

        assertNotSame(first, session.game());
        assertEquals(Phase.BUILDING, session.game().phase());
    }

    @Test
    void aNewGameRunsAtNormalSpeedAndIsNotPaused() {
        session.cycleSpeed();
        session.togglePause();

        session.play();

        assertEquals(1, session.speed());
        assertFalse(session.isPaused());
    }

    @Test
    void nothingHappensOnTheTitleScreen() {
        Session title = new Session();

        title.pick(TowerType.SPEAR);
        title.startWave();
        title.togglePause();

        assertFalse(title.isPlaying());
        assertNull(title.placing());
        assertFalse(title.isPaused());
        assertEquals(Phase.BUILDING, title.game().phase());
    }

    @Test
    void pauseNoteMakesWayForOtherMessages() {
        session.togglePause();
        assertEquals("Paused. You can still build.", session.message());

        session.pick(TowerType.HARPOON);
        session.clickTile(GRASS);
        session.pick(TowerType.HARPOON);
        assertEquals("Not enough coins", session.message());

        session.update(3);
        assertEquals("Paused. You can still build.", session.message());
    }
}
