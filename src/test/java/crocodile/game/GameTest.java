package crocodile.game;

import static crocodile.game.sprite.croc.CrocType.DASHER;
import static crocodile.game.sprite.croc.CrocType.GHARIAL;
import static crocodile.game.sprite.croc.CrocType.IRONBACK;
import static crocodile.game.sprite.croc.CrocType.SALTIE;
import static crocodile.game.sprite.croc.CrocType.SNAPPER;
import static crocodile.game.sprite.tower.TowerType.ARCHER;
import static crocodile.game.sprite.tower.TowerType.FIRE;
import static crocodile.game.sprite.tower.TowerType.HARPOON;
import static crocodile.game.sprite.tower.TowerType.NET;
import static crocodile.game.sprite.tower.TowerType.SPEAR;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import crocodile.game.sprite.croc.Croc;
import crocodile.game.sprite.croc.CrocType;
import crocodile.game.sprite.swamp.Swamp;
import crocodile.game.sprite.tower.Tower;
import crocodile.game.sprite.tower.TowerType;
import crocodile.game.utils.Cell;
import crocodile.game.utils.Phase;
import crocodile.game.utils.Wave;
import crocodile.game.utils.Wave.Group;
import java.util.List;
import org.junit.jupiter.api.Test;

class GameTest {
    private static final double STEP = 1 / 60.0;
    private static final int RICH = 10_000;

    /// A straight trail with grass above it and water below it.
    private static final Swamp LANE = new Swamp(
        ".........T",
        "S########H",
        "Rrrrrrrrrr");
    private static final Cell GRASS_BY_START = new Cell(1, 0);

    /// A trail and a river side by side, with grass between them.
    private static final Swamp BANK = new Swamp(
        "S###H",
        "....r",
        "Rrrrr");

    // --- Building -------------------------------------------------------------------------------------

    @Test
    void buildingSpendsCoinsAndTakesTheTile() {
        Game game = new Game(LANE, List.of(one(SNAPPER)), SPEAR.cost + 5);

        assertTrue(game.build(SPEAR, GRASS_BY_START).isPresent());

        assertEquals(5, game.coins());
        assertTrue(game.towerAt(GRASS_BY_START).isPresent());
        assertFalse(game.canBuildOn(GRASS_BY_START));
    }

    @Test
    void buildingFailsWithoutEnoughCoins() {
        Game game = new Game(LANE, List.of(one(SNAPPER)), SPEAR.cost - 1);

        assertTrue(game.build(SPEAR, GRASS_BY_START).isEmpty());

        assertEquals(SPEAR.cost - 1, game.coins());
        assertTrue(game.towers().isEmpty());
    }

    @Test
    void buildingFailsOnTheTrailAndOnATakenTile() {
        Game game = rich(one(SNAPPER));
        game.build(SPEAR, GRASS_BY_START);
        int coins = game.coins();

        assertTrue(game.build(SPEAR, new Cell(1, 1)).isEmpty(), "trail");
        assertTrue(game.build(ARCHER, GRASS_BY_START).isEmpty(), "taken");

        assertEquals(coins, game.coins());
        assertEquals(1, game.towers().size());
    }

    @Test
    void planningShowsTheTowerAsItWouldBeWithoutBuildingIt() {
        for (Cell cell : List.of(new Cell(3, 0), new Cell(3, 2))) { // On grass and on water.
            Game game = new Game(LANE, List.of(one(SNAPPER)), SPEAR.cost);
            Tower plan = game.plan(SPEAR, cell);

            assertEquals(SPEAR.cost, game.coins());
            assertEquals(List.of(), game.towers());
            Tower built = game.build(SPEAR, cell).orElseThrow();
            assertEquals(built.range(), plan.range());
            assertEquals(built.heading(), plan.heading());
        }
    }

