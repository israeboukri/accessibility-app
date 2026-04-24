package com.university.accessibility.utils;

/**
 * Méthodes de validation des entrées utilisateur.
 * Valider les entrées protège contre les données incorrectes et les erreurs.
 */
public class ValidationUtils {

    /**
     * Vérifie si une chaîne est vide ou ne contient que des espaces.
     *
     * @param text Le texte à vérifier
     * @return true si le texte est vide ou null, false s'il contient du contenu
     */
    public static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    /**
     * Vérifie si un texte a une longueur minimale (après suppression des espaces).
     *
     * @param text      Le texte à vérifier
     * @param minLength La longueur minimale requise
     * @return true si le texte est assez long, false sinon
     */
    public static boolean hasMinLength(String text, int minLength) {
        return text != null && text.trim().length() >= minLength;
    }

    /**
     * Vérifie si une adresse email a un format basique valide.
     *
     * @param email L'email à vérifier
     * @return true si le format est valide (contient @ et un point après)
     */
    public static boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }

    /**
     * Valide qu'un champ texte obligatoire n'est pas vide.
     * Retourne un message d'erreur ou null si tout est correct.
     *
     * @param fieldName Le nom du champ (pour le message d'erreur)
     * @param value     La valeur du champ
     * @return Message d'erreur ou null si valide
     */
    public static String validateRequiredField(String fieldName, String value) {
        if (isEmpty(value)) {
            return "Le champ '" + fieldName + "' est obligatoire.";
        }
        return null; // null = pas d'erreur
    }

    // Empêche l'instanciation de cette classe utilitaire
    private ValidationUtils() {}
}
