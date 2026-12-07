package com.comp2042;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private static void eat(Game game, int coins) {
        for (int i = 0; i < coins; i++) {
            game.incScore();
        }
    }

    @Test
    void speedComesFromTheDifficulty() {
        assertEquals(5.5, new Game(20, 20, true, Difficulty.EASY).getSpeed());
        assertEquals(8.5, new Game(20, 20, true, Difficulty.NORMAL).getSpeed());
        assertEquals(13.0, new Game(20, 20, true, Difficulty.HARD).getSpeed());
    }

    @Test
    void wallsKillOnEveryDifficultyByDefault() {
        for (Difficulty difficulty : Difficulty.values()) {
            assertFalse(new Game(20, 20, true, difficulty).isNoBorder());
        }
    }

    @Test
    void exposesTheChosenDifficulty() {
        assertSame(Difficulty.HARD, new Game(20, 20, true, Difficulty.HARD).getDifficulty());
    }

    @Test
    void missingDifficultyIsRejected() {
        assertThrows(NullPointerException.class, () -> new Game(20, 20, true, null));
    }

    @Test
    void gameIsWonWhenTheBoardIsFull() {
        Game game = new Game(3, 3, true, Difficulty.NORMAL);   // 9 cells - 2 snake cells = 7 coins
        eat(game, 6);
        assertFalse(game.gameWon());
        eat(game, 1);
        assertTrue(game.gameWon());
    }

    @Test
    void obstaclesLowerTheWinTarget() {
        Game game = new Game(3, 3, true, Difficulty.NORMAL);
        game.setBlockedCells(2);
        eat(game, 5);
        assertTrue(game.gameWon());
    }

    @Test
    void removingObstaclesRestoresTheWinTarget() {
        Game game = new Game(3, 3, true, Difficulty.NORMAL);
        game.setBlockedCells(2);
        game.setBlockedCells(0);
        eat(game, 5);
        assertFalse(game.gameWon());
    }

    @Test
    void resetRestoresTheWinTargetAndScore() {
        Game game = new Game(3, 3, true, Difficulty.NORMAL);
        game.setBlockedCells(2);
        game.addPoints(15);
        game.resetScore();

        assertEquals(0, game.getScorePoints());
        eat(game, 5);
        assertFalse(game.gameWon());
        eat(game, 2);
        assertTrue(game.gameWon());
    }

    @Test
    void pointsAccumulate() {
        Game game = new Game(20, 20, true, Difficulty.NORMAL);
        game.addPoints(5);
        game.addPoints(15);
        assertEquals(20, game.getScorePoints());
    }
}
