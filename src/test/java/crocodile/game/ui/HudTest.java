package crocodile.game.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HudTest {
    @Test
    void gainMatchesTheRoundedNumbersThePlayerSees() {
        assertEquals("+53", Hud.gain(52, 105));
        assertEquals("+0.1", Hud.gain(1.65, 1.8)); // Shown as 1.7 and 1.8.
    }

    @Test
    void countsDownTheWavesUntilTheBabyIsBorn() {
        assertEquals("Baby due in 15 waves", Hud.babyNews(15));
        assertEquals("Baby due in 2 waves", Hud.babyNews(2));
        assertEquals("The baby is coming!", Hud.babyNews(1));
        assertEquals("The baby is here!", Hud.babyNews(0));
    }

    @Test
    void aGainTooSmallToSeeIsLeftOut() {
        assertEquals("", Hud.gain(1 / 1.05, 1)); // Both shown as 1.
        assertEquals("", Hud.gain(1.5, 1.5));
    }
}
