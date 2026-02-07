package com.unipay.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Gestionnaire central de la base de données SQLite
 * Connexion UNIQUE partagée dans toute l'application
 */
public class DatabaseManager {

    private static final String DB_NAME = "unipay_gestion2.db";
    private static final String DB_PATH =
            System.getProperty("user.home") + "/.unipay/" + DB_NAME;

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        initializeDatabase();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * ⚠️ Connexion UNIQUE — NE JAMAIS FERMER DANS LES DAO
     */
    public Connection getConnection() throws SQLException {

        Path dbDir = Paths.get(System.getProperty("user.home"), ".unipay");
        if (!Files.exists(dbDir)) {
            try {
                Files.createDirectories(dbDir);
            } catch (Exception e) {
                throw new SQLException("Impossible de créer le dossier BD", e);
            }
        }

        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection("jdbc:sqlite:" + DB_PATH);
            connection.setAutoCommit(false);
            System.out.println("Connexion SQLite établie : " + DB_PATH);
        }

        return connection;
    }

    private void initializeDatabase() {
        try {
            Connection conn = getConnection();
            try {
                createTables(conn);
                insertDefaultData(conn);
                conn.commit();
                System.out.println("Base de données initialisée avec succès");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Erreur initialisation BD : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createTables(Connection conn) throws SQLException {

        try (Statement stmt = conn.createStatement()) {

            /* ================= USERS ================= */
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name TEXT NOT NULL,
                    email TEXT UNIQUE NOT NULL,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL,
                    role TEXT NOT NULL CHECK(role IN ('ADMINISTRATEUR','CAISSIER','GESTIONNAIRE')),
                    created_at TEXT NOT NULL,
                    active INTEGER NOT NULL DEFAULT 1
                )
            """);

            /* ================= ACADEMIC YEARS ================= */
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS academic_years (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT UNIQUE NOT NULL,
                    start_date TEXT NOT NULL,
                    end_date TEXT NOT NULL,
                    is_current INTEGER NOT NULL DEFAULT 0,
                    closure_date TEXT,
                    total_fee_amount REAL NOT NULL DEFAULT 0.0,
                    status TEXT NOT NULL DEFAULT 'ACTIVE',
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL
                )
            """);

            /* ================= CLASSES ================= */
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS classes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    code TEXT UNIQUE NOT NULL,
                    level TEXT NOT NULL CHECK(level IN ('L1','L2','L3','M1','M2')),
                    department TEXT NOT NULL,
                    annual_fee REAL NOT NULL DEFAULT 0.0,
                    academic_year_id INTEGER,
                    active INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id)
                )
            """);

            /* ================= STUDENTS ================= */
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS students (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    matricule TEXT UNIQUE NOT NULL,
                    first_name TEXT NOT NULL,
                    last_name TEXT NOT NULL,
                    phone TEXT,
                    email TEXT,
                    date_of_birth TEXT,
                    address TEXT,
                    class_id INTEGER NOT NULL,
                    academic_year_id INTEGER,
                    total_amount REAL NOT NULL DEFAULT 0.0,
                    paid_amount REAL NOT NULL DEFAULT 0.0,
                    balance REAL NOT NULL DEFAULT 0.0,
                    status TEXT NOT NULL DEFAULT 'IMPAYE'
                        CHECK(status IN ('A_JOUR','EN_RETARD','IMPAYE')),
                    enrollment_date TEXT NOT NULL,
                    active INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY (class_id) REFERENCES classes(id),
                    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id)
                )
            """);

            /* ================= PAYMENTS ================= */
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS payments (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    receipt_number TEXT UNIQUE NOT NULL,
                    student_id INTEGER NOT NULL,
                    amount REAL NOT NULL,
                    payment_method TEXT NOT NULL
                        CHECK(payment_method IN ('ESPECES','VIREMENT','MOBILE_MONEY','CARTE')),
                    payment_date TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'EN_ATTENTE'
                        CHECK(status IN ('EN_ATTENTE','VALIDE','ANNULE')),
                    validated_by TEXT,
                    validated_at TEXT,
                    period TEXT,
                    notes TEXT,
                    created_at TEXT NOT NULL,
                    FOREIGN KEY (student_id) REFERENCES students(id)
                )
            """);

            /* ================= PAYMENT PERIODS ================= */
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS payment_periods (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    academic_year_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    start_date TEXT NOT NULL,
                    end_date TEXT NOT NULL,
                    fee_amount REAL NOT NULL DEFAULT 0.0,
                    due_date TEXT NOT NULL,
                    is_paid INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id)
                )
            """);

            /* ================= HOLIDAYS ================= */
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS holidays (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    academic_year_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    start_date TEXT NOT NULL,
                    end_date TEXT NOT NULL,
                    description TEXT,
                    is_mandatory INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id)
                )
            """);

            /* ================= INDEX ================= */
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_students_matricule ON students(matricule)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_students_class ON students(class_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_students_status ON students(status)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_students_balance ON students(balance)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_payments_student ON payments(student_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_payments_date ON payments(payment_date)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_classes_level ON classes(level)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_classes_department ON classes(department)");
        }
    }

    private void insertDefaultData(Connection conn) throws SQLException {

        try (Statement stmt = conn.createStatement()) {

            var rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next() && rs.getInt(1) == 0) {

                stmt.execute("""
                    INSERT INTO users (full_name,email,username,password,role,created_at)
                    VALUES ('Administrateur','admin@unipay.com','admin',
                            'admin123','ADMINISTRATEUR',datetime('now'))
                """);

                stmt.execute("""
                    INSERT INTO academic_years
                    (name,start_date,end_date,is_current,created_at,updated_at)
                    VALUES ('2024-2025','2024-09-01','2025-08-31',1,
                            datetime('now'),datetime('now'))
                """);
            }
        }
    }

    /**
     * ⚠️ À appeler UNE SEULE FOIS à la fermeture de l'application
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Connexion SQLite fermée");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getDatabasePath() {
        return DB_PATH;
    }
}
