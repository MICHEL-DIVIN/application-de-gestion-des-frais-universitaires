package com.unipay.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Gestionnaire de transactions ACID pour garantir l'intégrité des données
 */
public class TransactionManager {
    private static final Logger logger = Logger.getLogger(TransactionManager.class.getName());
    private static ThreadLocal<Connection> threadLocalConnection = new ThreadLocal<>();

    /**
     * Démarre une transaction
     */
    public static void beginTransaction() throws SQLException {
        Connection conn = DatabaseManager.getInstance().getConnection();
        conn.setAutoCommit(false);
        threadLocalConnection.set(conn);
        logger.log(Level.INFO, "Transaction démarrée");
    }

    /**
     * Valide une transaction (commit)
     */
    public static void commit() throws SQLException {
        Connection conn = threadLocalConnection.get();
        if (conn != null) {
            try {
                conn.commit();
                logger.log(Level.INFO, "Transaction validée (COMMIT)");
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Erreur lors du commit: " + e.getMessage());
                throw e;
            } finally {
                cleanup();
            }
        }
    }

    /**
     * Annule une transaction (rollback)
     */
    public static void rollback() throws SQLException {
        Connection conn = threadLocalConnection.get();
        if (conn != null) {
            try {
                conn.rollback();
                logger.log(Level.INFO, "Transaction annulée (ROLLBACK)");
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Erreur lors du rollback: " + e.getMessage());
                throw e;
            } finally {
                cleanup();
            }
        }
    }

    /**
     * Nettoie les ressources de transaction
     */
    private static void cleanup() {
        Connection conn = threadLocalConnection.get();
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Erreur lors de la fermeture de la connexion: " + e.getMessage());
            }
            threadLocalConnection.remove();
        }
    }

    /**
     * Obtient la connexion de la transaction actuelle
     */
    public static Connection getCurrentConnection() throws SQLException {
        Connection conn = threadLocalConnection.get();
        if (conn == null) {
            throw new SQLException("Aucune transaction active");
        }
        return conn;
    }

    /**
     * Vérifie si une transaction est active
     */
    public static boolean isTransactionActive() {
        return threadLocalConnection.get() != null;
    }

    /**
     * Exécute une opération dans une transaction avec gestion automatique
     */
    public static <T> T executeInTransaction(TransactionCallback<T> callback) throws SQLException {
        try {
            beginTransaction();
            T result = callback.execute();
            commit();
            return result;
        } catch (SQLException e) {
            try {
                rollback();
            } catch (SQLException rollbackException) {
                logger.log(Level.SEVERE, "Erreur lors du rollback: " + rollbackException.getMessage());
            }
            throw e;
        }
    }

    /**
     * Interface pour les callbacks de transaction
     */
    @FunctionalInterface
    public interface TransactionCallback<T> {
        T execute() throws SQLException;
    }

    /**
     * Définit le niveau d'isolation de la transaction
     */
    public static void setIsolationLevel(int level) throws SQLException {
        Connection conn = getCurrentConnection();
        conn.setTransactionIsolation(level);
        logger.log(Level.INFO, "Niveau d'isolation défini à: " + level);
    }

    /**
     * Crée un point de sauvegarde (savepoint)
     */
    public static String createSavepoint(String name) throws SQLException {
        Connection conn = getCurrentConnection();
        try {
            conn.setSavepoint(name);
            logger.log(Level.INFO, "Savepoint créé: " + name);
            return name;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la création du savepoint: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Restaure un point de sauvegarde
     */
    public static void rollbackToSavepoint(String savepointName) throws SQLException {
        Connection conn = getCurrentConnection();
        try {
            conn.rollback(conn.setSavepoint(savepointName));
            logger.log(Level.INFO, "Rollback au savepoint: " + savepointName);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du rollback au savepoint: " + e.getMessage());
            throw e;
        }
    }
}
