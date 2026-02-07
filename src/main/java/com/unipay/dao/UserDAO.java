package com.unipay.dao;

import com.unipay.model.User;
import com.unipay.security.EncryptionService;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserDAO {
    private final DatabaseManager dbManager;
    private static final Set<String> VALID_ROLES = Set.of("ADMINISTRATEUR", "CAISSIER", "GESTIONNAIRE");

    public UserDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public User authenticate(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND active = 1";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    // Vérifier le mot de passe avec hachage
                    try {
                        if (EncryptionService.verifyPassword(password, user.getPassword())) {
                            System.out.println("✓ Authentification réussie: " + username);
                            return user;
                        }
                    } catch (Exception e) {
                        System.err.println("Erreur lors de la vérification du mot de passe: " + e.getMessage());
                    }
                }
            }
        }
        return null;
    }

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    public void create(User user) throws SQLException {
        // Valider le rôle
        if (!VALID_ROLES.contains(user.getRole())) {
            throw new SQLException("Rôle invalide: " + user.getRole() + 
                ". Rôles acceptés: " + VALID_ROLES);
        }
        
        // Hacher le mot de passe avant de le stocker
        String hashedPassword = user.getPassword();
        try {
            hashedPassword = EncryptionService.hashPassword(user.getPassword());
            System.out.println("  ▪ Mot de passe hashé avec salt SHA-256");
        } catch (Exception e) {
            throw new SQLException("Erreur lors du hachage du mot de passe", e);
        }
        
        String sql = """
            INSERT INTO users (full_name, email, username, password, role, created_at, active)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, user.getFullName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getUsername());
            pstmt.setString(4, hashedPassword);
            pstmt.setString(5, user.getRole());
            pstmt.setString(6, user.getCreatedAt().toString());
            pstmt.setInt(7, user.isActive() ? 1 : 0);
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
            }
            conn.commit();
            System.out.println("✓ Utilisateur créé: " + user.getUsername() + " (role: " + user.getRole() + ")");
        }
    }

    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        Connection conn = dbManager.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        user.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        user.setActive(rs.getInt("active") == 1);
        return user;
    }
}
