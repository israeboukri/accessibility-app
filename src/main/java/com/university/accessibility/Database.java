package com.university.accessibility;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gère la connexion unique à la base de données MySQL.
 * Utilise le pattern Singleton pour éviter les connexions multiples.
 */
public class Database {

    // Paramètres de connexion - modifiez selon votre configuration MySQL
    private static final String DB_URL      = "jdbc:mysql://localhost:3306/accessibility_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER     = "root";
    private static final String DB_PASSWORD = "";  // Mettez votre mot de passe MySQL ici

    // La connexion unique partagée dans toute l'application
    private static Connection connection = null;

    /**
     * Retourne la connexion existante ou en crée une nouvelle si nécessaire.
     * @return Connection objet de connexion MySQL
     */
    public static Connection getConnection() {
        try {
            // Créer une nouvelle connexion si elle n'existe pas ou si elle est fermée
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("✓ Connexion à la base de données établie.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("✗ Driver MySQL introuvable : " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("✗ Erreur de connexion MySQL : " + e.getMessage());
        }
        return connection;
    }

    /**
     * Ferme proprement la connexion à la base de données.
     * À appeler quand l'application se ferme.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Connexion fermée proprement.");
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la fermeture : " + e.getMessage());
        }
    }
}
