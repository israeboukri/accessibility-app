package com.university.accessibility.dao;

import com.university.accessibility.Database;
import com.university.accessibility.models.User;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * Gère toutes les opérations de base de données liées aux utilisateurs.
 * DAO = Data Access Object (Objet d'accès aux données)
 */
public class UserDAO {

    /**
     * Recherche un utilisateur par son nom d'utilisateur.
     * Utilisé lors de la connexion pour trouver l'utilisateur.
     *
     * @param username Le nom d'utilisateur à rechercher
     * @return L'utilisateur trouvé, ou null s'il n'existe pas
     */
    public User findByUsername(String username) {
        // La requête avec ? évite l'injection SQL
        String sql = "SELECT * FROM users WHERE username = ?";

        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setString(1, username);   // Remplace le ? par le username
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return buildUserFromResultSet(resultSet);
            }
        } catch (SQLException e) {
            System.err.println("Erreur findByUsername : " + e.getMessage());
        }
        return null; // Utilisateur introuvable
    }

    /**
     * Recherche un utilisateur par son identifiant numérique.
     *
     * @param userId L'identifiant de l'utilisateur
     * @return L'utilisateur trouvé, ou null
     */
    public User findById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return buildUserFromResultSet(resultSet);
            }
        } catch (SQLException e) {
            System.err.println("Erreur findById : " + e.getMessage());
        }
        return null;
    }

    /**
     * Construit un objet User à partir d'une ligne du ResultSet SQL.
     * Évite la duplication de code lors de la lecture des résultats.
     *
     * @param rs Le ResultSet positionné sur la ligne à lire
     * @return Un objet User rempli avec les données de la base
     */
    private User buildUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));

        Timestamp createdTimestamp = rs.getTimestamp("created_date");
        if (createdTimestamp != null) {
            user.setCreatedDate(createdTimestamp.toLocalDateTime());
        }
        return user;
    }
}
