package com.unipay.integration;

import com.unipay.audit.AuditLogger;
import com.unipay.backup.BackupService;
import com.unipay.database.DatabaseConstraints;
import com.unipay.database.DatabaseMigration;
import com.unipay.dao.DatabaseManager;
import com.unipay.dao.TransactionManager;
import com.unipay.error.ErrorHandler;
import com.unipay.model.Student;
import com.unipay.security.EncryptionService;
import com.unipay.security.ValidationService;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Intégration de tous les services de sécurité et d'intégrité
 * Ce fichier démontre comment utiliser ensemble:
 * - Validation
 * - Encryption
 * - Transactions
 * - Audit
 * - Constraints
 * - Migrations
 * - Backup
 */
public class SecurityIntegration {

    /**
     * Initialiser le système de sécurité au démarrage
     */
    public static void initializeSecurity() {
        System.out.println("\n=== Initialisation du Système de Sécurité ===\n");

        // 1. Initialiser la base de données
        try {
            DatabaseManager.getInstance().getConnection();
            System.out.println("✓ Base de données initialisée");
        } catch (Exception e) {
            System.err.println("✗ Erreur BD: " + e.getMessage());
        }

        // 2. Activer les clés étrangères
        DatabaseConstraints.enableForeignKeys();
        System.out.println("✓ Clés étrangères activées");

        // 3. Initialiser les contraintes
        DatabaseConstraints.initializeAllConstraints();
        System.out.println("✓ Contraintes initialisées");

        // 4. Initialiser le suivi des migrations
        DatabaseMigration.initializeMigrationsTable();
        System.out.println("✓ Table de migrations initialisée");

        // 5. Planifier les sauvegardes automatiques (24h)
        BackupService.scheduleAutomaticBackups(24);
        System.out.println("✓ Sauvegardes automatiques planifiées");

        // 6. Afficher la version de la BD
        int version = DatabaseMigration.getCurrentVersion();
        System.out.println("✓ Version BD actuelle: " + version);

        AuditLogger.logSystemError("STARTUP", new Exception("System initialized successfully"));
        System.out.println("\n=== Système de Sécurité Prêt ===\n");
    }

    /**
     * Exemple d'enregistrement sécurisé d'un utilisateur
     */
    public static boolean secureUserRegistration(String username, String email, String password) {
        try {
            System.out.println("\n--- Enregistrement Sécurisé ---");

            // 1. VALIDER les entrées
            if (!ValidationService.isValidUsername(username)) {
                String error = ValidationService.getValidationError("username", username);
                ErrorHandler.handleValidationError("Enregistrement", error);
                return false;
            }

            if (!ValidationService.isValidEmail(email)) {
                String error = ValidationService.getValidationError("email", email);
                ErrorHandler.handleValidationError("Enregistrement", error);
                return false;
            }

            if (!ValidationService.isValidPassword(password)) {
                String error = ValidationService.getValidationError("password", password);
                ErrorHandler.handleValidationError("Enregistrement", error);
                return false;
            }

            System.out.println("✓ Validation réussie");

            // 2. HASHER le mot de passe
            String hashedPassword = EncryptionService.hashPassword(password);
            System.out.println("✓ Mot de passe hashé");

            // 3. EXECUTER EN TRANSACTION
            TransactionManager.executeInTransaction(() -> {
                // Insérer l'utilisateur
                // userDAO.add(username, email, hashedPassword);
                
                // Logger l'action
                AuditLogger.logUserAction("SYSTEM", "USER_REGISTRATION", 
                    "Nouvel utilisateur créé: " + username);
                
                return true;
            });

            System.out.println("✓ Utilisateur enregistré avec succès");
            return true;

        } catch (Exception e) {
            ErrorHandler.handleError(e);
            AuditLogger.logSystemError("USER_REGISTRATION", e);
            return false;
        }
    }

