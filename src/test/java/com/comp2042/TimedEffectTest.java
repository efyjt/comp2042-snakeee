package com.comp2042;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimedEffectTest {

    @Test
    void isInactiveUntilStarted() {
        TimedEffect effect = new TimedEffect(2);
        assertFalse(effect.isActive());
        assertEquals(0, effect.getRemaining());
    }

    @Test
    void lastsForExactlyTheGivenNumberOfCoins() {
        TimedEffect effect = new TimedEffect(2);
        effect.start();
        assertTrue(effect.isActive());

        assertFalse(effect.tick());   // 1st coin after the power-up: still running
        assertTrue(effect.isActive());

        assertTrue(effect.tick());    // 2nd coin: expires on this call
        assertFalse(effect.isActive());
    }

    @Test
    void tickingAnInactiveEffectDoesNothing() {
        TimedEffect effect = new TimedEffect(2);
        assertFalse(effect.tick());
        assertFalse(effect.isActive());
    }

    @Test
    void expiryIsReportedOnlyOnce() {
        TimedEffect effect = new TimedEffect(1);
        effect.start();
        assertTrue(effect.tick());
        assertFalse(effect.tick());
    }

    @Test
    void startingAgainRefreshesTheDuration() {
        TimedEffect effect = new TimedEffect(2);
        effect.start();
        effect.tick();
        assertEquals(1, effect.getRemaining());

        effect.start();
        assertEquals(2, effect.getRemaining());
    }

    @Test
    void cancelStopsTheEffectWithoutExpiring() {
        TimedEffect effect = new TimedEffect(2);
        effect.start();
        effect.cancel();
        assertFalse(effect.isActive());
        assertFalse(effect.tick());
    }

    @Test
    void durationBelowOneIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TimedEffect(0));
        assertThrows(IllegalArgumentException.class, () -> new TimedEffect(-3));
    }
}
