package com.university.accessibility.models;

import java.time.LocalDateTime;

/**
 * Représente une plainte soumise par un étudiant concernant une demande.
 */
public class Complaint {

    private int           complaintId;
    private int           requestId;
    private int           userId;
    private String        studentName;    // Jointure depuis users
    private String        description;
    private String        status;         // SUBMITTED, IN_INVESTIGATION, RESOLVED
    private String        adminResponse;
    private LocalDateTime createdDate;
    private LocalDateTime resolvedDate;

    public Complaint() {}

    public Complaint(int requestId, int userId, String description) {
        this.requestId   = requestId;
        this.userId      = userId;
        this.description = description;
        this.status      = "SUBMITTED";
    }

    // Retourne le libellé français du statut de la plainte
    public String getStatusLabel() {
        switch (status) {
            case "SUBMITTED":       return "Soumise";
            case "IN_INVESTIGATION":return "En investigation";
            case "RESOLVED":        return "Résolue";
            default:                return status;
        }
    }

    // ─── Getters et Setters ─────────────────────────────────────────

    public int getComplaintId()                       { return complaintId; }
    public void setComplaintId(int complaintId)       { this.complaintId = complaintId; }

    public int getRequestId()                         { return requestId; }
    public void setRequestId(int requestId)           { this.requestId = requestId; }

    public int getUserId()                            { return userId; }
    public void setUserId(int userId)                 { this.userId = userId; }

    public String getStudentName()                    { return studentName; }
    public void setStudentName(String name)           { this.studentName = name; }

    public String getDescription()                    { return description; }
    public void setDescription(String description)    { this.description = description; }

    public String getStatus()                         { return status; }
    public void setStatus(String status)              { this.status = status; }

    public String getAdminResponse()                  { return adminResponse; }
    public void setAdminResponse(String adminResponse){ this.adminResponse = adminResponse; }

    public LocalDateTime getCreatedDate()                     { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate)     { this.createdDate = createdDate; }

    public LocalDateTime getResolvedDate()                    { return resolvedDate; }
    public void setResolvedDate(LocalDateTime resolvedDate)   { this.resolvedDate = resolvedDate; }
}
