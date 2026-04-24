package com.university.accessibility.utils;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Utilitaire pour hacher et vérifier les mots de passe avec BCrypt.
 * BCrypt est un algorithme de hachage sécurisé conçu spécialement pour les mots de passe.
 */
public class PasswordUtils {

    // Niveau de complexité du hachage (12 = bon équilibre sécurité/performance)
    private static final int BCRYPT_COST = 12;

    /**
     * Hache un mot de passe en clair avec BCrypt.
     * Le résultat ne peut pas être "déhaché" - c'est un hachage à sens unique.
     *
     * @param plainPassword Le mot de passe en clair saisi par l'utilisateur
     * @return Le hash BCrypt à stocker en base de données
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, plainPassword.toCharArray());
    }

    /**
     * Vérifie si un mot de passe en clair correspond à un hash BCrypt stocké.
     *
     * @param plainPassword  Le mot de passe saisi lors de la connexion
     * @param hashedPassword Le hash stocké en base de données
     * @return true si le mot de passe est correct, false sinon
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword);
        return result.verified;
    }

    // Empêche l'instanciation de cette classe utilitaire
    private PasswordUtils() {}
}