    /**
     * Exemple de lecture sécurisée d'un étudiant
     */
    public static Student secureStudentRead(int studentId, int userId) {
        try {
            // 1. VALIDER l'ID
            if (!ValidationService.isValidId(studentId)) {
                ErrorHandler.handleValidationError("Lecture", "ID invalide");
                return null;
            }

            // 2. LOGGER l'accès
            AuditLogger.logResourceAccess(String.valueOf(userId), "/student/" + studentId, "READ");

            // 3. LIRE depuis la BD
            // Student student = studentDAO.findById(studentId);
            // Simulation:
            Student student = new Student();
            student.setId(studentId);
            student.setFirstName("Jean");
            student.setLastName("Dupont");

            System.out.println("✓ Étudiant récupéré: " + student.getFirstName());
            return student;

        } catch (Exception e) {
            ErrorHandler.handleError(e);
            AuditLogger.logSystemError("STUDENT_READ", e);
            return null;
        }
    }

    /**
     * Exemple de modification sécurisée d'un étudiant
     */
    public static boolean secureStudentUpdate(Student student, int userId) {
        try {
            System.out.println("\n--- Modification Sécurisée d'Étudiant ---");

            // 1. VALIDER les données
            if (!ValidationService.isValidName(student.getFirstName())) {
                ErrorHandler.handleValidationError("Modification", 
                    "Nom invalide: " + student.getFirstName());
                return false;
            }

            if (!ValidationService.isValidEmail(student.getEmail())) {
                ErrorHandler.handleValidationError("Modification", 
                    "Email invalide: " + student.getEmail());
                return false;
            }

            System.out.println("✓ Validation réussie");

            // 2. EXECUTER EN TRANSACTION
            Boolean result = TransactionManager.executeInTransaction(() -> {
                // Sauvegarder l'ancienne valeur pour l'audit
                // Student oldStudent = studentDAO.findById(student.getId());
                
                // Mettre à jour
                // studentDAO.update(student);
                
                // Logger la modification
                AuditLogger.logDataModification(String.valueOf(userId), "student", student.getId(),
                    "firstName=Jean, email=jean@old.com",
                    "firstName=" + student.getFirstName() + 
                    ", email=" + student.getEmail());
                
                return true;
            });

            if (result) {
                System.out.println("✓ Étudiant modifié avec succès");
                return true;
            }

        } catch (Exception e) {
            ErrorHandler.handleError(e);
            AuditLogger.logSystemError("STUDENT_UPDATE", e);
        }

        return false;
    }

    /**
     * Exemple de suppression sécurisée (soft delete)
     */
    public static boolean secureStudentDelete(int studentId, int userId) {
        try {
            System.out.println("\n--- Suppression Sécurisée d'Étudiant ---");

            // 1. VALIDER
            if (!ValidationService.isValidId(studentId)) {
                ErrorHandler.handleValidationError("Suppression", "ID invalide");
                return false;
            }

            // 2. EXECUTER EN TRANSACTION
            Boolean result = TransactionManager.executeInTransaction(() -> {
                // Soft delete (mettre à jour un flag)
                // studentDAO.softDelete(studentId);
                
                // Logger
                AuditLogger.logDataModification(String.valueOf(userId), "student", studentId,
                    "status=ACTIVE", "status=DELETED");
                
                return true;
            });

            if (result) {
                System.out.println("✓ Étudiant supprimé avec succès");
                return true;
            }

        } catch (Exception e) {
            ErrorHandler.handleError(e);
            AuditLogger.logSystemError("STUDENT_DELETE", e);
        }

        return false;
    }

    /**
     * Exemple de transaction avec savepoint (opération complexe)
     */
    public static boolean complexBulkOperation(int[] studentIds, int userId) {
        try {
            System.out.println("\n--- Opération Complexe avec Savepoints ---");

            TransactionManager.beginTransaction();

            for (int i = 0; i < studentIds.length; i++) {
                int studentId = studentIds[i];
                
                // Créer un savepoint avant chaque opération
                String savepoint = TransactionManager.createSavepoint("before_student_" + i);

                try {
                    // Valider et traiter
                    if (!ValidationService.isValidId(studentId)) {
                        throw new IllegalArgumentException("ID invalide: " + studentId);
                    }

                    // Traiter l'étudiant
                    System.out.println("  Traitement de l'étudiant: " + studentId);
                    // studentDAO.update(student);

                } catch (Exception e) {
                    // Revenir au savepoint en cas d'erreur
                    System.err.println("  Erreur pour " + studentId + ", annulation");
                    TransactionManager.rollbackToSavepoint(savepoint);
                    AuditLogger.logSystemError("BULK_OPERATION", e);
                }
            }

            // Valider la transaction
            TransactionManager.commit();
            System.out.println("✓ Opération complexe réussie");
            
            AuditLogger.logUserAction(String.valueOf(userId), "BULK_UPDATE",
                "Traitement de " + studentIds.length + " étudiants");
            return true;

        } catch (Exception e) {
            try {
                TransactionManager.rollback();
            } catch (Exception rollbackError) {
                System.err.println("Erreur lors du rollback: " + rollbackError.getMessage());
            }
            ErrorHandler.handleError(e);
            return false;
        }
    }