    @Test
    void upgradingSpendsCoinsAndStopsAtTheTopLevel() {
        Game game = rich(one(SNAPPER));
        Tower tower = game.build(SPEAR, GRASS_BY_START).orElseThrow();
        double damage = tower.stats().damage();
        int coins = game.coins();
        int cost = tower.upgradeCost();

        assertTrue(game.upgrade(tower));
        assertEquals(coins - cost, game.coins());
        assertTrue(tower.stats().damage() > damage);

        assertTrue(game.upgrade(tower));
        assertTrue(tower.isMaxLevel());
        assertFalse(game.upgrade(tower));
    }

    @Test
    void upgradesCostTheFullPriceAndThenHalfAsMuchAgain() {
        Game game = rich(one(SNAPPER));
        Tower tower = game.build(SPEAR, GRASS_BY_START).orElseThrow();

        assertEquals(50, tower.upgradeCost());
        game.upgrade(tower);
        assertEquals(75, tower.upgradeCost());
    }

    @Test
    void upgradingNeedsExactlyItsPrice() {
        Game poor = new Game(LANE, List.of(one(SNAPPER)), 2 * SPEAR.cost - 1);
        Tower tower = poor.build(SPEAR, GRASS_BY_START).orElseThrow();
        assertFalse(poor.upgrade(tower));
        assertEquals(1, tower.level());

        Game justEnough = new Game(LANE, List.of(one(SNAPPER)), 2 * SPEAR.cost);
        tower = justEnough.build(SPEAR, GRASS_BY_START).orElseThrow();
        assertTrue(justEnough.upgrade(tower));
        assertEquals(0, justEnough.coins());
    }

    @Test
    void sellingRefundsSeventyPercentOfEverythingSpentAndFreesTheTile() {
        Game game = rich(one(SNAPPER));
        Tower tower = game.build(SPEAR, GRASS_BY_START).orElseThrow();
        game.upgrade(tower);
        int spent = RICH - game.coins();

        game.sell(tower);
        game.sell(tower); // Selling twice must not pay twice.

        assertEquals(RICH - spent + (int) (spent * 0.7), game.coins());
        assertTrue(game.canBuildOn(GRASS_BY_START));
    }

    // --- Waves, hearts and the end of the game ------------------------------------------------------------

    @Test
    void waveWaitsForThePlayerAndCannotBeStartedTwice() {
        Game game = rich(one(SNAPPER), one(SNAPPER));
        run(game, 5);
        assertEquals(Phase.BUILDING, game.phase());
        assertTrue(game.crocs().isEmpty());

        assertTrue(game.startWave());
        assertFalse(game.startWave());
        run(game, 1);
        assertEquals(1, game.crocs().size());
    }

    @Test
    void crocsThatReachTheHutCostHearts() {
        Game game = rich(one(SNAPPER), one(SALTIE), one(SNAPPER));

        play(game);
        assertEquals(Game.HEARTS - 1, game.hearts());

        play(game);
        assertEquals(Game.HEARTS - 1 - SALTIE.hearts, game.hearts());
        assertEquals(Phase.BUILDING, game.phase());
    }

    @Test
    void losingEveryHeartLosesTheGameAndStopsIt() {
        Game game = rich(new Wave(List.of(new Group(SNAPPER, Game.HEARTS + 5, 0.5, 0))), one(SNAPPER));

        play(game);

        assertEquals(Phase.LOST, game.phase());
        assertEquals(0, game.hearts());
        assertFalse(game.startWave());
        assertTrue(game.build(SPEAR, GRASS_BY_START).isEmpty());
    }

    @Test
    void aSaltieTakesTheLastHeartsEvenIfItCouldTakeMore() {
        Game game = rich(one(SNAPPER), one(SALTIE), one(SALTIE));

        play(game);
        play(game);
        assertEquals(4, game.hearts());
        play(game);

        assertEquals(0, game.hearts());
        assertEquals(Phase.LOST, game.phase());
    }

    @Test
    void beatingCrocsAndClearingTheWavePaysCoins() {
        Game game = rich(one(SNAPPER), one(SNAPPER));
        for (int col = 1; col < 6; col++) {
            game.build(SPEAR, new Cell(col, 0));
        }
        int coins = game.coins();

        play(game);

        assertEquals(Game.HEARTS, game.hearts());
        assertEquals(coins + SNAPPER.reward + Game.waveBonus(1), game.coins());
        assertEquals(Phase.BUILDING, game.phase());
        assertEquals(2, game.waveNumber());
    }

