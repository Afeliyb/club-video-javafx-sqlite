package com.clubvideo.controller;

import com.clubvideo.MainApp;
import com.clubvideo.dao.UtilisateurDAO;
import com.clubvideo.model.Utilisateur;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Contrôleur de la page de connexion.
 */
public class LoginController {

    @FXML private TextField     loginField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;
    @FXML private Button        loginButton;
    @FXML private VBox          cardBox;

    @FXML
    public void initialize() {
        // Animation d'entrée de la carte
        cardBox.setOpacity(0);
        cardBox.setTranslateY(30);
        FadeTransition ft = new FadeTransition(Duration.millis(600), cardBox);
        ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(600), cardBox);
        tt.setToY(0);
        tt.setInterpolator(Interpolator.EASE_OUT);
        new ParallelTransition(ft, tt).play();

        // Enter sur le champ password déclenche le login
        passwordField.setOnAction(e -> handleLogin());
        loginField.setOnAction(e -> passwordField.requestFocus());

        // Effacer l'erreur quand on recommence à taper
        loginField.textProperty().addListener((o,a,b) -> errorLabel.setText(""));
        passwordField.textProperty().addListener((o,a,b) -> errorLabel.setText(""));
    }

    @FXML
    private void handleLogin() {
        String login = loginField.getText().trim();
        String mdp   = passwordField.getText();

        if (login.isEmpty() || mdp.isEmpty()) {
            showError("Veuillez remplir tous les champs.");
            return;
        }

        try {
            UtilisateurDAO dao = new UtilisateurDAO();
            Utilisateur user = dao.authentifier(login, mdp);

            if (user != null) {
                MainApp.openMainWindow(user.getLogin(), user.getRole());
            } else {
                shakeCard();
                showError("Identifiant ou mot de passe incorrect.");
                passwordField.clear();
                passwordField.requestFocus();
            }
        } catch (Exception e) {
            showError("Erreur de connexion : " + e.getMessage());
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        FadeTransition ft = new FadeTransition(Duration.millis(300), errorLabel);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }

    private void shakeCard() {
        TranslateTransition shake = new TranslateTransition(Duration.millis(60), cardBox);
        shake.setByX(12);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.play();
    }
}
