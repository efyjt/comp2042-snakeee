package com.comp2042;

/**
 * The selectable difficulty levels. To change how a level plays, edit its line:
 * label, speed (ticks per second), whether the snake can wrap around the
 * walls all the time, and the coin spawn weights (normal, gold, rainbow, blue, silver).
 */
public enum Difficulty {
    EASY("Easy", 5.5, false, new CoinSpawnTable(8, 3, 1, 1, 0)),
    NORMAL("Normal", 8.5, false, new CoinSpawnTable(8, 1, 1, 1, 1)),
    HARD("Hard", 13, false, new CoinSpawnTable(8, 0, 1, 1, 3));

    private final String label;
    private final double speed;
    private final boolean wrapsAround;
    private final CoinSpawnTable spawnTable;

    Difficulty(String label, double speed, boolean wrapsAround, CoinSpawnTable spawnTable) {
        this.label = label;
        this.speed = speed;
        this.wrapsAround = wrapsAround;
        this.spawnTable = spawnTable;
    }

    /** @return the name shown to the player */
    public String getLabel() { return label; }

    /** @return the base game speed in ticks per second */
    public double getSpeed() { return speed; }

    /** @return true if the snake can always wrap around the walls on this level */
    public boolean wrapsAround() { return wrapsAround; }

    /** @return the coin spawn weights for this level */
    public CoinSpawnTable getSpawnTable() { return spawnTable; }
}
