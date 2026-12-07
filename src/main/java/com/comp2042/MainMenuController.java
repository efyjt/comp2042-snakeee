package com.comp2042;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final boolean POWER_UP = true;
    @FXML
    private ToggleButton easyButton;
    @FXML
    private ToggleButton normalButton;
    @FXML
    private ToggleButton hardButton;



    private Scene gameScene;

    private ViewManager viewManager = Main.getViewManager();

    /** Called by the FXML loader: groups the difficulty buttons and selects Normal. */
    @FXML
    private void initialize() {
                ToggleGroup group = new ToggleGroup();
                easyButton.setToggleGroup(group);
                normalButton.setToggleGroup(group);
                hardButton.setToggleGroup(group);
                normalButton.setSelected(true);

                        // Clicking the selected button again would leave nothing selected, so undo that.
                                group.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
                                        if (newToggle == null) {
                                                oldToggle.setSelected(true);
                                            }
                                    });
            }



    public void handleStart() {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        launchSnake(gameStage, selectedDifficulty());
        gameStage.setScene(gameScene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    private Difficulty selectedDifficulty() {
                if (easyButton.isSelected()) {
                        return Difficulty.EASY;
                    }
                if (hardButton.isSelected()) {
                        return Difficulty.HARD;
                    }
                return Difficulty.NORMAL;
            }

            private void launchSnake(Stage gameStage, Difficulty difficulty) {
                Game game = new Game(X_VALUE, Y_VALUE, POWER_UP, difficulty);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);




        GameView gameView = new GameView(game);
        GameController controller = new GameController(snek, coin, game, gameView, obstacle, gameStage);

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane, game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());

        gameScene.setOnKeyPressed(controller::handle);

        gameView.makeScene(gameScene, snek, coin);
        gamePane.getChildren().addAll(gameView.gridCanvas, gameView.gameOverLabel, gameView.gameWonLabel, gameView.scoreLabel, gameView.restartButton);
        gameView.restartButton.setOnAction(e -> controller.reset());
        gamePane.setPadding(new Insets(20));
        gamePane.setAlignment(gameView.gameOverLabel, Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.gameWonLabel, Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.scoreLabel, Pos.BOTTOM_CENTER);
    }

    public ViewManager getViewManager() {
        return viewManager;
    }

    public static int getGridWidth() {
        return X_VALUE;
    }

    public static int getGridHeight() {
        return Y_VALUE;
    }
}
