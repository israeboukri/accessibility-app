package com.university.accessibility.services;

import com.university.accessibility.dao.UserDAO;
import com.university.accessibility.models.User;
import com.university.accessibility.utils.PasswordUtils;
import com.university.accessibility.utils.ValidationUtils;

/**
 * Gère la logique métier liée aux utilisateurs (connexion, session).
 * Le service appelle le DAO pour les données et applique les règles métier.
 */
public class UserService {

    private final UserDAO userDAO = new UserDAO();

    // L'utilisateur connecté actuellement - partagé dans toute l'application
    private static User currentUser = null;

    /**
     * Tente de connecter un utilisateur avec ses identifiants.
     * Vérifie le mot de passe haché avec BCrypt.
     *
     * @param username Le nom d'utilisateur saisi
     * @param password Le mot de passe en clair saisi
     * @return L'utilisateur si la connexion réussit, null si les identifiants sont incorrects
     */
    public User login(String username, String password) {
        // Valider que les champs ne sont pas vides
        if (ValidationUtils.isEmpty(username) || ValidationUtils.isEmpty(password)) {
            return null;
        }

        // Chercher l'utilisateur dans la base de données
        User user = userDAO.findByUsername(username);
        if (user == null) {
            return null; // Utilisateur introuvable
        }

        // Vérifier le mot de passe avec BCrypt
        boolean passwordIsCorrect = PasswordUtils.verifyPassword(password, user.getPassword());
        if (!passwordIsCorrect) {
            return null; // Mot de passe incorrect
        }

        // Connexion réussie - sauvegarder l'utilisateur en session
        currentUser = user;
        return user;
    }

    /**
     * Déconnecte l'utilisateur actuel.
     * La session est effacée et l'utilisateur reviendra à l'écran de connexion.
     */
    public void logout() {
        currentUser = null;
    }

    /**
     * Retourne l'utilisateur actuellement connecté.
     *
     * @return L'utilisateur connecté, ou null si personne n'est connecté
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * Vérifie si quelqu'un est connecté.
     *
     * @return true si un utilisateur est en session
     */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
