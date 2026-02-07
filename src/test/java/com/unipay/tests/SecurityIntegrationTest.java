package com.unipay.tests;

import com.unipay.audit.AuditLogger;
import com.unipay.backup.BackupService;
import com.unipay.database.DatabaseConstraints;
import com.unipay.database.DatabaseMigration;
import com.unipay.dao.TransactionManager;
import com.unipay.error.ErrorHandler;
import com.unipay.security.EncryptionService;
import com.unipay.security.ValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration complets pour le système de sécurité
 */
@DisplayName("Security Integration Tests")
public class SecurityIntegrationTest {

    private String testUsername = "test_user_123";
    private String testEmail = "test@example.com";
    private String testPassword = "SecurePassword123!";

    @BeforeEach
    void setUp() {
        System.out.println("\n--- Initialisation du test ---");
    }

    @Test
    @Order(1)
    @DisplayName("01: Valider et enregistrer un utilisateur")
    void testUserRegistration() {
        System.out.println("Test 1: Enregistrement utilisateur");

        // 1. Valider
        assertTrue(ValidationService.isValidUsername(testUsername));
        assertTrue(ValidationService.isValidEmail(testEmail));
        assertTrue(ValidationService.isValidPassword(testPassword));

        // 2. Hasher le mot de passe
        String hashedPassword = null;
        try {
            hashedPassword = EncryptionService.hashPassword(testPassword);
            assertNotNull(hashedPassword);
            assertNotEquals(testPassword, hashedPassword);
        } catch (Exception e) {
            fail("Erreur lors du hashage: " + e.getMessage());
        }

        // 3. Logger l'action
        AuditLogger.logUserAction("TEST_USER_1", "REGISTRATION", 
            "Nouvel utilisateur créé: " + testUsername);

        System.out.println("✓ Utilisateur enregistré avec succès");
    }

    @Test
    @Order(2)
    @DisplayName("02: Vérifier le mot de passe")
    void testPasswordVerification() {
        System.out.println("Test 2: Vérification mot de passe");

        try {
            String hash = EncryptionService.hashPassword(testPassword);
            
            // Bon mot de passe
            assertTrue(EncryptionService.verifyPassword(testPassword, hash));
            
            // Mauvais mot de passe
            assertFalse(EncryptionService.verifyPassword("WrongPassword123!", hash));
            
            System.out.println("✓ Vérification de mot de passe OK");
        } catch (Exception e) {
            fail("Erreur lors de la vérification: " + e.getMessage());
        }
    }

    @Test
    @Order(3)
    @DisplayName("03: Chiffrer et déchiffrer des données sensibles")
    void testDataEncryption() {
        System.out.println("Test 3: Chiffrement de données");

        try {
            String sensitiveData = "Numéro de compte: 123456789";
            
            // Chiffrer
            String encrypted = EncryptionService.encrypt(sensitiveData);
            assertNotNull(encrypted);
            assertNotEquals(sensitiveData, encrypted);
            
            // Déchiffrer
            String decrypted = EncryptionService.decrypt(encrypted);
            assertEquals(sensitiveData, decrypted);
            
            System.out.println("✓ Chiffrement/déchiffrement OK");
        } catch (Exception e) {
            fail("Erreur lors du chiffrement: " + e.getMessage());
        }
    }

    @Test
    @Order(4)
    @DisplayName("04: Générer un token sécurisé")
    void testTokenGeneration() {
        System.out.println("Test 4: Génération de token");

        try {
            String token1 = EncryptionService.generateSecureToken();
            String token2 = EncryptionService.generateSecureToken();
            
            assertNotNull(token1);
            assertNotNull(token2);
            assertNotEquals(token1, token2);
            
            System.out.println("✓ Tokens sécurisés générés");
        } catch (Exception e) {
            fail("Erreur lors de la génération de token: " + e.getMessage());
        }
    }

    @Test
    @Order(5)
    @DisplayName("05: Valider les contraintes de la BD")
    void testDatabaseConstraints() {
        System.out.println("Test 5: Validation des contraintes BD");

        // Activer les FK
        DatabaseConstraints.enableForeignKeys();

        // Valider l'intégrité
        assertTrue(DatabaseConstraints.validateConstraints());

        System.out.println("✓ Contraintes BD validées");
    }

    @Test
    @Order(6)
    @DisplayName("06: Exécuter une migration")
    void testDatabaseMigration() {
        System.out.println("Test 6: Exécution d'une migration");

        // Initialiser les migrations
        DatabaseMigration.initializeMigrationsTable();

        // Obtenir la version actuelle
        int version = DatabaseMigration.getCurrentVersion();
        assertTrue(version >= 0);

        System.out.println("✓ Version BD: " + version);
    }

    @Test
    @Order(7)
    @DisplayName("07: Créer une sauvegarde")
    void testBackupCreation() {
        System.out.println("Test 7: Création de sauvegarde");

        // Créer une sauvegarde
        String backupFile = BackupService.createBackup();
        assertNotNull(backupFile);
        assertTrue(backupFile.endsWith(".zip"));

        System.out.println("✓ Sauvegarde créée: " + backupFile);
    }

