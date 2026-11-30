package com.comp2042;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainMenuController {

    @FXML
    private ChoiceBox<Level> levelChoice;

    private final ViewManager viewManager = Main.getViewManager();

    @FXML
    private void initialize() {
        levelChoice.getItems().setAll(Level.values());
        levelChoice.setValue(Level.CLASSIC);
    }

    @FXML
    public void handleStart() {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        gameStage.setScene(createGameScene(gameStage, levelChoice.getValue()));
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    private Scene createGameScene(Stage gameStage, Level level) {
        Game game = new Game(level);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        obstacle.reset(level);
        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        GameView gameView = new GameView(game);
        GameController controller = new GameController(snek, coin, game, gameView, obstacle, gameStage);

        gameView.makeScene(snek, coin, obstacle);
        StackPane board = new StackPane(gameView.gridCanvas, gameView.gameOverLabel, gameView.gameWonLabel);
        BorderPane gamePane = new BorderPane(board);
        gamePane.setTop(gameView.getHud());
        Scene gameScene = new Scene(gamePane);
        gameScene.addEventFilter(KeyEvent.KEY_PRESSED, controller::handle);
        gameStage.setOnHidden(event -> controller.stopAnimation());
        return gameScene;
    }

    public ViewManager getViewManager() {
        return viewManager;
    }

}
