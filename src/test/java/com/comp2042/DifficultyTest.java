package com.comp2042;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DifficultyTest {

    @Test
    void speedsMatchTheDesign() {
        assertEquals(5.5, Difficulty.EASY.getSpeed());
        assertEquals(8.5, Difficulty.NORMAL.getSpeed());
        assertEquals(13.0, Difficulty.HARD.getSpeed());
    }

    @Test
    void noDifficultyLetsTheSnakeWrapByDefault() {
        for (Difficulty difficulty : Difficulty.values()) {
            assertFalse(difficulty.wrapsAround());
        }
    }

    @Test
    void everyDifficultyHasASpawnTableAndLabel() {
        for (Difficulty difficulty : Difficulty.values()) {
            assertNotNull(difficulty.getSpawnTable());
            assertNotNull(difficulty.getLabel());
        }
    }

    @Test
    void labelsAreReadable() {
        assertEquals("Easy", Difficulty.EASY.getLabel());
        assertEquals("Normal", Difficulty.NORMAL.getLabel());
        assertEquals("Hard", Difficulty.HARD.getLabel());
    }
}
