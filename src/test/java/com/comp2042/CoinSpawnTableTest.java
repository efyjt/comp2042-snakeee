package com.comp2042;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CoinSpawnTableTest {

    /** A Random that always returns the same roll, so picks are predictable. */
    private static Random fixedRoll(int roll) {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                return roll;
            }
        };
    }

    private static int count(CoinSpawnTable table, CoinType wanted, int total, boolean silverAllowed) {
        int found = 0;
        for (int roll = 0; roll < total; roll++) {
            if (table.pick(fixedRoll(roll), silverAllowed) == wanted) {
                found++;
            }
        }
        return found;
    }

    @Test
    void rollsMapToCoinTypesInOrder() {
        CoinSpawnTable table = new CoinSpawnTable(8, 1, 1, 1, 1);
        for (int roll = 0; roll <= 7; roll++) {
            assertEquals(CoinType.NORMAL, table.pick(fixedRoll(roll), true));
        }
        assertEquals(CoinType.GOLD, table.pick(fixedRoll(8), true));
        assertEquals(CoinType.RAINBOW, table.pick(fixedRoll(9), true));
        assertEquals(CoinType.BLUE, table.pick(fixedRoll(10), true));
        assertEquals(CoinType.SILVER, table.pick(fixedRoll(11), true));
    }

    @Test
    void silverNeverSpawnsWhileItsObstaclesAreActive() {
        CoinSpawnTable table = new CoinSpawnTable(8, 1, 1, 1, 1);
        assertEquals(0, count(table, CoinType.SILVER, 12, false));
    }

    @Test
    void blockedSilverWeightGoesToNormalSoOtherCoinsKeepTheirChance() {
        CoinSpawnTable table = new CoinSpawnTable(8, 1, 1, 1, 1);
        assertEquals(9, count(table, CoinType.NORMAL, 12, false));
        assertEquals(1, count(table, CoinType.GOLD, 12, false));
        assertEquals(1, count(table, CoinType.RAINBOW, 12, false));
        assertEquals(1, count(table, CoinType.BLUE, 12, false));
    }

    @Test
    void weightsControlTheChances() {
        CoinSpawnTable table = new CoinSpawnTable(0, 0, 0, 0, 5);
        assertEquals(CoinType.SILVER, table.pick(fixedRoll(0), true));
        assertEquals(CoinType.SILVER, table.pick(fixedRoll(4), true));
        // with silver blocked, its weight becomes normal weight
        assertEquals(CoinType.NORMAL, table.pick(fixedRoll(4), false));
    }

    @Test
    void getWeightReturnsTheConfiguredValue() {
        CoinSpawnTable table = new CoinSpawnTable(8, 2, 3, 4, 5);
        assertEquals(8, table.getWeight(CoinType.NORMAL));
        assertEquals(2, table.getWeight(CoinType.GOLD));
        assertEquals(3, table.getWeight(CoinType.RAINBOW));
        assertEquals(4, table.getWeight(CoinType.BLUE));
        assertEquals(5, table.getWeight(CoinType.SILVER));
    }

    @Test
    void invalidWeightsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new CoinSpawnTable(0, 0, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new CoinSpawnTable(8, -1, 1, 1, 1));
    }
}