    @Test
    void aCrocHitAgainAfterItWasBeatenPaysOnlyOnce() {
        Game game = rich(one(SNAPPER), one(SNAPPER));
        game.build(HARPOON, new Cell(1, 0));
        game.build(HARPOON, new Cell(2, 0));
        int coins = game.coins();
        firstCroc(game);
        assertEquals(2, game.projectiles().size());

        run(game, 1);

        assertTrue(game.projectiles().isEmpty());
        assertEquals(coins + SNAPPER.reward + Game.waveBonus(1), game.coins());
    }

    @Test
    void clearingTheLastWaveWins() {
        Game game = rich(one(SNAPPER), one(SNAPPER));
        assertEquals(2, game.wavesLeft());

        play(game);
        assertEquals(1, game.wavesLeft());
        play(game);

        assertEquals(Phase.WON, game.phase());
        assertEquals(0, game.wavesLeft());
        assertEquals(2, game.waveNumber());
        assertFalse(game.startWave());
    }

    @Test
    void crocsGetTougherEveryWave() {
        Game game = rich(one(SNAPPER), one(SNAPPER));
        double first = firstCroc(game).maxHp();
        run(game, 60);

        assertTrue(firstCroc(game).maxHp() > first);
    }

    @Test
    void groupsStartAfterTheirDelayAndKeepTheirSpacing() {
        Game game = rich(new Wave(List.of(new Group(SNAPPER, 2, 1, 0), new Group(DASHER, 1, 1, 1.5))));
        game.startWave();

        run(game, 0.5);
        assertEquals(List.of(SNAPPER), types(game));
        run(game, 0.7);
        assertEquals(List.of(SNAPPER, SNAPPER), types(game));
        run(game, 0.5);
        assertEquals(List.of(SNAPPER, SNAPPER, DASHER), types(game));
    }

    @Test
    void swimmersTakeTheRiverWhileTheOthersWalk() {
        Game game = new Game(BANK, List.of(new Wave(List.of(new Group(SNAPPER, 1, 0, 0), new Group(GHARIAL, 1, 0, 0)))), 0);
        game.startWave();
        run(game, 1);

        assertEquals(new Cell(1, 0), Cell.containing(game.crocs().getFirst().position()));
        assertEquals(new Cell(1, 2), Cell.containing(game.crocs().getLast().position()));
    }

    @Test
    void crocsSpreadAcrossTheTrailButStayOnIt() {
        Game game = rich(new Wave(List.of(new Group(SNAPPER, 6, 0.2, 0))));
        game.startWave();
        run(game, 2);

        List<Double> offsets = game.crocs().stream().map(croc -> croc.position().y() - 1.5).toList();
        assertEquals(6, offsets.stream().distinct().count());
        assertTrue(offsets.stream().allMatch(offset -> Math.abs(offset) < 0.3), offsets.toString());
    }

    // --- Towers and crocs -------------------------------------------------------------------------------

    @Test
    void spearsStabOnlyTheCrocClosestToTheHut() {
        Game game = rich(new Wave(List.of(new Group(SNAPPER, 2, 0.5, 0))));
        game.startWave();
        run(game, 1);
        game.build(SPEAR, GRASS_BY_START);
        game.update(STEP);

        Croc leader = game.crocs().getFirst();
        Croc follower = game.crocs().getLast();
        assertEquals(leader.maxHp() - damage(SPEAR), leader.hp());
        assertEquals(follower.maxHp(), follower.hp());
    }

    @Test
    void crocsOutOfRangeAreLeftAlone() {
        Game game = rich(one(SNAPPER));
        game.build(SPEAR, new Cell(8, 0));

        Croc croc = firstCroc(game);

        assertEquals(croc.maxHp(), croc.hp());
    }

