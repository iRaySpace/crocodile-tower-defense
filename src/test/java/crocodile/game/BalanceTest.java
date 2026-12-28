package crocodile.game;

import static crocodile.game.sprite.tower.TowerType.ARCHER;
import static crocodile.game.sprite.tower.TowerType.FIRE;
import static crocodile.game.sprite.tower.TowerType.HARPOON;
import static crocodile.game.sprite.tower.TowerType.NET;
import static crocodile.game.sprite.tower.TowerType.SPEAR;
import static org.junit.jupiter.api.Assertions.assertEquals;

import crocodile.game.sprite.tower.TowerType;
import crocodile.game.utils.Cell;
import crocodile.game.utils.Phase;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;
import org.junit.jupiter.api.Test;

/// Plays the real campaign to check that it can be lost and won.
class BalanceTest {
    private static final double STEP = 1 / 30.0;

    private record Order(TowerType type, Cell cell) {}

    /// Towers around the bridges, where one tile covers two or three stretches of the trail.
    private static final List<Order> SENSIBLE_DEFENCE = List.of(
        new Order(SPEAR, new Cell(5, 5)),
        new Order(SPEAR, new Cell(8, 5)),
        new Order(ARCHER, new Cell(6, 5)),
        new Order(FIRE, new Cell(4, 7)),
        new Order(ARCHER, new Cell(7, 5)),
        new Order(HARPOON, new Cell(9, 5)),
        new Order(NET, new Cell(6, 7)),
        new Order(FIRE, new Cell(3, 7)),
        new Order(SPEAR, new Cell(5, 7)),
        new Order(ARCHER, new Cell(10, 7)));

    @Test
    void doingNothingLoses() {
        assertEquals(Phase.LOST, playCampaign(List.of()).phase());
    }

    @Test
    void sensibleDefenceWins() {
        assertEquals(Phase.WON, playCampaign(SENSIBLE_DEFENCE).phase());
    }

    /// Builds the orders one by one as coins come in, then upgrades the towers in the same order.
    private static Game playCampaign(List<Order> defence) {
        Game game = new Game();
        Queue<Order> orders = new ArrayDeque<>(defence);
        while (!game.isOver()) {
            while (!orders.isEmpty() && game.build(orders.peek().type(), orders.peek().cell()).isPresent()) {
                orders.remove();
            }
            if (orders.isEmpty()) {
                game.towers().stream().filter(tower -> !tower.isMaxLevel()).findFirst().ifPresent(game::upgrade);
            }
            game.startWave();
            game.update(STEP);
        }
        return game;
    }
}
