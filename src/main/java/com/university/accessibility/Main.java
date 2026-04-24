package com.university.accessibility;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entrée principal de l'application.
 * Lance la fenêtre JavaFX et charge l'écran de connexion.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Charger la vue de connexion au démarrage
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/com/university/accessibility/login.fxml")
        );
        Parent root = loader.load();

        Scene scene = new Scene(root, 900, 600);

        // Appliquer la feuille de style globale
        scene.getStylesheets().add(
            getClass().getResource("/com/university/accessibility/styles.css").toExternalForm()
        );

        primaryStage.setTitle("Système de Gestion des Demandes d'Accessibilité");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
      
        launch(args);
    }
}
