package com.unipay.tests;

import com.unipay.backup.BackupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour le service de sauvegarde
 */
@DisplayName("Backup Service Tests")
public class BackupServiceTest {

    @BeforeEach
    void setUp() {
        // Initialisation avant chaque test
    }

    @Test
    @DisplayName("Vérifier l'initialisation du répertoire de sauvegarde")
    void testBackupDirectoryInitialization() {
        File backupDir = new File(BackupService.getBackupDirectory());
        assertTrue(backupDir.exists());
        assertTrue(backupDir.isDirectory());
    }

    @Test
    @DisplayName("Obtenir le répertoire de sauvegarde")
    void testGetBackupDirectory() {
        String backupDir = BackupService.getBackupDirectory();
        assertNotNull(backupDir);
        assertTrue(backupDir.endsWith("/") || backupDir.endsWith("\\"));
    }

    @Test
    @DisplayName("Lister les sauvegardes disponibles")
    void testGetAvailableBackups() {
        String[] backups = BackupService.getAvailableBackups();
        assertNotNull(backups);
        // La liste peut être vide initialement
    }

    @Test
    @DisplayName("Obtenir la taille d'une sauvegarde")
    void testGetBackupSize() {
        // Ce test ne peut être valide que si une sauvegarde existe
        String[] backups = BackupService.getAvailableBackups();
        if (backups.length > 0) {
            long size = BackupService.getBackupSize(backups[0]);
            assertTrue(size >= 0);
        }
    }

    @Test
    @DisplayName("Obtenir la date d'une sauvegarde")
    void testGetBackupDate() {
        String[] backups = BackupService.getAvailableBackups();
        if (backups.length > 0) {
            String date = BackupService.getBackupDate(backups[0]);
            assertNotNull(date);
            assertNotEquals("Inconnu", date);
        }
    }

    @Test
    @DisplayName("Planifier les sauvegardes automatiques")
    void testScheduleAutomaticBackups() {
        // Test que la planification ne lance pas d'exception
        assertDoesNotThrow(() -> BackupService.scheduleAutomaticBackups(1));
        
        // Arrêter le service
        BackupService.stopAutomaticBackups();
    }

    @Test
    @DisplayName("Arrêter les sauvegardes automatiques")
    void testStopAutomaticBackups() {
        BackupService.scheduleAutomaticBackups(1);
        assertDoesNotThrow(() -> BackupService.stopAutomaticBackups());
    }

    @Test
    @DisplayName("Valider le format des noms de fichier de sauvegarde")
    void testBackupFilenameFormat() {
        String[] backups = BackupService.getAvailableBackups();
        for (String backup : backups) {
            assertTrue(backup.endsWith(".zip"));
            assertTrue(backup.startsWith("backup_") || 
                      backup.startsWith("auto_backup_") || 
                      backup.startsWith("pre_restore_"));
        }
    }
}
