package com.university.accessibility.models;

import java.time.LocalDateTime;

/**
 * Représente un utilisateur du système (Admin ou Étudiant).
 * Contient toutes les informations d'un utilisateur stockées en base de données.
 */
public class User {

    private int           userId;
    private String        username;
    private String        password;       // Stocké haché (BCrypt)
    private String        fullName;
    private String        email;
    private String        role;           // "ADMIN" ou "STUDENT"
    private LocalDateTime createdDate;

    // Constructeur vide nécessaire pour certaines opérations
    public User() {}

    // Constructeur complet pour créer un utilisateur avec toutes ses données
    public User(int userId, String username, String fullName, String email,
                String role, LocalDateTime createdDate) {
        this.userId      = userId;
        this.username    = username;
        this.fullName    = fullName;
        this.email       = email;
        this.role        = role;
        this.createdDate = createdDate;
    }

    // Vérifie si cet utilisateur est un administrateur
    public boolean isAdmin() {
        return "ADMIN".equals(this.role);
    }

    // Vérifie si cet utilisateur est un étudiant
    public boolean isStudent() {
        return "STUDENT".equals(this.role);
    }

    // ─── Getters et Setters ─────────────────────────────────────────

    public int getUserId()               { return userId; }
    public void setUserId(int userId)    { this.userId = userId; }

    public String getUsername()                   { return username; }
    public void setUsername(String username)      { this.username = username; }

    public String getPassword()                   { return password; }
    public void setPassword(String password)      { this.password = password; }

    public String getFullName()                   { return fullName; }
    public void setFullName(String fullName)      { this.fullName = fullName; }

    public String getEmail()                      { return email; }
    public void setEmail(String email)            { this.email = email; }

    public String getRole()                       { return role; }
    public void setRole(String role)              { this.role = role; }

    public LocalDateTime getCreatedDate()                     { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate)     { this.createdDate = createdDate; }

    @Override
    public String toString() {
        return fullName + " (" + role + ")";
    }
}
