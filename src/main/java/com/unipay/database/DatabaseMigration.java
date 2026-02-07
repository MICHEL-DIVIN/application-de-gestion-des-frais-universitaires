package com.unipay.database;

import com.unipay.dao.DatabaseManager;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service de gestion des migrations de base de données
 */
public class DatabaseMigration {
    private static final String MIGRATIONS_TABLE = "migrations";

    /**
     * Initialise la table de suivi des migrations
     */
    public static void initializeMigrationsTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS " + MIGRATIONS_TABLE + " (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name TEXT NOT NULL UNIQUE," +
            "version INTEGER NOT NULL," +
            "applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
            "execution_time INTEGER" +
            ")";

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
            System.out.println("Table de migrations initialisée");
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création de la table de migrations: " + e.getMessage());
        }
    }

    /**
     * Exécute une migration
     */
    public static boolean executeMigration(String migrationName, String sql) {
        long startTime = System.currentTimeMillis();

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            // Désactiver autocommit pour gérer les transactions
            conn.setAutoCommit(false);

            // Vérifier que la migration n'a pas déjà été appliquée
            if (isMigrationApplied(conn, migrationName)) {
                System.out.println("Migration déjà appliquée: " + migrationName);
                return true;
            }

            // Exécuter la migration
            String[] sqlStatements = sql.split(";");
            for (String statement : sqlStatements) {
                if (!statement.trim().isEmpty()) {
                    stmt.execute(statement.trim());
                }
            }

            // Enregistrer la migration
            int version = getLatestVersion(conn) + 1;
            recordMigration(conn, migrationName, version);

            // Valider la transaction
            conn.commit();
            conn.setAutoCommit(true);

            long executionTime = System.currentTimeMillis() - startTime;
            System.out.println("Migration exécutée avec succès: " + migrationName + 
                             " (" + executionTime + "ms)");
            return true;

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'exécution de la migration: " + e.getMessage());
            try (Connection conn = DatabaseManager.getInstance().getConnection()) {
                conn.rollback();
            } catch (SQLException rollbackException) {
                System.err.println("Erreur lors du rollback: " + rollbackException.getMessage());
            }
            return false;
        }
    }

    /**
     * Vérifie si une migration a déjà été appliquée
     */
    private static boolean isMigrationApplied(Connection conn, String migrationName) throws SQLException {
        String query = "SELECT 1 FROM " + MIGRATIONS_TABLE + " WHERE name = ? LIMIT 1";
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, migrationName);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Enregistre une migration appliquée
     */
    private static void recordMigration(Connection conn, String migrationName, int version) throws SQLException {
        String insertSQL = "INSERT INTO " + MIGRATIONS_TABLE + " (name, version, applied_at) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
            pstmt.setString(1, migrationName);
            pstmt.setInt(2, version);
            pstmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.executeUpdate();
        }
    }

    /**
     * Obtient la version actuelle de la base de données
     */
    public static int getCurrentVersion() {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            
            String query = "SELECT MAX(version) as max_version FROM " + MIGRATIONS_TABLE;
            try (ResultSet rs = stmt.executeQuery(query)) {
                if (rs.next()) {
                    return rs.getInt("max_version");
                }
            }
        } catch (SQLException e) {
            System.out.println("Version initiale: 0");
        }
        return 0;
    }

    /**
     * Obtient la dernière version enregistrée
     */
    private static int getLatestVersion(Connection conn) throws SQLException {
        String query = "SELECT COALESCE(MAX(version), 0) as max_version FROM " + MIGRATIONS_TABLE;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getInt("max_version");
            }
        }
        return 0;
    }

    /**
     * Annule une migration (rollback)
     */
    public static boolean rollbackMigration(String migrationName, String rollbackSQL) {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            conn.setAutoCommit(false);

            // Exécuter le rollback
            String[] sqlStatements = rollbackSQL.split(";");
            for (String statement : sqlStatements) {
                if (!statement.trim().isEmpty()) {
                    stmt.execute(statement.trim());
                }
            }

            // Supprimer la migration du journal
            String deleteSQL = "DELETE FROM " + MIGRATIONS_TABLE + " WHERE name = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSQL)) {
                pstmt.setString(1, migrationName);
                pstmt.executeUpdate();
            }

            conn.commit();
            conn.setAutoCommit(true);

            System.out.println("Migration annulée: " + migrationName);
            return true;

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'annulation de la migration: " + e.getMessage());
            try (Connection conn = DatabaseManager.getInstance().getConnection()) {
                conn.rollback();
            } catch (SQLException rollbackException) {
                System.err.println("Erreur lors du rollback: " + rollbackException.getMessage());
            }
            return false;
        }
    }

    /**
     * Obtient l'historique des migrations
     */
    public static List<MigrationHistory> getMigrationHistory() {
        List<MigrationHistory> history = new ArrayList<>();

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            String query = "SELECT * FROM " + MIGRATIONS_TABLE + " ORDER BY version DESC";
            try (ResultSet rs = stmt.executeQuery(query)) {
                while (rs.next()) {
                    MigrationHistory migration = new MigrationHistory(
                        rs.getInt("version"),
                        rs.getString("name"),
                        rs.getTimestamp("applied_at").toLocalDateTime(),
                        rs.getInt("execution_time")
                    );
                    history.add(migration);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la lecture de l'historique: " + e.getMessage());
        }

        return history;
    }

    /**
     * Affiche l'historique des migrations
     */
    public static void printMigrationHistory() {
        List<MigrationHistory> history = getMigrationHistory();
        
        if (history.isEmpty()) {
            System.out.println("Aucune migration appliquée");
            return;
        }

        System.out.println("\n=== Historique des Migrations ===");
        System.out.printf("%-5s %-40s %-20s %s\n", "Ver", "Nom", "Date", "Temps (ms)");
        System.out.println("======================================================");

        for (MigrationHistory m : history) {
            System.out.printf("%-5d %-40s %-20s %d\n", 
                m.version, m.name, m.appliedAt.toString(), m.executionTime);
        }
        System.out.println();
    }

    /**
     * Classe interne pour représenter l'historique des migrations
     */
    public static class MigrationHistory {
        public int version;
        public String name;
        public LocalDateTime appliedAt;
        public int executionTime;

        public MigrationHistory(int version, String name, LocalDateTime appliedAt, int executionTime) {
            this.version = version;
            this.name = name;
            this.appliedAt = appliedAt;
            this.executionTime = executionTime;
        }
    }
}
