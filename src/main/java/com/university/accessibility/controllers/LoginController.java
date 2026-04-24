package com.university.accessibility.controllers;

import com.university.accessibility.models.User;
import com.university.accessibility.services.UserService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Contrôleur de l'écran de connexion.
 * Gère les interactions utilisateur sur la vue login.fxml.
 */
public class LoginController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    private final UserService userService = new UserService();

    /**
     * Initialise le contrôleur après le chargement du FXML.
     * Cacher le message d'erreur au départ.
     */
    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        // Permettre de se connecter en appuyant sur Entrée
        passwordField.setOnAction(event -> handleLogin());
    }

    /**
     * Appelé quand l'utilisateur clique sur le bouton "Se connecter".
     * Vérifie les identifiants et navigue vers le tableau de bord si OK.
     */
    @FXML
    public void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Tenter la connexion via le service
        User user = userService.login(username, password);

        if (user == null) {
            // Afficher l'erreur si identifiants incorrects
            showError("Nom d'utilisateur ou mot de passe incorrect.");
        } else {
            // Connexion réussie - naviguer vers le tableau de bord
            navigateToDashboard();
        }
    }

    /**
     * Affiche un message d'erreur sous le formulaire.
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    /**
     * Change la scène vers le tableau de bord après connexion réussie.
     */
    private void navigateToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/university/accessibility/dashboard.fxml")
            );
            Parent dashboardView = loader.load();

            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            Scene dashboardScene = new Scene(dashboardView, 1100, 700);
            dashboardScene.getStylesheets().add(
                getClass().getResource("/com/university/accessibility/styles.css").toExternalForm()
            );

            currentStage.setScene(dashboardScene);
            currentStage.setWidth(1100);
            currentStage.setHeight(700);
            currentStage.centerOnScreen();
        } catch (Exception e) {
            showError("Erreur de navigation : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
