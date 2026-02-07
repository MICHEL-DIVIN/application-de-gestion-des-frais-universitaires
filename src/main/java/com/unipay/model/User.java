package com.unipay.model;

import java.time.LocalDateTime;

/**
 * Modèle représentant un utilisateur du système
 */
public class User {
    private int id;
    private String fullName;
    private String email;
    private String username;
    private String password;
    private String role; // ADMINISTRATEUR, CAISSIER, GESTIONNAIRE
    private LocalDateTime createdAt;
    private boolean active;

    public User() {
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public User(String fullName, String email, String username, String password, String role) {
        this();
        this.fullName = fullName;
        this.email = email;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
