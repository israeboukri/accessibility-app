package com.university.accessibility.services;

import com.university.accessibility.dao.ComplaintDAO;
import com.university.accessibility.models.Complaint;
import com.university.accessibility.models.User;
import com.university.accessibility.utils.ValidationUtils;

import java.util.List;

/**
 * Gère la logique métier des plaintes.
 */
public class ComplaintService {

    private final ComplaintDAO complaintDAO = new ComplaintDAO();

    /**
     * Soumet une nouvelle plainte sur une demande.
     *
     * @param userId      L'identifiant de l'étudiant qui se plaint
     * @param requestId   L'identifiant de la demande concernée
     * @param description La description de la plainte
     * @return Message d'erreur si échec, null si succès
     */
    public String submitComplaint(int userId, int requestId, String description) {
        if (ValidationUtils.isEmpty(description)) {
            return "La description de la plainte est obligatoire.";
        }

        Complaint complaint = new Complaint(requestId, userId, description);
        boolean saved = complaintDAO.save(complaint);

        return saved ? null : "Erreur lors de la soumission de la plainte.";
    }

    /**
     * Récupère toutes les plaintes d'un étudiant.
     *
     * @param userId L'identifiant de l'étudiant
     * @return Liste de ses plaintes
     */
    public List<Complaint> getComplaintsForStudent(int userId) {
        return complaintDAO.findByUserId(userId);
    }

    /**
     * Récupère toutes les plaintes (admin uniquement).
     *
     * @param currentUser L'utilisateur demandeur - doit être admin
     * @return Liste de toutes les plaintes, ou null si accès refusé
     */
    public List<Complaint> getAllComplaints(User currentUser) {
        if (!currentUser.isAdmin()) {
            System.err.println("Accès refusé : seul un admin peut voir toutes les plaintes.");
            return null;
        }
        return complaintDAO.findAll();
    }

    /**
     * Met à jour le statut d'une plainte avec une réponse (admin seulement).
     *
     * @param currentUser   L'admin qui répond
     * @param complaintId   L'identifiant de la plainte
     * @param newStatus     Le nouveau statut
     * @param adminResponse La réponse de l'admin
     * @return Message d'erreur si échec, null si succès
     */
    public String updateComplaintStatus(User currentUser, int complaintId,
                                        String newStatus, String adminResponse) {
        if (!currentUser.isAdmin()) {
            return "Accès refusé : seul un admin peut modifier une plainte.";
        }

        boolean updated = complaintDAO.updateStatus(complaintId, newStatus, adminResponse);
        return updated ? null : "Erreur lors de la mise à jour.";
    }

    /**
     * Compte le nombre total de plaintes (pour le tableau de bord).
     *
     * @return Nombre total de plaintes
     */
    public int countTotal() {
        return complaintDAO.countAll();
    }
}
