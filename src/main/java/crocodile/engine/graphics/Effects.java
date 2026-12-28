package crocodile.engine.graphics;

import java.util.ArrayList;
import java.util.List;

/// Drawings that show for a short time and then go away.
public final class Effects {

    private final List<Effect> effects;
    private double time;

    public Effects() {
        this.effects = new ArrayList<>();
    }

    /// Starts an effect that runs for this many seconds.
    public void add(double seconds, Painter painter) {
        this.effects.add(new Effect(this.time, seconds, painter));
    }

    /// Draws the running effects and drops the finished ones.
    public void paint(Renderer renderer, double time) {
        this.time = time;
        this.effects.removeIf(effect -> time > effect.start() + effect.seconds());
        for (Effect effect : this.effects) {
            effect.painter().paint(renderer, (time - effect.start()) / effect.seconds());
        }
    }

}
