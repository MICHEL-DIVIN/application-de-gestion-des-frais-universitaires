package com.unipay.database;

import com.unipay.dao.DatabaseManager;
import java.sql.*;

/**
 * Service de gestion des contraintes de base de données
 */
public class DatabaseConstraints {

    /**
     * Crée les contraintes de clés étrangères
     */
    public static boolean createForeignKeyConstraints() {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            // Contrainte pour la table Student (FK vers Class)
            // Attention : normalement ces contraintes sont à définir dans la création des tables
            // Ici on active juste les clés étrangères
            stmt.execute("PRAGMA foreign_keys = ON");

            System.out.println("Contraintes de clés étrangères activées");
            return true;

        } catch (SQLException e) {
            System.err.println("Erreur lors de la création des FK: " + e.getMessage());
            return false;
        }
    }

    /**
     * Crée les contraintes UNIQUE
     */
    public static boolean createUniqueConstraints() {
        String[] uniqueConstraints = {
                "CREATE UNIQUE INDEX IF NOT EXISTS idx_user_email ON user(email)",
                "CREATE UNIQUE INDEX IF NOT EXISTS idx_user_username ON user(username)",
                "CREATE UNIQUE INDEX IF NOT EXISTS idx_student_email ON student(email)",
                "CREATE UNIQUE INDEX IF NOT EXISTS idx_class_name ON class(name)",
                "CREATE UNIQUE INDEX IF NOT EXISTS idx_academic_year_code ON academic_year(code)"
        };

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            for (String constraint : uniqueConstraints) {
                stmt.execute(constraint);
            }

            System.out.println("Contraintes UNIQUE créées");
            return true;

        } catch (SQLException e) {
            System.err.println("Erreur lors de la création des contraintes UNIQUE: " + e.getMessage());
            return false;
        }
    }

    /**
     * Crée les contraintes NOT NULL (vérification uniquement)
     */
    public static boolean createNotNullConstraints() {
        try (Connection conn = DatabaseManager.getInstance().getConnection()) {
            DatabaseMetaData dbmd = conn.getMetaData();

            String[] tables = {"user", "student", "class", "payment", "academic_year"};

            for (String tableName : tables) {
                try (ResultSet rs = dbmd.getColumns(null, null, tableName, null)) {
                    while (rs.next()) {
                        String columnName = rs.getString("COLUMN_NAME");
                        int nullable = rs.getInt("NULLABLE");

                        boolean shouldBeNotNull = shouldBeNotNull(tableName, columnName);

                        if (shouldBeNotNull && nullable == 1) {  // 1 = nullable, 0 = not nullable
                            System.out.println("ATTENTION: " + tableName + "." + columnName +
                                    " devrait avoir NOT NULL");
                        }
                    }
                }
            }

            System.out.println("Vérification des contraintes NOT NULL effectuée");
            return true;

        } catch (SQLException e) {
            System.err.println("Erreur lors de la vérification des NOT NULL: " + e.getMessage());
            return false;
        }
    }

    /**
     * Détermine si une colonne devrait être NOT NULL
     */
    private static boolean shouldBeNotNull(String tableName, String columnName) {
        switch (tableName) {
            case "user":
                return columnName.matches("(username|email|password|role|created_at)");
            case "student":
                return columnName.matches("(first_name|last_name|email|registration_number|class_id)");
            case "class":
                return columnName.matches("(name|academic_year_id)");
            case "payment":
                return columnName.matches("(student_id|amount|payment_date|status|academic_year_id)");
            case "academic_year":
                return columnName.matches("(code|start_date|end_date)");
            default:
                return false;
        }
    }

    /**
     * Crée les contraintes CHECK (attention : SQLite ne supporte pas la modification de contraintes sur tables existantes)
     * Ici on peut seulement vérifier ou définir à la création de table.
     */
    public static boolean createCheckConstraints() {
        // Exemple d'utilisation correcte serait dans la création de tables, pas ici
        System.out.println("Les contraintes CHECK doivent être définies lors de la création des tables en SQLite.");
        return true;
    }

    /**
     * Crée les contraintes de valeur par défaut (vérification seulement)
     */
    public static boolean createDefaultConstraints() {
        String[] tableDefinitions = {
                "user: created_at DEFAULT CURRENT_TIMESTAMP, active DEFAULT 1, role DEFAULT 'USER'",
                "payment: status DEFAULT 'PENDING', payment_date DEFAULT CURRENT_TIMESTAMP",
                "academic_year: created_at DEFAULT CURRENT_TIMESTAMP"
        };

        for (String definition : tableDefinitions) {
            System.out.println("Configuration par défaut - " + definition);
        }

        return true;
    }

    /**
     * Active les clés étrangères (important pour SQLite)
     */
    public static void enableForeignKeys() {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
            System.out.println("Clés étrangères activées");
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'activation des FK: " + e.getMessage());
        }
    }

    /**
     * Désactive les clés étrangères (pour les migrations)
     */
    public static void disableForeignKeys() {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = OFF");
            System.out.println("Clés étrangères désactivées");
        } catch (SQLException e) {
            System.err.println("Erreur lors de la désactivation des FK: " + e.getMessage());
        }
    }

    /**
     * Valide l'intégrité des contraintes
     */
    public static boolean validateConstraints() {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            try (ResultSet rs = stmt.executeQuery("PRAGMA integrity_check")) {
                if (rs.next()) {
                    String result = rs.getString(1);
                    if ("ok".equals(result)) {
                        System.out.println("Vérification d'intégrité: OK");
                        return true;
                    } else {
                        System.err.println("Problème d'intégrité détecté: " + result);
                        return false;
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Erreur lors de la validation: " + e.getMessage());
            return false;
        }

        return false;
    }

    /**
     * Obtient les informations des clés étrangères
     */
    public static void printForeignKeyInfo() {
        String[] tables = {"student", "payment", "class"};

        for (String table : tables) {
            try (Connection conn = DatabaseManager.getInstance().getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("PRAGMA foreign_key_list(" + table + ")")) {

                System.out.println("\nClés étrangères de la table: " + table);
                System.out.printf("%-5s %-15s %-15s %-15s\n", "ID", "Colonne", "Table Ref", "Col Ref");
                System.out.println("================================================");

                while (rs.next()) {
                    System.out.printf("%-5d %-15s %-15s %-15s\n",
                            rs.getInt("id"),
                            rs.getString("from"),
                            rs.getString("table"),
                            rs.getString("to"));
                }

            } catch (SQLException e) {
                System.err.println("Erreur lors de la lecture des FK: " + e.getMessage());
            }
        }
    }

    /**
     * Obtient les informations des index
     */
    public static void printIndexInfo() {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM sqlite_master WHERE type='index'")) {

            System.out.println("\n=== Index de la Base de Données ===");
            System.out.printf("%-30s %-20s %-20s\n", "Nom de l'Index", "Table", "Unique");
            System.out.println("===================================================");

            while (rs.next()) {
                String name = rs.getString("name");
                String tbl = rs.getString("tbl_name");
                String sql = rs.getString("sql");

                boolean isUnique = sql != null && sql.contains("UNIQUE");

                if (!name.startsWith("sqlite_")) {
                    System.out.printf("%-30s %-20s %-20s\n", name, tbl, isUnique ? "Oui" : "Non");
                }
            }

        } catch (SQLException e) {
            System.err.println("Erreur lors de la lecture des index: " + e.getMessage());
        }
    }

    /**
     * Initialise toutes les contraintes
     */
    public static void initializeAllConstraints() {
        System.out.println("=== Initialisation des Contraintes de BD ===\n");

        enableForeignKeys();
        createForeignKeyConstraints();
        createUniqueConstraints();
        createNotNullConstraints();
        createCheckConstraints();
        createDefaultConstraints();

        System.out.println("\nVérification de l'intégrité...");
        validateConstraints();

        System.out.println("\n=== Configuration des Contraintes Complétée ===");
    }
}