    @Test
    @Order(8)
    @DisplayName("08: Lister les sauvegardes")
    void testListBackups() {
        System.out.println("Test 8: Listing des sauvegardes");

        String[] backups = BackupService.getAvailableBackups();
        assertNotNull(backups);

        if (backups.length > 0) {
            for (String backup : backups) {
                long size = BackupService.getBackupSize(backup);
                String date = BackupService.getBackupDate(backup);
                System.out.println("  - " + backup + " (" + size + " bytes) - " + date);
            }
        }

        System.out.println("✓ Listing OK (" + backups.length + " sauvegardes)");
    }

    @Test
    @Order(9)
    @DisplayName("09: Logger les actions")
    void testAuditLogging() {
        System.out.println("Test 9: Journalisation d'audit");

        // Logger différents types d'événements
        AuditLogger.logUserAction("TEST_USER_1", "LOGIN", "Connexion réussie");
        AuditLogger.logResourceAccess("TEST_USER_1", "/student/view/123", "READ");
        AuditLogger.logAuthenticationAttempt("test_user", true, "Authentification réussie");
        AuditLogger.logDataModification("TEST_USER_1", "student", 123,
            "firstName=Jean", "firstName=John");
        AuditLogger.logFinancialTransaction(1, "PAYMENT", 1500.00, 1, 1, "SUCCESS");

        System.out.println("✓ Actions loggées avec succès");
    }

    @Test
    @Order(10)
    @DisplayName("10: Validation complexe")
    void testComplexValidation() {
        System.out.println("Test 10: Validation complexe");

        // Validator tous les types
        assertTrue(ValidationService.isValidEmail("user@example.com"));
        assertTrue(ValidationService.isValidPhone("+33123456789"));
        assertTrue(ValidationService.isValidAmount("1000.50"));
        assertTrue(ValidationService.isValidName("Jean Dupont"));
        assertTrue(ValidationService.isValidYear(2024));

        // Tests négatifs
        assertFalse(ValidationService.isValidEmail("invalid"));
        assertFalse(ValidationService.isValidAmount("-100"));
        assertFalse(ValidationService.isValidPassword("weak"));

        System.out.println("✓ Validations complexes OK");
    }

    @Test
    @Order(11)
    @DisplayName("11: Nettoyage injection SQL")
    void testSQLInjectionPrevention() {
        System.out.println("Test 11: Prévention injection SQL");

        String malicious = "'; DROP TABLE users; --";
        String safe = ValidationService.sanitizeInput(malicious);

        assertNotEquals(malicious, safe);
        assertFalse(safe.contains(";"));
        assertFalse(safe.contains("DROP"));

        System.out.println("✓ Injection SQL prévenue");
    }

    @Test
    @Order(12)
    @DisplayName("12: Détection XSS")
    void testXSSDetection() {
        System.out.println("Test 12: Détection XSS");

        String xssAttempt = "<script>alert('XSS')</script>";
        assertFalse(ValidationService.isSafeInput(xssAttempt));

        String normalText = "Normal text with numbers 123";
        assertTrue(ValidationService.isSafeInput(normalText));

        System.out.println("✓ XSS détecté et bloqué");
    }

    @Test
    @Order(13)
    @DisplayName("13: Erreur handling")
    void testErrorHandling() {
        System.out.println("Test 13: Gestion des erreurs");

        // Tester executeProtected
        String result = ErrorHandler.executeProtected("Test operation", () -> {
            if (!ValidationService.isValidEmail("invalid"))
                throw new IllegalArgumentException("Email invalide");
            return "Succès";
        });

        // Devrait gérer l'erreur silencieusement
        assertNull(result);

        System.out.println("✓ Gestion d'erreurs OK");
    }

    @Test
    @Order(14)
    @DisplayName("14: Scénario d'intégration complet")
    void testCompleteIntegration() {
        System.out.println("Test 14: Scénario d'intégration complet");

        try {
            // 1. Valider l'entrée
            if (!ValidationService.isValidPassword(testPassword)) {
                throw new Exception("Mot de passe invalide");
            }

            // 2. Hasher
            String hashedPassword = EncryptionService.hashPassword(testPassword);

            // 3. Vérifier
            assertTrue(EncryptionService.verifyPassword(testPassword, hashedPassword));

            // 4. Logger
            AuditLogger.logUserAction("TEST_USER_1", "INTEGRATION_TEST", 
                "Test d'intégration complet réussi");

            // 5. Créer une sauvegarde
            BackupService.createBackup();

            // 6. Valider contraintes
            DatabaseConstraints.validateConstraints();

            System.out.println("✓ Scénario d'intégration réussi");

        } catch (Exception e) {
            fail("Erreur dans le scénario d'intégration: " + e.getMessage());
        }
    }

    @Test
    @Order(15)
    @DisplayName("15: État du système")
    void testSystemStatus() {
        System.out.println("Test 15: État du système");

        // Vérifier les sauvegardes
        String[] backups = BackupService.getAvailableBackups();
        System.out.println("  - Sauvegardes: " + backups.length);

        // Vérifier la version
        int version = DatabaseMigration.getCurrentVersion();
        System.out.println("  - Version BD: " + version);

        // Valider l'intégrité
        boolean integrity = DatabaseConstraints.validateConstraints();
        System.out.println("  - Intégrité: " + (integrity ? "OK" : "PROBLÈME"));

        assertTrue(integrity);
        System.out.println("✓ État du système OK");
    }
}
