package com.university.accessibility.models;

import java.time.LocalDateTime;

/**
 * Représente une demande d'accessibilité soumise par un étudiant.
 */
public class Request {

    private int           requestId;
    private int           userId;
    private String        studentName;    // Nom de l'étudiant (jointure depuis users)
    private String        requestType;    // EXAM_ACCOMMODATION, DEVICE_SUPPORT, TUTORING, OTHER
    private String        description;
    private String        status;         // PENDING, UNDER_REVIEW, APPROVED, REJECTED
    private String        adminComment;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

    public Request() {}

    public Request(int userId, String requestType, String description) {
        this.userId      = userId;
        this.requestType = requestType;
        this.description = description;
        this.status      = "PENDING";
    }

    // Retourne le libellé français du type de demande
    public String getRequestTypeLabel() {
        switch (requestType) {
            case "EXAM_ACCOMMODATION": return "Aménagement d'examen";
            case "DEVICE_SUPPORT":     return "Support appareil";
            case "TUTORING":           return "Tutorat";
            case "OTHER":              return "Autre";
            default:                   return requestType;
        }
    }

    // Retourne le libellé français du statut
    public String getStatusLabel() {
        switch (status) {
            case "PENDING":      return "En attente";
            case "UNDER_REVIEW": return "En examen";
            case "APPROVED":     return "Approuvée";
            case "REJECTED":     return "Rejetée";
            default:             return status;
        }
    }

    // Vérifie si la demande peut encore être annulée par l'étudiant
    public boolean isCancellable() {
        return "PENDING".equals(status);
    }

    // ─── Getters et Setters ─────────────────────────────────────────

    public int getRequestId()                     { return requestId; }
    public void setRequestId(int requestId)       { this.requestId = requestId; }

    public int getUserId()                        { return userId; }
    public void setUserId(int userId)             { this.userId = userId; }

    public String getStudentName()                { return studentName; }
    public void setStudentName(String studentName){ this.studentName = studentName; }

    public String getRequestType()                { return requestType; }
    public void setRequestType(String requestType){ this.requestType = requestType; }

    public String getDescription()                { return description; }
    public void setDescription(String description){ this.description = description; }

    public String getStatus()                     { return status; }
    public void setStatus(String status)          { this.status = status; }

    public String getAdminComment()                     { return adminComment; }
    public void setAdminComment(String adminComment)    { this.adminComment = adminComment; }

    public LocalDateTime getCreatedDate()               { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate){ this.createdDate = createdDate; }

    public LocalDateTime getUpdatedDate()               { return updatedDate; }
    public void setUpdatedDate(LocalDateTime updatedDate){ this.updatedDate = updatedDate; }
}
