package com.comp2042;

/** The kinds of coin that can spawn, and a factory for creating each one. */
public enum CoinType {
    NORMAL,
    GOLD,
    RAINBOW,
    BLUE,
    SILVER;

    /**
     * Creates a coin of this type on a free cell.
     *
     * @param width    grid width in cells
     * @param height   grid height in cells
     * @param snake    the snake the coin must not spawn on
     * @param obstacle the obstacles the coin must not spawn on
     * @return the new coin
     */
    public Coin create(int width, int height, Snake snake, Obstacle obstacle) {
        return switch (this) {
            case NORMAL -> new Coin(width, height, snake, obstacle);
            case GOLD -> new GoldCoin(width, height, snake, obstacle);
            case RAINBOW -> new RainbowCoin(width, height, snake, obstacle);
            case BLUE -> new BlueCoin(width, height, snake, obstacle);
            case SILVER -> new SilverCoin(width, height, snake, obstacle);
        };
    }
}
