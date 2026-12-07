package com.comp2042;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.awt.Point;
import java.io.IOException;
import java.util.List;

/** Handles level selection and opens a new round from the JavaFX main menu. */
public class MainMenuController {

    /** Selector for the available levels, injected by the FXML loader. */
    @FXML
    private ChoiceBox<Level> levelChoice;
    /** Selector for snake artwork. */
    @FXML private ChoiceBox<Appearance.SnakeStyle> snakeChoice;
    /** Selector for obstacle artwork. */
    @FXML private ChoiceBox<Appearance.WallStyle> wallChoice;
    /** Selector for floor artwork. */
    @FXML private ChoiceBox<Appearance.FloorStyle> floorChoice;
    /** Sample board shown next to the selectors. */
    @FXML private Canvas artPreview;
    /** Stationary pose with two bends for the menu sample. */
    private final Snake sample = new Snake(12, 8, false);
    /** Wall positions used only in the menu sample. */
    private final List<Point> sampleWalls = List.of(new Point(9, 1), new Point(9, 2),
            new Point(9, 3), new Point(3, 6), new Point(4, 6), new Point(5, 6));
    /** Selected snake renderer for the sample. */
    private SnakeArtwork sampleArt;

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
        snakeChoice.getItems().setAll(Appearance.SnakeStyle.values());
        wallChoice.getItems().setAll(Appearance.WallStyle.values());
        floorChoice.getItems().setAll(Appearance.FloorStyle.values());
        snakeChoice.setValue(Appearance.DEFAULT.snake());
        wallChoice.setValue(Appearance.DEFAULT.walls());
        floorChoice.setValue(Appearance.DEFAULT.floor());
        for (Direction step : List.of(Direction.LEFT, Direction.LEFT, Direction.LEFT, Direction.UP,
                Direction.UP, Direction.RIGHT, Direction.RIGHT)) {
            sample.move(step, step.stepFrom(sample.getHead()), List.of());
        }
        sampleArt = new SnakeArtwork(12, 8, snakeChoice.getValue());
        snakeChoice.valueProperty().addListener((property, oldStyle, style) -> {
            sampleArt = new SnakeArtwork(12, 8, style);
            drawPreview();
        });
        wallChoice.valueProperty().addListener((property, oldStyle, style) -> drawPreview());
        floorChoice.valueProperty().addListener((property, oldStyle, style) -> drawPreview());
        drawPreview();
    }

    /** Uses the gameplay renderers to preview all three selected styles together. */
    private void drawPreview() {
        var gc = artPreview.getGraphicsContext2D();
        double cell = artPreview.getWidth() / 12;
        BoardArtwork.drawBackground(gc, 12, 8, cell, floorChoice.getValue());
        BoardArtwork.drawWalls(gc, sampleWalls, cell, wallChoice.getValue());
        sampleArt.draw(gc, sample, null, 0, false, cell);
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
     * Opens the player guide above the main menu.
     * @throws IOException if the bundled guide cannot be loaded
     */
    @FXML
    private void handleHowToPlay() throws IOException {
        Dialog<ButtonType> guide = new Dialog<>();
        guide.setTitle("How to Play");
        guide.initOwner(viewManager.getPrimaryStage());
        guide.initModality(Modality.WINDOW_MODAL);
        guide.setDialogPane(FXMLLoader.load(Main.class.getResource("/resources/views/HowToPlay.fxml")));
        guide.show();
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

        GameView gameView = new GameView(game, new Appearance(snakeChoice.getValue(), wallChoice.getValue(), floorChoice.getValue()));
        GameController controller = new GameController(snek, coin, game, gameView, obstacle, gameStage);

        StackPane board = gameView.makeBoard(snek, coin, obstacle);
        BorderPane gamePane = new BorderPane(board);
        gamePane.setTop(gameView.getHud());
        Scene gameScene = new Scene(gamePane);
        gameScene.getStylesheets().add("resources/views/styling.css");
        gameScene.addEventFilter(KeyEvent.KEY_PRESSED, controller::handle);
        gameScene.addEventFilter(KeyEvent.KEY_RELEASED, controller::handleKeyRelease);
        gameStage.setOnHidden(event -> controller.stopAnimation());
        return gameScene;
    }

    /** {@return the manager for the main menu and game windows} */
    public ViewManager getViewManager() {
        return viewManager;
    }

}
