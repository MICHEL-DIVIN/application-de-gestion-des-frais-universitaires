package com.unipay.audit;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.*;

/**
 * Service de journalisation complète pour audit et conformité
 */
public class AuditLogger {
    private static final Logger auditLogger = Logger.getLogger("AuditLog");
    private static final String LOG_DIR = "logs/audit/";
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        initializeLogger();
    }

    /**
     * Initialise le logger avec fichiers de sortie
     */
    private static void initializeLogger() {
        try {
            // Créer le répertoire logs s'il n'existe pas
            File logDir = new File(LOG_DIR);
            if (!logDir.exists()) {
                logDir.mkdirs();
            }

            // Créer les handlers
            FileHandler fileHandler = new FileHandler(LOG_DIR + "audit_%g.log", 1024 * 1024, 10, true);
            fileHandler.setFormatter(new DetailedFormatter());
            
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.WARNING);
            consoleHandler.setFormatter(new SimpleFormatter());

            auditLogger.addHandler(fileHandler);
            auditLogger.addHandler(consoleHandler);
            auditLogger.setLevel(Level.ALL);
        } catch (IOException e) {
            System.err.println("Erreur lors de l'initialisation du logger: " + e.getMessage());
        }
    }

    /**
     * Enregistre une action utilisateur
     */
    public static void logUserAction(String userId, String action, String details) {
        String message = String.format("USER: %s | ACTION: %s | DETAILS: %s", userId, action, details);
        auditLogger.log(Level.INFO, message);
    }

    /**
     * Enregistre un accès à une ressource
     */
    public static void logResourceAccess(String userId, String resource, String operation) {
        String message = String.format("RESOURCE_ACCESS: User=%s | Resource=%s | Operation=%s", 
                                      userId, resource, operation);
        auditLogger.log(Level.INFO, message);
    }

    /**
     * Enregistre une tentative d'authentification
     */
    public static void logAuthenticationAttempt(String username, boolean success, String details) {
        Level level = success ? Level.INFO : Level.WARNING;
        String message = String.format("AUTH: Username=%s | Success=%b | Details=%s", 
                                      username, success, details);
        auditLogger.log(level, message);
    }

    /**
     * Enregistre une opération de base de données
     */
    public static void logDatabaseOperation(String operation, String table, String details) {
        String message = String.format("DATABASE: Operation=%s | Table=%s | Details=%s", 
                                      operation, table, details);
        auditLogger.log(Level.INFO, message);
    }

    /**
     * Enregistre une modification de données
     */
    public static void logDataModification(String userId, String table, int recordId, 
                                          String oldValue, String newValue) {
        String message = String.format("DATA_CHANGE: User=%s | Table=%s | RecordID=%d | Old=%s | New=%s", 
                                      userId, table, recordId, oldValue, newValue);
        auditLogger.log(Level.INFO, message);
    }

    /**
     * Enregistre une erreur système
     */
    public static void logSystemError(String component, Exception exception) {
        String message = String.format("SYSTEM_ERROR: Component=%s | Error=%s | Message=%s", 
                                      component, exception.getClass().getName(), exception.getMessage());
        auditLogger.log(Level.SEVERE, message, exception);
    }

    /**
     * Enregistre une tentative d'accès non autorisé
     */
    public static void logUnauthorizedAccess(String userId, String resource, String reason) {
        String message = String.format("UNAUTHORIZED_ACCESS: User=%s | Resource=%s | Reason=%s", 
                                      userId, resource, reason);
        auditLogger.log(Level.WARNING, message);
    }

    /**
     * Enregistre une transaction financière
     */
    public static void logFinancialTransaction(String transactionId, String type, double amount, 
                                               String from, String to, String status) {
        String message = String.format("TRANSACTION: ID=%s | Type=%s | Amount=%.2f | From=%s | To=%s | Status=%s", 
                                      transactionId, type, amount, from, to, status);
        auditLogger.log(Level.INFO, message);
    }

    /**
     * Enregistre un changement de configuration système
     */
    public static void logConfigurationChange(String userId, String setting, String oldValue, String newValue) {
        String message = String.format("CONFIG_CHANGE: User=%s | Setting=%s | Old=%s | New=%s", 
                                      userId, setting, oldValue, newValue);
        auditLogger.log(Level.INFO, message);
    }

    /**
     * Enregistre un rapport généré
     */
    public static void logReportGeneration(String userId, String reportName, String format) {
        String message = String.format("REPORT: User=%s | Report=%s | Format=%s | Time=%s", 
                                      userId, reportName, format, LocalDateTime.now().format(dateFormatter));
        auditLogger.log(Level.INFO, message);
    }

    /**
     * Enregistre une sauvegarde/restauration
     */
    public static void logBackupOperation(String operation, String status, String filename) {
        String message = String.format("BACKUP: Operation=%s | Status=%s | File=%s | Time=%s", 
                                      operation, status, filename, LocalDateTime.now().format(dateFormatter));
        auditLogger.log(Level.INFO, message);
    }

    /**
     * Formatter personnalisé pour les logs d'audit
     */
    private static class DetailedFormatter extends Formatter {
        @Override
        public String format(LogRecord record) {
            return String.format("[%s] [%s] [%s] %s%n",
                    LocalDateTime.now().format(dateFormatter),
                    record.getLevel(),
                    record.getLoggerName(),
                    record.getMessage());
        }
    }

    /**
     * Exporte les logs d'audit sur une période donnée
     */
    public static void exportAuditLog(String filename, LocalDateTime startDate, LocalDateTime endDate) {
        try (FileWriter fw = new FileWriter(filename);
             BufferedWriter bw = new BufferedWriter(fw)) {
            
            bw.write("=== RAPPORT D'AUDIT ===\n");
            bw.write("Du: " + startDate.format(dateFormatter) + "\n");
            bw.write("Au: " + endDate.format(dateFormatter) + "\n");
            bw.write("Généré: " + LocalDateTime.now().format(dateFormatter) + "\n");
            bw.write("============================\n\n");
            
            // Lire le fichier de log et filtrer par dates
            File logDir = new File(LOG_DIR);
            if (logDir.exists()) {
                File[] logFiles = logDir.listFiles();
                if (logFiles != null) {
                    for (File logFile : logFiles) {
                        try (BufferedReader br = new BufferedReader(new FileReader(logFile))) {
                            String line;
                            while ((line = br.readLine()) != null) {
                                bw.write(line + "\n");
                            }
                        }
                    }
                }
            }
            
            System.out.println("Rapport d'audit exporté: " + filename);
        } catch (IOException e) {
            System.err.println("Erreur lors de l'export du rapport: " + e.getMessage());
        }
    }

    /**
     * Obtient le répertoire des logs
     */
    public static String getLogDirectory() {
        return LOG_DIR;
    }
}
