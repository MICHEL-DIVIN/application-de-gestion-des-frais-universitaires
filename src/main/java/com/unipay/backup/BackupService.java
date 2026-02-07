package com.unipay.backup;

import com.unipay.audit.AuditLogger;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Timer;
import java.util.TimerTask;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Service de sauvegarde automatique et restauration de la base de données
 */
public class BackupService {
    private static final String BACKUP_DIR = "backups/";
    private static final String DATABASE_FILE = "unipay.db";
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static Timer backupTimer;

    static {
        initializeBackupDirectory();
    }

    /**
     * Initialise le répertoire de sauvegarde
     */
    private static void initializeBackupDirectory() {
        try {
            File backupDir = new File(BACKUP_DIR);
            if (!backupDir.exists()) {
                backupDir.mkdirs();
                System.out.println("Répertoire de sauvegarde créé: " + BACKUP_DIR);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de la création du répertoire de sauvegarde: " + e.getMessage());
        }
    }

    /**
     * Crée une sauvegarde manuelle de la base de données
     */
    public static String createBackup() {
        try {
            String timestamp = LocalDateTime.now().format(dateFormatter);
            String backupFilename = BACKUP_DIR + "backup_" + timestamp + ".zip";
            
            backupDatabase(backupFilename);
            AuditLogger.logBackupOperation("MANUAL_BACKUP", "SUCCESS", backupFilename);
            
            System.out.println("Sauvegarde créée avec succès: " + backupFilename);
            return backupFilename;
        } catch (Exception e) {
            AuditLogger.logBackupOperation("MANUAL_BACKUP", "FAILED", e.getMessage());
            System.err.println("Erreur lors de la création de la sauvegarde: " + e.getMessage());
            return null;
        }
    }

    /**
     * Crée une sauvegarde automatique (appelée périodiquement)
     */
    private static void backupDatabase(String filename) throws IOException {
        File sourceFile = new File(DATABASE_FILE);
        
        if (!sourceFile.exists()) {
            throw new FileNotFoundException("Base de données non trouvée: " + DATABASE_FILE);
        }

        try (FileInputStream fis = new FileInputStream(sourceFile);
             FileOutputStream fos = new FileOutputStream(filename);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            
            ZipEntry entry = new ZipEntry(DATABASE_FILE);
            zos.putNextEntry(entry);
            
            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                zos.write(buffer, 0, length);
            }
            
            zos.closeEntry();
        }
    }

    /**
     * Restaure la base de données à partir d'une sauvegarde
     */
    public static boolean restoreBackup(String backupFilename) {
        try {
            if (!new File(backupFilename).exists()) {
                throw new FileNotFoundException("Fichier de sauvegarde non trouvé: " + backupFilename);
            }

            // Créer une sauvegarde avant restauration
            String preRestoreBackup = BACKUP_DIR + "pre_restore_" + 
                                     LocalDateTime.now().format(dateFormatter) + ".zip";
            backupDatabase(preRestoreBackup);
            
            // Restaurer depuis le backup
            java.util.zip.ZipInputStream zis = new java.util.zip.ZipInputStream(
                new FileInputStream(backupFilename));
            java.util.zip.ZipEntry entry;
            
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.getName().equals(DATABASE_FILE)) {
                    Files.copy(zis, Paths.get(DATABASE_FILE), 
                             StandardCopyOption.REPLACE_EXISTING);
                    break;
                }
            }
            zis.close();
            
