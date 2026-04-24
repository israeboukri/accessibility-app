package com.university.accessibility.dao;

import com.university.accessibility.Database;
import com.university.accessibility.models.Complaint;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Gère toutes les opérations de base de données liées aux plaintes.
 */
public class ComplaintDAO {

    /**
     * Insère une nouvelle plainte en base de données.
     *
     * @param complaint La plainte à sauvegarder
     * @return true si l'insertion a réussi
     */
    public boolean save(Complaint complaint) {
        String sql = "INSERT INTO complaints (request_id, user_id, description) VALUES (?, ?, ?)";

        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, complaint.getRequestId());
            statement.setInt(2, complaint.getUserId());
            statement.setString(3, complaint.getDescription());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur save complaint : " + e.getMessage());
            return false;
        }
    }

    /**
     * Récupère toutes les plaintes d'un étudiant donné.
     *
     * @param userId L'identifiant de l'étudiant
     * @return Liste des plaintes de cet étudiant
     */
    public List<Complaint> findByUserId(int userId) {
        String sql = "SELECT c.*, u.full_name AS student_name " +
                     "FROM complaints c JOIN users u ON c.user_id = u.user_id " +
                     "WHERE c.user_id = ? ORDER BY c.created_date DESC";

        return executeQueryAndBuildList(sql, userId);
    }

    /**
     * Récupère toutes les plaintes (pour l'administrateur).
     *
     * @return Liste de toutes les plaintes
     */
    public List<Complaint> findAll() {
        String sql = "SELECT c.*, u.full_name AS student_name " +
                     "FROM complaints c JOIN users u ON c.user_id = u.user_id " +
                     "ORDER BY c.created_date DESC";

        List<Complaint> complaints = new ArrayList<>();
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                complaints.add(buildComplaintFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur findAll complaints : " + e.getMessage());
        }
        return complaints;
    }

    /**
     * Met à jour le statut d'une plainte et ajoute une réponse administrative.
     *
     * @param complaintId   L'identifiant de la plainte
     * @param newStatus     Le nouveau statut
     * @param adminResponse La réponse de l'administrateur
     * @return true si la mise à jour a réussi
     */
    public boolean updateStatus(int complaintId, String newStatus, String adminResponse) {
        String sql;
        // Si la plainte est résolue, on enregistre aussi la date de résolution
        if ("RESOLVED".equals(newStatus)) {
            sql = "UPDATE complaints SET status = ?, admin_response = ?, resolved_date = NOW() WHERE complaint_id = ?";
        } else {
            sql = "UPDATE complaints SET status = ?, admin_response = ? WHERE complaint_id = ?";
        }

        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setString(1, newStatus);
            statement.setString(2, adminResponse);
            statement.setInt(3, complaintId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur updateStatus complaint : " + e.getMessage());
            return false;
        }
    }

    /**
     * Compte le nombre total de plaintes (pour le tableau de bord).
     *
     * @return Nombre total de plaintes
     */
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM complaints";

        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Erreur countAll complaints : " + e.getMessage());
        }
        return 0;
    }

    // ─── Méthodes privées utilitaires ───────────────────────────────

    private List<Complaint> executeQueryAndBuildList(String sql, int parameter) {
        List<Complaint> complaints = new ArrayList<>();
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, parameter);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                complaints.add(buildComplaintFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur executeQueryAndBuildList : " + e.getMessage());
        }
        return complaints;
    }

    private Complaint buildComplaintFromResultSet(ResultSet rs) throws SQLException {
        Complaint complaint = new Complaint();
        complaint.setComplaintId(rs.getInt("complaint_id"));
        complaint.setRequestId(rs.getInt("request_id"));
        complaint.setUserId(rs.getInt("user_id"));
        complaint.setStudentName(rs.getString("student_name"));
        complaint.setDescription(rs.getString("description"));
        complaint.setStatus(rs.getString("status"));
        complaint.setAdminResponse(rs.getString("admin_response"));

        Timestamp created = rs.getTimestamp("created_date");
        if (created != null) complaint.setCreatedDate(created.toLocalDateTime());

        Timestamp resolved = rs.getTimestamp("resolved_date");
        if (resolved != null) complaint.setResolvedDate(resolved.toLocalDateTime());

        return complaint;
    }
}
