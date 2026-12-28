package crocodile.engine.graphics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EffectsTest {
    private final Effects effects = new Effects();
    private final List<Double> drawn = new ArrayList<>();

    @Test
    void anEffectRunsFromZeroToOneAndThenGoesAway() {
        effects.add(2, (_, t) -> drawn.add(t));

        paintAt(0, 0.5, 2, 2.01);

        assertEquals(List.of(0.0, 0.25, 1.0), drawn);
    }

    @Test
    void anEffectStartsAtTheLastPaintedFrame() {
        paintAt(10);
        effects.add(2, (_, t) -> drawn.add(t));

        paintAt(11);

        assertEquals(List.of(0.5), drawn);
    }

    @Test
    void aFinishedEffectDoesNotStopTheOthers() {
        effects.add(1, (_, t) -> drawn.add(t));
        effects.add(4, (_, t) -> drawn.add(t));

        paintAt(2);

        assertEquals(List.of(0.5), drawn);
    }

    private void paintAt(double... times) {
        for (double time : times) {
            effects.paint(null, time); // These effects draw nothing, so they need no renderer.
        }
    }
}
