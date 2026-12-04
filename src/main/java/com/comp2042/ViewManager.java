package com.comp2042;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

/** Creates and manages the JavaFX windows for the main menu and active game. */
public class ViewManager {

    /** Stage reserved for the main menu. */
    private Stage primaryStage = new Stage();

    /** Root pane loaded from the main menu FXML. */
    private AnchorPane root;

    /** Stage created for the current game session. */
    private Stage gameStage;

    /** Icon displayed on both application windows. */
    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /** Creates the window manager and its menu stage on the JavaFX application thread. */
    public ViewManager() {
    }

    /** Loads the main menu layout from FXML, configures its stage, and displays it. */
    public void initalizeMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            exception.printStackTrace();
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game " + Main.versionLabel());
        primaryStage.show();
    }

    /** {@return the stage reserved for the main menu} */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /** Creates a game stage and applies the window title, icon, and size policy. */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game " + Main.versionLabel());
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
    }

    /** {@return the most recent game stage, or {@code null} before {@link #initGameStage} is called} */
    public Stage getGameStage() {
        return gameStage;
    }
}
