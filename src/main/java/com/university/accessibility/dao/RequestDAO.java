package com.university.accessibility.dao;

import com.university.accessibility.Database;
import com.university.accessibility.models.Request;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Gère toutes les opérations de base de données liées aux demandes d'accessibilité.
 */
public class RequestDAO {

    /**
     * Insère une nouvelle demande en base de données.
     *
     * @param request La demande à sauvegarder
     * @return true si l'insertion a réussi, false sinon
     */
    public boolean save(Request request) {
        String sql = "INSERT INTO requests (user_id, request_type, description) VALUES (?, ?, ?)";

        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, request.getUserId());
            statement.setString(2, request.getRequestType());
            statement.setString(3, request.getDescription());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur save request : " + e.getMessage());
            return false;
        }
    }

    /**
     * Récupère toutes les demandes d'un étudiant spécifique.
     *
     * @param userId L'identifiant de l'étudiant
     * @return Liste des demandes de cet étudiant
     */
    public List<Request> findByUserId(int userId) {
        String sql = "SELECT r.*, u.full_name AS student_name " +
                     "FROM requests r JOIN users u ON r.user_id = u.user_id " +
                     "WHERE r.user_id = ? ORDER BY r.created_date DESC";

        return executeQueryAndBuildList(sql, userId);
    }

    /**
     * Récupère toutes les demandes (pour l'administrateur).
     *
     * @return Liste de toutes les demandes
     */
    public List<Request> findAll() {
        String sql = "SELECT r.*, u.full_name AS student_name " +
                     "FROM requests r JOIN users u ON r.user_id = u.user_id " +
                     "ORDER BY r.created_date DESC";

        List<Request> requests = new ArrayList<>();
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                requests.add(buildRequestFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur findAll requests : " + e.getMessage());
        }
        return requests;
    }

    /**
     * Récupère toutes les demandes avec statut PENDING (en attente d'action admin).
     *
     * @return Liste des demandes en attente
     */
    public List<Request> findPendingRequests() {
        String sql = "SELECT r.*, u.full_name AS student_name " +
                     "FROM requests r JOIN users u ON r.user_id = u.user_id " +
                     "WHERE r.status = 'PENDING' ORDER BY r.created_date ASC";

        List<Request> requests = new ArrayList<>();
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                requests.add(buildRequestFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur findPendingRequests : " + e.getMessage());
        }
        return requests;
    }

    /**
     * Met à jour le statut d'une demande et ajoute un commentaire administrateur.
     *
     * @param requestId    L'identifiant de la demande
     * @param newStatus    Le nouveau statut (APPROVED, REJECTED, UNDER_REVIEW)
     * @param adminComment Le commentaire de l'administrateur
     * @return true si la mise à jour a réussi
     */
    public boolean updateStatus(int requestId, String newStatus, String adminComment) {
        String sql = "UPDATE requests SET status = ?, admin_comment = ? WHERE request_id = ?";

        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setString(1, newStatus);
            statement.setString(2, adminComment);
            statement.setInt(3, requestId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur updateStatus : " + e.getMessage());
            return false;
        }
    }

    /**
     * Supprime une demande (annulation par l'étudiant).
     * Seules les demandes PENDING peuvent être supprimées.
     *
     * @param requestId L'identifiant de la demande à annuler
     * @return true si la suppression a réussi
     */
    public boolean deleteById(int requestId) {
        String sql = "DELETE FROM requests WHERE request_id = ? AND status = 'PENDING'";

        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, requestId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur deleteById : " + e.getMessage());
            return false;
        }
    }

    /**
     * Recherche des demandes avec des filtres multiples (pour la page de recherche).
     *
     * @param studentName Filtre par nom d'étudiant (peut être vide)
     * @param status      Filtre par statut (peut être vide)
     * @param requestType Filtre par type (peut être vide)
     * @param dateFrom    Date de début (peut être null)
     * @param dateTo      Date de fin (peut être null)
     * @return Liste filtrée des demandes
     */
    public List<Request> searchWithFilters(String studentName, String status,
                                           String requestType, LocalDate dateFrom, LocalDate dateTo) {
        // Construire la requête dynamiquement selon les filtres actifs
        StringBuilder sql = new StringBuilder(
            "SELECT r.*, u.full_name AS student_name " +
            "FROM requests r JOIN users u ON r.user_id = u.user_id WHERE 1=1"
        );

        List<Object> parameters = new ArrayList<>();

        if (studentName != null && !studentName.isBlank()) {
            sql.append(" AND u.full_name LIKE ?");
            parameters.add("%" + studentName + "%");
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND r.status = ?");
            parameters.add(status);
        }
        if (requestType != null && !requestType.isBlank()) {
            sql.append(" AND r.request_type = ?");
            parameters.add(requestType);
        }
        if (dateFrom != null) {
            sql.append(" AND DATE(r.created_date) >= ?");
            parameters.add(Date.valueOf(dateFrom));
        }
        if (dateTo != null) {
            sql.append(" AND DATE(r.created_date) <= ?");
            parameters.add(Date.valueOf(dateTo));
        }

        sql.append(" ORDER BY r.created_date DESC");

        List<Request> requests = new ArrayList<>();
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql.toString())) {
            // Remplir les paramètres dynamiquement
            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                requests.add(buildRequestFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur searchWithFilters : " + e.getMessage());
        }
        return requests;
    }

    /**
     * Compte le nombre de demandes par statut (pour le tableau de bord).
     *
     * @param status Le statut à compter
     * @return Le nombre de demandes avec ce statut
     */
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM requests WHERE status = ?";

        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setString(1, status);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Erreur countByStatus : " + e.getMessage());
        }
        return 0;
    }

    /**
     * Compte le nombre total de demandes en base.
     *
     * @return Nombre total de demandes
     */
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM requests";

        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Erreur countAll : " + e.getMessage());
        }
        return 0;
    }

    // ─── Méthodes privées utilitaires ───────────────────────────────

    /**
     * Exécute une requête paramétrée avec un seul paramètre entier et retourne une liste.
     * Évite la duplication de code entre findByUserId et d'autres méthodes similaires.
     */
    private List<Request> executeQueryAndBuildList(String sql, int parameter) {
        List<Request> requests = new ArrayList<>();
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, parameter);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                requests.add(buildRequestFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur executeQueryAndBuildList : " + e.getMessage());
        }
        return requests;
    }

    /**
     * Construit un objet Request depuis une ligne ResultSet.
     */
    private Request buildRequestFromResultSet(ResultSet rs) throws SQLException {
        Request request = new Request();
        request.setRequestId(rs.getInt("request_id"));
        request.setUserId(rs.getInt("user_id"));
        request.setStudentName(rs.getString("student_name"));
        request.setRequestType(rs.getString("request_type"));
        request.setDescription(rs.getString("description"));
        request.setStatus(rs.getString("status"));
        request.setAdminComment(rs.getString("admin_comment"));

        Timestamp created = rs.getTimestamp("created_date");
        if (created != null) request.setCreatedDate(created.toLocalDateTime());

        Timestamp updated = rs.getTimestamp("updated_date");
        if (updated != null) request.setUpdatedDate(updated.toLocalDateTime());

        return request;
    }
}