            AuditLogger.logBackupOperation("RESTORE", "SUCCESS", backupFilename);
            System.out.println("Restauration réussie depuis: " + backupFilename);
            return true;
        } catch (Exception e) {
            AuditLogger.logBackupOperation("RESTORE", "FAILED", e.getMessage());
            System.err.println("Erreur lors de la restauration: " + e.getMessage());
            return false;
        }
    }

    /**
     * Planifie une sauvegarde automatique
     */
    public static void scheduleAutomaticBackups(long intervalHours) {
        if (backupTimer != null) {
            backupTimer.cancel();
        }

        backupTimer = new Timer("BackupScheduler", true);
        long intervalMillis = intervalHours * 60 * 60 * 1000;

        backupTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    String timestamp = LocalDateTime.now().format(dateFormatter);
                    String backupFilename = BACKUP_DIR + "auto_backup_" + timestamp + ".zip";
                    
                    backupDatabase(backupFilename);
                    AuditLogger.logBackupOperation("AUTO_BACKUP", "SUCCESS", backupFilename);
                    
                    System.out.println("Sauvegarde automatique créée: " + backupFilename);
                    
                    // Nettoyer les anciennes sauvegardes (garder les 30 dernières)
                    cleanOldBackups(30);
                } catch (Exception e) {
                    AuditLogger.logBackupOperation("AUTO_BACKUP", "FAILED", e.getMessage());
                    System.err.println("Erreur lors de la sauvegarde automatique: " + e.getMessage());
                }
            }
        }, intervalMillis, intervalMillis);

        System.out.println("Sauvegarde automatique planifiée toutes les " + intervalHours + " heures");
    }

    /**
     * Nettoie les anciennes sauvegardes en conservant les plus récentes
     */
    private static void cleanOldBackups(int keepCount) {
        try {
            File backupDirFile = new File(BACKUP_DIR);
            File[] backups = backupDirFile.listFiles((dir, name) -> name.endsWith(".zip"));
            
            if (backups != null && backups.length > keepCount) {
                // Trier par date de modification (plus récent en premier)
                java.util.Arrays.sort(backups, (a, b) -> 
                    Long.compare(b.lastModified(), a.lastModified()));
                
                // Supprimer les plus anciens
                for (int i = keepCount; i < backups.length; i++) {
                    if (backups[i].delete()) {
                        System.out.println("Ancienne sauvegarde supprimée: " + backups[i].getName());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du nettoyage des sauvegardes: " + e.getMessage());
        }
    }

    /**
     * Obtient la liste des sauvegardes disponibles
     */
    public static String[] getAvailableBackups() {
        try {
            File backupDir = new File(BACKUP_DIR);
            File[] backups = backupDir.listFiles((dir, name) -> name.endsWith(".zip"));
            
            if (backups == null) {
                return new String[0];
            }
            
            String[] backupNames = new String[backups.length];
            for (int i = 0; i < backups.length; i++) {
                backupNames[i] = backups[i].getName();
            }
            
            // Trier par date de modification (plus récent en premier)
            java.util.Arrays.sort(backupNames);
            java.util.Collections.reverse(java.util.Arrays.asList(backupNames));
            
            return backupNames;
        } catch (Exception e) {
            System.err.println("Erreur lors de la lecture des sauvegardes: " + e.getMessage());
            return new String[0];
        }
    }

    /**
     * Obtient la taille d'une sauvegarde
     */
    public static long getBackupSize(String backupFilename) {
        File backupFile = new File(BACKUP_DIR + backupFilename);
        return backupFile.exists() ? backupFile.length() : 0;
    }

    /**
     * Obtient la date de modification d'une sauvegarde
     */
    public static String getBackupDate(String backupFilename) throws IOException {
        File backupFile = new File(BACKUP_DIR + backupFilename);
        if (backupFile.exists()) {
            LocalDateTime dateTime = LocalDateTime.ofInstant(
                java.nio.file.Files.getLastModifiedTime(backupFile.toPath())
                    .toInstant(),
                java.time.ZoneId.systemDefault()
            );
            return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        return "Inconnu";
    }

    /**
     * Arrête le service de sauvegarde automatique
     */
    public static void stopAutomaticBackups() {
        if (backupTimer != null) {
            backupTimer.cancel();
            System.out.println("Service de sauvegarde automatique arrêté");
        }
    }

    /**
     * Obtient le répertoire de sauvegarde
     */
    public static String getBackupDirectory() {
        return BACKUP_DIR;
    }
}
