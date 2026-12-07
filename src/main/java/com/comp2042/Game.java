package com.comp2042;

import javafx.scene.paint.Color;

import java.util.Objects;

public class Game {
    private Color color = Color.web("feffe4");
    private int width;
    private int height;
    private int score;
    private final int baseMaxScore;
    private int maxScore;
    private double multiplier;
    private int scorePoints;
    private final Difficulty difficulty;
    private boolean powerUp;

    public Game(int x, int y, boolean powerUp, Difficulty difficulty) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        this.powerUp = powerUp;
        width = x;
        height = y;
        baseMaxScore = x * y - 2;
        maxScore = baseMaxScore;

        if (height > 50) {
            multiplier = 10;
        } else {
            multiplier = 20;
        }
    }

    public boolean gameWon() {
        return score == maxScore;
    }

    public void incScore() {
        score++;
    }

    /**
     * Lowers the win target while obstacles block part of the board.
     * Pass 0 when the obstacles are removed.
     *
     * @param blocked number of cells currently blocked by obstacles
     */
    public void setBlockedCells(int blocked) {
        maxScore = baseMaxScore - blocked;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void resetScore() {
        score = 0;
        scorePoints = 0;
        maxScore = baseMaxScore;
    }

    public Color getColor() {
        return color;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void addPoints(int n) {
        scorePoints += n;
    }

    public int getScorePoints() {
        return scorePoints;
    }

    public boolean isPowerUp() {
        return powerUp;
    }

    public double getSpeed() {
        return difficulty.getSpeed();
    }

    public boolean isNoBorder() {
        return difficulty.wrapsAround();
    }

    /** @return the chosen difficulty */
    public Difficulty getDifficulty() {
        return difficulty;
    }
}
