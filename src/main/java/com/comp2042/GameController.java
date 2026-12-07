package com.comp2042;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;

public class GameController {
    /** How many coins must be eaten after a power-up coin before its effect ends. */
    private static final int EFFECT_DURATION_COINS = 2;

    private Snake snake;
    private Coin coin;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private String coinSoundPath = "resources/views/res/coinSound.wav";
    private Obstacle obstacle;
    private final Random random = new Random();

    private final TimedEffect rainbowEffect = new TimedEffect(EFFECT_DURATION_COINS);
    private final TimedEffect blueEffect = new TimedEffect(EFFECT_DURATION_COINS);
    private final TimedEffect silverEffect = new TimedEffect(EFFECT_DURATION_COINS);
    private double rainbowSpeedBonus = 0;

    public static KeyCode key = KeyCode.LEFT;
    public static KeyCode lastKey = KeyCode.LEFT;
    private boolean keyPressed = false;
    private boolean paused = false;

    public GameController(Snake snake, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this.snake = snake;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;

        this.obstacle = obstacle;
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
        if (snake.getDead()) {
            return;
        } else {

            if (key.equals(KeyCode.LEFT)) {
                snake.move('L');
            } else if (key.equals(KeyCode.RIGHT)) {
                snake.move('R');
            } else if (key.equals(KeyCode.UP)) {
                snake.move('U');
            } else if (key.equals(KeyCode.DOWN)) {
                snake.move('D');
            }

            if (!snake.getDead() && snake.ateCoin(coin)) {
                powerCoin();
                game.incScore();
                if (game.gameWon()) {
                    gameView.drawGrid(coin, snake, obstacle, gameView.gc, false, 0);
                    return;
                }
                newCoin();
            }

            keyPressed = false;

            if (!snake.getDead() || snake.hitSelf()) {
                gameView.drawGrid(coin, snake, obstacle, gameView.gc, false, 0);
            }

            gameView.gameWon();
            gameView.gameOver(snake);
            gameView.updateScoreLabel();
        }
    }));

    public void handle(KeyEvent event) {
        KeyCode code = toArrowKey(event.getCode());

        if (code.isArrowKey()) {
            boolean running = animation.getStatus() == Animation.Status.RUNNING;
            if (!keyPressed && valKey(code)) {
                lastKey = key;
                key = code;
                keyPressed = true;
                paused = false;
                gameView.turnDir(snake);
                animation.play();
            } else if (keyPressed && !running) {
                animation.play();
                paused = false;
            }
        }

        if (event.getCode().equals(KeyCode.P)) {
            if (animation.getStatus() == Animation.Status.RUNNING) {
                animation.stop();
                paused = true;
            } else if (paused) {
                animation.play();
                paused = false;
            }
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
            gameView.scoreLabel.setText("Score: " + game.getScorePoints());
        }

        if (event.getCode() == KeyCode.F11) {
            boolean goFullscreen = !stage.isFullScreen();

            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.setFullScreenExitHint("Press F11 to exit full screen");

            gameView.scaleToFullscreen(goFullscreen, stage, obstacle, snake, coin);
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            MainMenuController mainMenuController = new MainMenuController();
            mainMenuController.getViewManager().getPrimaryStage().show();
            mainMenuController.getViewManager().getGameStage().close();
        }
    }

    private static KeyCode toArrowKey(KeyCode code) {
        return switch (code) {
            case W -> KeyCode.UP;
            case A -> KeyCode.LEFT;
            case S -> KeyCode.DOWN;
            case D -> KeyCode.RIGHT;
            default -> code;
        };
    }

    private boolean valKey(KeyCode key) {
        if (!key.isArrowKey()) return false;
        else {
            if (key.equals(KeyCode.LEFT)) if (!this.key.equals(KeyCode.RIGHT)) return true;
            if (key.equals(KeyCode.RIGHT)) if (!this.key.equals(KeyCode.LEFT)) return true;
            if (key.equals(KeyCode.DOWN)) if (!this.key.equals(KeyCode.UP)) return true;
            if (key.equals(KeyCode.UP)) return !this.key.equals(KeyCode.DOWN);
            return false;
        }
    }

    public void reset() {

        animation.jumpTo(Duration.ZERO);
        animation.stop();

        snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);

        rainbowEffect.cancel();
        blueEffect.cancel();
        silverEffect.cancel();
        rainbowSpeedBonus = 0;
        updateSpeed();

        key = KeyCode.LEFT;
        keyPressed = false;
        paused = false;
        game.resetScore();
        obstacle.reset();

        gameView.gameWon();
        gameView.gameOver(snake);
        gameView.updateScoreLabel();

        gameView.drawGrid(coin, snake, obstacle, gameView.gc, false, 0);
    }

    /** Called when the snake eats a coin: ends expired effects, starts this coin's effect, adds points. */
    private void powerCoin() {
        tickEffects();
        startEffectOf(coin);
        updateSpeed();
        game.addPoints(coin.getPoints());
    }

    /** Counts the eaten coin against every running effect and undoes the ones that run out. */
    private void tickEffects() {
        rainbowEffect.tick();
        if (blueEffect.tick()) {
            snake.ignoreBorders(false);
        }
        if (silverEffect.tick()) {
            obstacle.reset();
            game.setBlockedCells(0);
        }
    }

    private void startEffectOf(Coin eaten) {
        if (eaten instanceof RainbowCoin rainbow) {
            rainbowSpeedBonus = rainbow.getSpeedBonus();
            rainbowEffect.start();
        } else if (eaten instanceof BlueCoin) {
            snake.ignoreBorders(true);
            blueEffect.start();
        } else if (eaten instanceof SilverCoin) {
            obstacle.newObstacles(snake, eaten, random.nextInt(game.getWidth() * game.getHeight() / 20) + 3);
            game.setBlockedCells(obstacle.getObstacles().size());
            silverEffect.start();
        }
    }

    private void updateSpeed() {
        double speed = game.getSpeed();
        if (rainbowEffect.isActive()) {
            speed += rainbowSpeedBonus;
        }
        animation.setRate(speed);
    }

    private void newCoin() {
        CoinType type = CoinType.NORMAL;
        if (game.isPowerUp()) {
            boolean silverAllowed = obstacle.getObstacles().isEmpty();
            type = game.getDifficulty().getSpawnTable().pick(random, silverAllowed);
        }
        coin = type.create(game.getWidth(), game.getHeight(), snake, obstacle);
    }
}