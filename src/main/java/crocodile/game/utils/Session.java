package crocodile.game.utils;

import crocodile.game.Game;
import crocodile.game.sprite.tower.Tower;
import crocodile.game.sprite.tower.TowerType;

/// A game plus what the player is doing with it: what they are placing or have
/// selected, and how fast it runs.
public final class Session {

    private static final int MAX_SPEED = 3;
    private static final double MESSAGE_SECONDS = 2;

    private Game game;
    private boolean onTitle;
    private boolean paused;
    private int speed;
    private TowerType placing;
    private Tower selected;
    private String message;
    private double messageLeft;

    public Session() {
        this.game = new Game();
        this.onTitle = true;
        this.speed = 1;
        this.message = "";
    }

    /// Leaves the title or end screen for a new game.
    public void play() {
        this.game = new Game();
        this.onTitle = false;
        this.paused = false;
        this.speed = 1;
        this.messageLeft = 0;
        cancel();
    }

    public void update(double deltaTime) {
        this.messageLeft -= deltaTime;
        if (isPlaying() && !this.paused) {
            for (int i = 0; i < this.speed; i++) {
                this.game.update(deltaTime);
            }
        }
    }

    /// Starts placing a tower, or stops if that tower was already being placed.
    public void pick(TowerType type) {
        if (!isPlaying()) {
            return;
        }
        boolean putBack = this.placing == type;
        cancel();
        if (!putBack && canPay(type.cost)) {
            this.placing = type;
        }
    }

    public void clickTile(Cell cell) {
        if (!isPlaying()) {
            return;
        }
        if (this.placing == null) {
            this.selected = this.game.towerAt(cell).orElse(null);
        } else if (this.game.build(this.placing, cell).isPresent()) {
            this.placing = null;
        } else if (canPay(this.placing.cost)) {
            say("Towers need a free patch of grass or water");
        }
    }

    public void cancel() {
        this.placing = null;
        this.selected = null;
    }

    public void upgradeSelected() {
        if (this.selected != null && !this.selected.isMaxLevel() && canPay(this.selected.upgradeCost())) {
            this.game.upgrade(this.selected);
        }
    }

    public void sellSelected() {
        if (this.selected != null) {
            this.game.sell(this.selected);
            this.selected = null;
        }
    }

    public void startWave() {
        if (isPlaying()) {
            this.game.startWave();
        }
    }

    public void togglePause() {
        this.paused = isPlaying() && !this.paused;
    }

    public void cycleSpeed() {
        this.speed = this.speed % MAX_SPEED + 1;
    }

    private boolean canPay(int price) {
        if (this.game.coins() < price) {
            say("Not enough coins");
            return false;
        }
        return true;
    }

    private void say(String text) {
        this.message = text;
        this.messageLeft = MESSAGE_SECONDS;
    }

    public Game game() {
        return this.game;
    }

    public boolean isOnTitle() {
        return this.onTitle;
    }

    public boolean isPlaying() {
        return !this.onTitle && !this.game.isOver();
    }

    public boolean isPaused() {
        return this.paused;
    }

    public int speed() {
        return this.speed;
    }

    /// The tower about to be placed, or null.
    public TowerType placing() {
        return this.placing;
    }

    /// The tower whose details are shown, or null.
    public Tower selected() {
        return this.selected;
    }

    /// A short note for the player, or an empty string.
    public String message() {
        if (this.messageLeft > 0) {
            return this.message;
        }
        return this.paused ? "Paused. You can still build." : "";
    }
}
