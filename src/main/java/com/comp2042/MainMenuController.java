package com.comp2042;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Handles level selection and opens a new round from the JavaFX main menu. */
public class MainMenuController {

    /** Selector for the available levels, injected by the FXML loader. */
    @FXML
    private ChoiceBox<Level> levelChoice;

    /** Manages the menu and game windows for this application. */
    private final ViewManager viewManager = Main.getViewManager();

    /** Creates the controller instance used by the FXML loader. */
    public MainMenuController() {
    }

    /** Populates the level selector after FXML injection and selects Classic by default. */
    @FXML
    private void initialize() {
        levelChoice.getItems().setAll(Level.values());
        levelChoice.setValue(Level.CLASSIC);
    }

    /** Opens a game window for the selected level and closes the main menu. */
    @FXML
    public void handleStart() {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        gameStage.setScene(createGameScene(gameStage, levelChoice.getValue()));
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    /**
     * Initializes a round, lays out its board and score panel, and connects the keyboard controls.
     *
     * @param gameStage window that displays the game and stops its animation when hidden
     * @param level selected level that supplies the starting layout and goal
     * @return assembled scene for the new round
     */
    private Scene createGameScene(Stage gameStage, Level level) {
        Game game = new Game(level);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        obstacle.reset(level);
        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder());
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        GameView gameView = new GameView(game);
        GameController controller = new GameController(snek, coin, game, gameView, obstacle, gameStage);

        gameView.makeScene(snek, coin, obstacle);
        StackPane board = new StackPane(gameView.gridCanvas, gameView.gameOverLabel, gameView.gameWonLabel);
        BorderPane gamePane = new BorderPane(board);
        gamePane.setTop(gameView.getHud());
        Scene gameScene = new Scene(gamePane);
        gameScene.getStylesheets().add("resources/views/styling.css");
        gameScene.addEventFilter(KeyEvent.KEY_PRESSED, controller::handle);
        gameStage.setOnHidden(event -> controller.stopAnimation());
        return gameScene;
    }

    /** {@return the manager for the main menu and game windows} */
    public ViewManager getViewManager() {
        return viewManager;
    }

}
