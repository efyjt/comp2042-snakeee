package com.comp2042;

/**
 * A temporary effect that lasts for a fixed number of eaten coins.
 * Call {@link #start()} when the power-up coin is eaten, and {@link #tick()}
 * every time a later coin is eaten.
 */
public class TimedEffect {
    private final int durationCoins;
    private int remaining = 0;

    /**
     * @param durationCoins how many coins must be eaten after the start before the effect ends
     * @throws IllegalArgumentException if durationCoins is less than 1
     */
    public TimedEffect(int durationCoins) {
        if (durationCoins < 1) {
            throw new IllegalArgumentException("Duration must be at least 1 coin: " + durationCoins);
        }
        this.durationCoins = durationCoins;
    }

    /** Starts the effect, or refreshes it to its full duration if it is already running. */
    public void start() {
        remaining = durationCoins;
    }

    /** @return true while the effect is running */
    public boolean isActive() {
        return remaining > 0;
    }

    /**
     * Counts one eaten coin against the effect.
     *
     * @return true only on the call that makes the effect expire
     */
    public boolean tick() {
        if (remaining == 0) {
            return false;
        }
        remaining--;
        return remaining == 0;
    }

    /** Stops the effect immediately without it counting as expired. */
    public void cancel() {
        remaining = 0;
    }

    /** @return how many more coins the effect will last */
    public int getRemaining() {
        return remaining;
    }
}