    @Test
    void towersOnStiltsReachAFifthFurther() {
        for (boolean inWater : new boolean[] {false, true}) {
            Game game = rich(one(SNAPPER));
            Tower tower = game.build(SPEAR, new Cell(2, inWater ? 2 : 0)).orElseThrow();
            Croc croc = firstCroc(game);
            run(game, 0.5); // Now the croc is 1.65 tiles away, whichever side the tower is on.

            assertEquals(tower.stats().range() * (inWater ? 1.2 : 1), tower.range(), 1e-9);
            assertEquals(inWater, croc.hp() < croc.maxHp());
        }
    }

    @Test
    void towersKeepAttackingAtTheirPeriod() {
        Game game = rich(one(SALTIE));
        Tower tower = game.build(SPEAR, GRASS_BY_START).orElseThrow();
        Croc saltie = firstCroc(game);
        double hurtByOneStab = saltie.maxHp() - saltie.hp();

        run(game, tower.stats().period() * 0.9);
        assertEquals(hurtByOneStab, saltie.maxHp() - saltie.hp(), 1e-9);
        run(game, tower.stats().period() * 0.2);
        assertEquals(2 * hurtByOneStab, saltie.maxHp() - saltie.hp(), 1e-9);
    }

    @Test
    void armourSoftensHitsButHarpoonsIgnoreIt() {
        Game stabbed = rich(one(IRONBACK));
        stabbed.build(SPEAR, GRASS_BY_START);
        Croc croc = firstCroc(stabbed);
        assertEquals(croc.maxHp() - (damage(SPEAR) - IRONBACK.armour), croc.hp(), 1e-9);

        Game shot = rich(one(IRONBACK));
        shot.build(ARCHER, GRASS_BY_START);
        croc = firstCroc(shot);
        run(shot, 0.3);
        assertEquals(croc.maxHp() - 1, croc.hp(), 1e-9);

        Game speared = rich(one(IRONBACK));
        speared.build(HARPOON, GRASS_BY_START);
        croc = firstCroc(speared);
        run(speared, 0.5);
        assertEquals(croc.maxHp() - damage(HARPOON), croc.hp(), 1e-9);
    }

    @Test
    void everyHitHurtsAtLeastALittleThroughArmour() {
        Game game = rich(one(SALTIE));
        game.build(NET, GRASS_BY_START);
        Croc saltie = firstCroc(game);
        run(game, 0.5);

        assertTrue(damage(NET) <= SALTIE.armour, "test needs a hit weaker than the armour");
        assertEquals(saltie.maxHp() - 1, saltie.hp(), 1e-9);
    }

    @Test
    void netsSlowAndHurtEveryCrocTheyCatch() {
        Game game = rich(new Wave(List.of(new Group(SNAPPER, 2, 0.2, 0))));
        game.startWave();
        run(game, 0.5);
        game.build(NET, GRASS_BY_START);
        run(game, 0.5);

        for (Croc croc : game.crocs()) {
            assertTrue(croc.isSlowed());
            assertTrue(croc.hp() < croc.maxHp());
        }
    }

    @Test
    void slowedCrocsWalkMoreSlowlyAndThenRecover() {
        Game game = rich(one(SNAPPER));
        Tower net = game.build(NET, GRASS_BY_START).orElseThrow();
        Croc croc = firstCroc(game);
        run(game, 0.5);
        assertTrue(croc.isSlowed());
        game.sell(net);

        double before = croc.position().x();
        run(game, 0.5);
        double slowed = croc.position().x() - before;
        run(game, 3);
        assertFalse(croc.isSlowed());
        before = croc.position().x();
        run(game, 0.5);

        assertTrue(slowed < 0.7 * (croc.position().x() - before));
    }

    @Test
    void fireBurnsEveryCrocAroundItWithoutSlowingThem() {
        Game game = rich(new Wave(List.of(new Group(SNAPPER, 3, 0.2, 0))));
        game.startWave();
        run(game, 0.6);
        List<Croc> crocs = List.copyOf(game.crocs());
        assertEquals(3, crocs.size());
        game.build(FIRE, GRASS_BY_START);
        game.update(STEP);

        for (Croc croc : crocs) {
            assertEquals(croc.maxHp() - damage(FIRE), croc.hp(), 1e-9);
            assertFalse(croc.isSlowed());
        }
    }

