package com.comp2042;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Relative spawn weights for each coin type. A coin's chance is its weight
 * divided by the total of all weights, so (8, 1, 1, 1, 1) means 8/12 normal
 * and 1/12 for each other coin.
 */
public class CoinSpawnTable {
    private final Map<CoinType, Integer> weights = new EnumMap<>(CoinType.class);
    private final int total;

    /**
     * @param normal  weight of the plain red coin
     * @param gold    weight of the gold coin
     * @param rainbow weight of the rainbow coin
     * @param blue    weight of the blue coin
     * @param silver  weight of the silver coin
     * @throws IllegalArgumentException if a weight is negative or all weights are zero
     */
    public CoinSpawnTable(int normal, int gold, int rainbow, int blue, int silver) {
        weights.put(CoinType.NORMAL, normal);
        weights.put(CoinType.GOLD, gold);
        weights.put(CoinType.RAINBOW, rainbow);
        weights.put(CoinType.BLUE, blue);
        weights.put(CoinType.SILVER, silver);

        int sum = 0;
        for (int weight : weights.values()) {
            if (weight < 0) {
                throw new IllegalArgumentException("Weights cannot be negative");
            }
            sum += weight;
        }
        if (sum == 0) {
            throw new IllegalArgumentException("At least one weight must be above zero");
        }
        total = sum;
    }

    /** @return the weight configured for the given coin type */
    public int getWeight(CoinType type) {
        return weights.get(type);
    }

    /**
     * Picks the next coin type at random.
     * When silver is not allowed (obstacles are still on the board), its weight is
     * given to the normal coin, so the other coins keep exactly the same chance.
     *
     * @param random        source of randomness
     * @param silverAllowed false while a silver coin's obstacles are still active
     * @return the chosen coin type
     */
    public CoinType pick(Random random, boolean silverAllowed) {
        int roll = random.nextInt(total);
        for (CoinType type : CoinType.values()) {
            int weight = effectiveWeight(type, silverAllowed);
            if (roll < weight) {
                return type;
            }
            roll -= weight;
        }
        throw new IllegalStateException("Roll was outside the weight total");
    }

    private int effectiveWeight(CoinType type, boolean silverAllowed) {
        if (!silverAllowed && type == CoinType.SILVER) {
            return 0;
        }
        if (!silverAllowed && type == CoinType.NORMAL) {
            return weights.get(CoinType.NORMAL) + weights.get(CoinType.SILVER);
        }
        return weights.get(type);
    }
}
