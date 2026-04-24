package com.university.accessibility.utils;

/**
 * Toutes les constantes utilisées dans l'application.
 * Centraliser ici évite les "magic strings" dispersées dans le code.
 */
public class Constants {

    // ─── Rôles utilisateur ──────────────────────────────────────────
    public static final String ROLE_ADMIN   = "ADMIN";
    public static final String ROLE_STUDENT = "STUDENT";

    // ─── Statuts des demandes ───────────────────────────────────────
    public static final String STATUS_PENDING      = "PENDING";
    public static final String STATUS_UNDER_REVIEW = "UNDER_REVIEW";
    public static final String STATUS_APPROVED     = "APPROVED";
    public static final String STATUS_REJECTED     = "REJECTED";

    // ─── Statuts des plaintes ───────────────────────────────────────
    public static final String COMPLAINT_SUBMITTED       = "SUBMITTED";
    public static final String COMPLAINT_IN_INVESTIGATION= "IN_INVESTIGATION";
    public static final String COMPLAINT_RESOLVED        = "RESOLVED";

    // ─── Types de demandes ──────────────────────────────────────────
    public static final String TYPE_EXAM_ACCOMMODATION = "EXAM_ACCOMMODATION";
    public static final String TYPE_DEVICE_SUPPORT     = "DEVICE_SUPPORT";
    public static final String TYPE_TUTORING           = "TUTORING";
    public static final String TYPE_OTHER              = "OTHER";

    // ─── Libellés français des types de demandes ────────────────────
    public static final String LABEL_EXAM_ACCOMMODATION = "Aménagement d'examen";
    public static final String LABEL_DEVICE_SUPPORT     = "Support appareil";
    public static final String LABEL_TUTORING           = "Tutorat";
    public static final String LABEL_OTHER              = "Autre";

    // ─── Messages d'erreur ──────────────────────────────────────────
    public static final String ERROR_EMPTY_FIELDS    = "Veuillez remplir tous les champs obligatoires.";
    public static final String ERROR_INVALID_LOGIN   = "Nom d'utilisateur ou mot de passe incorrect.";
    public static final String ERROR_DB_CONNECTION   = "Erreur de connexion à la base de données.";
    public static final String ERROR_REJECT_COMMENT  = "Un commentaire est obligatoire pour rejeter une demande.";

    // ─── Messages de succès ─────────────────────────────────────────
    public static final String SUCCESS_REQUEST_SUBMITTED  = "Demande soumise avec succès !";
    public static final String SUCCESS_COMPLAINT_SUBMITTED= "Plainte soumise avec succès !";
    public static final String SUCCESS_REQUEST_APPROVED   = "Demande approuvée avec succès !";
    public static final String SUCCESS_REQUEST_REJECTED   = "Demande rejetée.";

    // Empêche l'instanciation de cette classe utilitaire
    private Constants() {}
}