    /**
     * Effectuer une sauvegarde manuelle
     */
    public static void performManualBackup(int userId) {
        try {
            System.out.println("\n--- Sauvegarde Manuelle ---");
            
            String backupFile = BackupService.createBackup();
            if (backupFile != null) {
                System.out.println("✓ Sauvegarde créée: " + backupFile);
                AuditLogger.logBackupOperation("MANUAL_BACKUP_USER", "SUCCESS", backupFile);
                AuditLogger.logUserAction(String.valueOf(userId), "BACKUP_CREATED", backupFile);
            }

        } catch (Exception e) {
            ErrorHandler.handleError(e);
            AuditLogger.logSystemError("BACKUP", e);
        }
    }

    /**
     * Afficher un rapport d'audit
     */
    public static void generateAuditReport() {
        System.out.println("\n=== Rapport d'Audit ===\n");
        
        try {
            // Exporter les logs des 7 derniers jours
            java.time.LocalDate today = java.time.LocalDate.now();
            java.time.LocalDate weekAgo = today.minusDays(7);
            
            String reportFile = "audit_report_" + today + ".txt";
            AuditLogger.exportAuditLog(reportFile, weekAgo.atStartOfDay(), today.atStartOfDay());
            
            System.out.println("✓ Rapport généré: " + reportFile);

        } catch (Exception e) {
            ErrorHandler.handleError(e);
        }
    }

    /**
     * Afficher l'état du système de sécurité
     */
    public static void printSecurityStatus() throws IOException {
        System.out.println("\n=== État du Système de Sécurité ===\n");

        System.out.println("1. Intégrité de la BD:");
        if (DatabaseConstraints.validateConstraints()) {
            System.out.println("   ✓ Intégrité: OK");
        } else {
            System.out.println("   ✗ Intégrité: PROBLÈME DÉTECTÉ");
        }

        System.out.println("\n2. Historique des Migrations:");
        DatabaseMigration.printMigrationHistory();

        System.out.println("3. Sauvegardes Disponibles:");
        String[] backups = BackupService.getAvailableBackups();
        if (backups.length == 0) {
            System.out.println("   Aucune sauvegarde");
        } else {
            for (String backup : backups) {
                long size = BackupService.getBackupSize(backup);
                String date = BackupService.getBackupDate(backup);
                System.out.printf("   ✓ %s (%d bytes) - %s\n", backup, size, date);
            }
        }

        System.out.println("\n4. Index de la BD:");
        DatabaseConstraints.printIndexInfo();

        System.out.println("\n=== Fin du Rapport ===\n");
    }

    /**
     * Point d'entrée pour les tests
     */
    public static void main(String[] args) throws IOException {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║  UniPayGestion - Test d'Intégration   ║");
        System.out.println("║  Module de Sécurité et Intégrité      ║");
        System.out.println("╚════════════════════════════════════════╝");

        // 1. Initialiser
        initializeSecurity();

        // 2. Tester l'enregistrement
        secureUserRegistration("john_doe", "john@example.com", "SecurePass123!");

        // 3. Tester la lecture
        Student student = secureStudentRead(1, 1);

        // 4. Tester la modification
        if (student != null) {
            student.setEmail("new@example.com");
            secureStudentUpdate(student, 1);
        }

        // 5. Tester l'opération complexe
        int[] studentIds = {1, 2, 3, 4, 5};
        complexBulkOperation(studentIds, 1);

        // 6. Sauvegarde manuelle
        performManualBackup(1);

        // 7. Générer un rapport
        generateAuditReport();

        // 8. État du système
        printSecurityStatus();

        // Arrêter les sauvegardes planifiées
        BackupService.stopAutomaticBackups();

        System.out.println("\n✓ Tests terminés");
    }
}