    @Test
    void fireOnStiltsBurnsCrocsInItsWholeRange() {
        Game game = rich(one(SNAPPER));
        Tower fire = game.build(FIRE, new Cell(2, 2)).orElseThrow();
        Croc croc = firstCroc(game);
        run(game, 0.5);

        assertTrue(fire.position().distanceTo(croc.position()) > fire.stats().range(), "test needs a croc that only stilts can reach");
        assertTrue(croc.hp() < croc.maxHp());
    }

    @Test
    void areaAttacksSpareCrocsFurtherAway() {
        for (TowerType type : List.of(FIRE, NET)) {
            Game game = rich(new Wave(List.of(new Group(SNAPPER, 2, 2, 0))));
            game.startWave();
            run(game, 2.5);
            game.build(type, GRASS_BY_START);
            run(game, 0.5);

            Croc leader = game.crocs().getFirst();
            Croc follower = game.crocs().getLast();
            assertEquals(leader.maxHp(), leader.hp(), type.name());
            assertTrue(follower.hp() < follower.maxHp(), type.name());
        }
    }

    @Test
    void spearsAndFireCannotReachSwimmers() {
        for (TowerType type : TowerType.values()) {
            Game game = new Game(BANK, List.of(one(GHARIAL)), RICH);
            game.build(type, new Cell(1, 1));
            Croc swimmer = firstCroc(game);
            run(game, 0.5);

            assertEquals(type != SPEAR && type != FIRE, swimmer.hp() < swimmer.maxHp(), type.name());
        }
    }

    @Test
    void fireBurnsWalkersButNotTheSwimmersNextToThem() {
        Game game = new Game(BANK, List.of(new Wave(List.of(new Group(SNAPPER, 1, 0, 0), new Group(GHARIAL, 1, 0, 0)))), RICH);
        game.startWave();
        run(game, 0.3);
        List<Croc> crocs = List.copyOf(game.crocs()); // Whoever is beaten leaves the game's own list.
        assertEquals(2, crocs.size());
        Tower fire = game.build(FIRE, new Cell(1, 1)).orElseThrow();
        game.update(STEP);

        for (Croc croc : crocs) {
            assertTrue(fire.position().distanceTo(croc.position()) < fire.range(), "test needs both in range");
            assertEquals(croc.type() == SNAPPER, croc.hp() < croc.maxHp(), croc.type().name());
        }
    }

    @Test
    void eventsReportWhatHappenedOnlyOnce() {
        Game game = rich(one(DASHER));
        for (int col = 1; col < 6; col++) {
            game.build(SPEAR, new Cell(col, 0));
        }

        play(game);

        List<GameEvent> events = game.drainEvents();
        assertTrue(events.stream().anyMatch(e -> e instanceof GameEvent.Hit(var by, _, _) && by == SPEAR));
        assertEquals(1, events.stream().filter(GameEvent.Beaten.class::isInstance).count());
        assertTrue(game.drainEvents().isEmpty());
    }

    // --- Helpers -----------------------------------------------------------------------------------------

    private static Game rich(Wave... waves) {
        return new Game(LANE, List.of(waves), RICH);
    }

    private static Wave one(CrocType type) {
        return new Wave(List.of(new Group(type, 1, 0, 0)));
    }

    private static double damage(TowerType type) {
        return type.stats(1).damage();
    }

    private static List<CrocType> types(Game game) {
        return game.crocs().stream().map(Croc::type).toList();
    }

    private static void run(Game game, double seconds) {
        for (double t = 0; t < seconds; t += STEP) {
            game.update(STEP);
        }
    }

    /// Starts the wave and returns its first croc after a single step.
    private static Croc firstCroc(Game game) {
        game.startWave();
        game.update(STEP);
        return game.crocs().getFirst();
    }

    /// Starts the wave and runs it to its end.
    private static void play(Game game) {
        game.startWave();
        for (int step = 0; game.phase() == Phase.WAVE && step < 100_000; step++) {
            game.update(STEP);
        }
    }
}
