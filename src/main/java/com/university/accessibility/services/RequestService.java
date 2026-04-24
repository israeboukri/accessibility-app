package com.university.accessibility.services;

import com.university.accessibility.dao.RequestDAO;
import com.university.accessibility.models.Request;
import com.university.accessibility.models.User;
import com.university.accessibility.utils.ValidationUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * Gère la logique métier des demandes d'accessibilité.
 * Applique les règles de sécurité (qui peut faire quoi) avant d'appeler le DAO.
 */
public class RequestService {

    private final RequestDAO requestDAO = new RequestDAO();

    /**
     * Soumet une nouvelle demande d'accessibilité pour un étudiant.
     *
     * @param userId      L'identifiant de l'étudiant
     * @param requestType Le type de demande
     * @param description La description détaillée
     * @return Message d'erreur si échec, null si succès
     */
    public String submitRequest(int userId, String requestType, String description) {
        // Valider les champs obligatoires
        if (ValidationUtils.isEmpty(description)) {
            return "La description est obligatoire.";
        }
        if (ValidationUtils.isEmpty(requestType)) {
            return "Veuillez sélectionner un type de demande.";
        }

        Request newRequest = new Request(userId, requestType, description);
        boolean saved = requestDAO.save(newRequest);

        return saved ? null : "Erreur lors de la soumission. Réessayez.";
    }

    /**
     * Récupère toutes les demandes de l'étudiant connecté.
     *
     * @param userId L'identifiant de l'étudiant
     * @return Liste des demandes
     */
    public List<Request> getRequestsForStudent(int userId) {
        return requestDAO.findByUserId(userId);
    }

    /**
     * Récupère toutes les demandes (réservé aux admins).
     *
     * @param currentUser L'utilisateur qui demande - doit être admin
     * @return Liste de toutes les demandes, ou null si accès refusé
     */
    public List<Request> getAllRequests(User currentUser) {
        // Seul l'admin peut voir toutes les demandes
        if (!currentUser.isAdmin()) {
            System.err.println("Accès refusé : seul un admin peut voir toutes les demandes.");
            return null;
        }
        return requestDAO.findAll();
    }

    /**
     * Récupère les demandes en attente pour le tableau de bord admin.
     *
     * @return Liste des demandes PENDING
     */
    public List<Request> getPendingRequests() {
        return requestDAO.findPendingRequests();
    }

    /**
     * Approuve une demande (admin seulement).
     *
     * @param currentUser  L'administrateur qui approuve
     * @param requestId    L'identifiant de la demande
     * @param adminComment Commentaire optionnel
     * @return Message d'erreur si échec, null si succès
     */
    public String approveRequest(User currentUser, int requestId, String adminComment) {
        if (!currentUser.isAdmin()) {
            return "Accès refusé : seul un admin peut approuver une demande.";
        }

        boolean updated = requestDAO.updateStatus(requestId, "APPROVED", adminComment);
        return updated ? null : "Erreur lors de l'approbation.";
    }

    /**
     * Rejette une demande (admin seulement). Un commentaire est obligatoire.
     *
     * @param currentUser  L'administrateur qui rejette
     * @param requestId    L'identifiant de la demande
     * @param adminComment Raison du rejet (obligatoire)
     * @return Message d'erreur si échec, null si succès
     */
    public String rejectRequest(User currentUser, int requestId, String adminComment) {
        if (!currentUser.isAdmin()) {
            return "Accès refusé : seul un admin peut rejeter une demande.";
        }
        // Le commentaire est obligatoire pour expliquer le rejet
        if (ValidationUtils.isEmpty(adminComment)) {
            return "Un commentaire est obligatoire pour rejeter une demande.";
        }

        boolean updated = requestDAO.updateStatus(requestId, "REJECTED", adminComment);
        return updated ? null : "Erreur lors du rejet.";
    }

    /**
     * Annule une demande en attente (étudiant propriétaire seulement).
     *
     * @param currentUser L'étudiant qui annule
     * @param request     La demande à annuler
     * @return Message d'erreur si échec, null si succès
     */
    public String cancelRequest(User currentUser, Request request) {
        // Vérifier que l'étudiant est bien le propriétaire
        if (request.getUserId() != currentUser.getUserId()) {
            return "Accès refusé : vous ne pouvez annuler que vos propres demandes.";
        }
        // Seules les demandes en attente peuvent être annulées
        if (!request.isCancellable()) {
            return "Impossible d'annuler : la demande est déjà en cours de traitement.";
        }

        boolean deleted = requestDAO.deleteById(request.getRequestId());
        return deleted ? null : "Erreur lors de l'annulation.";
    }

    /**
     * Recherche des demandes avec filtres multiples.
     */
    public List<Request> searchRequests(String studentName, String status,
                                        String requestType, LocalDate dateFrom, LocalDate dateTo) {
        return requestDAO.searchWithFilters(studentName, status, requestType, dateFrom, dateTo);
    }

    // ─── Méthodes pour les statistiques du tableau de bord ──────────

    public int countTotal()       { return requestDAO.countAll(); }
    public int countPending()     { return requestDAO.countByStatus("PENDING"); }
    public int countApproved()    { return requestDAO.countByStatus("APPROVED"); }
    public int countRejected()    { return requestDAO.countByStatus("REJECTED"); }
    public int countUnderReview() { return requestDAO.countByStatus("UNDER_REVIEW"); }
}
