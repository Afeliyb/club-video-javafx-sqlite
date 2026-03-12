package com.clubvideo;

import javafx.application.Application;
import com.clubvideo.util.ThemeManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Point d'entrée principal de l'application VideoClub Pro.
 * Projet POO Java — HIT-T Formation
 */
public class MainApp extends Application {

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/com/clubvideo/fxml/login.fxml")
        );
        Scene scene = new Scene(loader.load(), 960, 600);
        scene.getStylesheets().add(
            getClass().getResource("/com/clubvideo/css/style.css").toExternalForm()
        );

        ThemeManager.register(scene);
        stage.setTitle("VideoClub Pro — Connexion");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    /**
     * Ouvre la fenêtre principale après connexion réussie.
     */
    public static void openMainWindow(String username, String role) throws Exception {
        FXMLLoader loader = new FXMLLoader(
            MainApp.class.getResource("/com/clubvideo/fxml/main.fxml")
        );
        Scene scene = new Scene(loader.load(), 1280, 760);
        scene.getStylesheets().add(
            MainApp.class.getResource("/com/clubvideo/css/style.css").toExternalForm()
        );

        // Passer les infos utilisateur au contrôleur principal
        com.clubvideo.controller.MainController ctrl = loader.getController();
        ctrl.initUser(username, role);

        ThemeManager.register(scene);
        primaryStage.setTitle("VideoClub Pro — " + username);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Retourne à la fenêtre de connexion (déconnexion).
     */
    public static void openLoginWindow() throws Exception {
        FXMLLoader loader = new FXMLLoader(
            MainApp.class.getResource("/com/clubvideo/fxml/login.fxml")
        );
        Scene scene = new Scene(loader.load(), 960, 600);
        scene.getStylesheets().add(
            MainApp.class.getResource("/com/clubvideo/css/style.css").toExternalForm()
        );
        ThemeManager.register(scene);
        primaryStage.setTitle("VideoClub Pro — Connexion");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
    }

}