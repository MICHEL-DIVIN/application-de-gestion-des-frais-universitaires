# Guide d'Implémentation de la Sécurité - UniPayGestion

## Vue d'ensemble

Ce document décrit l'implémentation des fonctionnalités de sécurité et d'intégrité des données pour le système UniPayGestion. Ce module est **CRITIQUE** pour la production.

## 1. Service de Validation (ValidationService)

### Objectif
Valider toutes les entrées utilisateur côté serveur pour prévenir:
- Les injections SQL
- Les attaques XSS
- La corruption de données

### Méthodes principales

#### Validation d'Email
```java
if (ValidationService.isValidEmail("user@example.com")) {
    // Traiter l'email valide
}
```

#### Validation de Mot de Passe
```java
if (ValidationService.isValidPassword("SecurePass123!")) {
    // Accepter le mot de passe
}
// Doit contenir: 8+ chars, majuscules, minuscules, chiffres, caractères spéciaux
```

#### Nettoyage de l'Entrée
```java
String userInput = "'; DROP TABLE users; --";
String safe = ValidationService.sanitizeInput(userInput);
// Résultat: "DROP TABLE users --" (caractères dangereux supprimés)
```

### Patterns de Validation

| Type | Pattern | Exemple |
|------|---------|---------|
| Email | `^[A-Za-z0-9+_.-]+@(.+)$` | user@example.com |
| Téléphone | `^[0-9+\-\s()]{7,}$` | +33 1 23 45 67 89 |
| Utilisateur | `^[a-zA-Z0-9_]{3,20}$` | john_doe |
| Montant | Décimal positif, max 2 décimales | 1000.50 |
| Nom | 2-100 caractères | Jean Dupont |

### Intégration dans les Contrôleurs

```java
@FXML
void handleRegistration() {
    String email = emailField.getText();
    
    // Valider d'abord
    if (!ValidationService.isValidEmail(email)) {
        String error = ValidationService.getValidationError("email", email);
        ErrorHandler.showErrorDialog(error);
        return;
    }
    
    // Puis traiter
    // ...
}
```

## 2. Service de Cryptage (EncryptionService)

### Objectif
Protéger les données sensibles avec:
- **AES-256**: Chiffrement des données
- **SHA-256 + Salt**: Hashage des mots de passe
- **SecureRandom**: Génération de tokens

### Cas d'Utilisation

#### Hashage de Mot de Passe à l'Enregistrement
```java
String password = passwordField.getText();
String hashedPassword = EncryptionService.hashPassword(password);
// Stocker: hashedPassword (jamais le mot de passe en clair)
```

#### Vérification du Mot de Passe à la Connexion
```java
String storedHash = getUserFromDatabase(username).getPasswordHash();
String enteredPassword = passwordField.getText();

if (EncryptionService.verifyPassword(enteredPassword, storedHash)) {
    // Connexion réussie
} else {
    // Connexion échouée
}
```

#### Chiffrement de Données Sensibles
```java
String sensitiveData = "Numéro de compte: 12345678";
String encrypted = EncryptionService.encrypt(sensitiveData);
// Stocker: encrypted
// Au déchiffrement:
String decrypted = EncryptionService.decrypt(encrypted);
```

#### Génération de Token Sécurisé
```java
String sessionToken = EncryptionService.generateSecureToken();
// Utiliser pour les sessions, résets de mot de passe, etc.
```

### Algorithmes Utilisés

| Operation | Algorithm | Key Size | Salt |
|-----------|-----------|----------|------|
| Encryption | AES-ECB | 256-bit | - |
| Password Hash | SHA-256 | - | 16 bytes |
| Token | SecureRandom | - | - |

### Considérations de Sécurité

- **Ne jamais stocker les mots de passe en clair**
- **Toujours utiliser des salts pour le hashage**
- **Utiliser des tokens cryptographiquement sûrs**
- **Implémenter une rotation de clés**

## 3. Gestionnaire de Transactions (TransactionManager)

### Objectif
Garantir l'intégrité des données avec ACID:
- **Atomicité**: Tout ou rien
- **Cohérence**: État valide
- **Isolation**: Transactions indépendantes
- **Durabilité**: Persistance

### Utilisation Simple

```java
try {
    TransactionManager.beginTransaction();
    
    // Opérations sur la BD
    studentDAO.add(student);
    classDAO.update(aClass);
    
    TransactionManager.commit();
} catch (SQLException e) {
    TransactionManager.rollback();
    ErrorHandler.handleDatabaseError("Opération", e);
}
```

### Utilisation avec Callback (Recommandée)

```java
try {
    Student result = TransactionManager.executeInTransaction(() -> {
        studentDAO.add(student);
        classDAO.update(aClass);
        return studentDAO.findById(student.getId());
    });
} catch (SQLException e) {
    // Le rollback est automatique
    ErrorHandler.handleDatabaseError("Opération", e);
}
```

### Savepoints (Rollback Partiels)

```java
TransactionManager.beginTransaction();
studentDAO.add(student1);
String savepoint = TransactionManager.createSavepoint("after_student1");

try {
    studentDAO.add(student2); // Peut échouer
    TransactionManager.commit();
} catch (SQLException e) {
    // Revenir au savepoint (student2 annulée, student1 conservée)
    TransactionManager.rollbackToSavepoint(savepoint);
    TransactionManager.commit();
}
```

### Niveaux d'Isolation

```java
// SERIALIZABLE: Maximum de sécurité, minimum de performance
TransactionManager.setIsolationLevel(Connection.TRANSACTION_SERIALIZABLE);

// REPEATABLE_READ: Bon compromis
TransactionManager.setIsolationLevel(Connection.TRANSACTION_REPEATABLE_READ);

// READ_COMMITTED: Plus rapide
TransactionManager.setIsolationLevel(Connection.TRANSACTION_READ_COMMITTED);
```

## 4. Gestionnaire d'Erreurs (ErrorHandler)

### Types d'Erreurs

```java
enum ErrorType {
    VALIDATION_ERROR,      // Données invalides
    DATABASE_ERROR,        // Erreur BD
    AUTHENTICATION_ERROR,  // Authentification échouée
    AUTHORIZATION_ERROR,   // Pas de permissions
    ENCRYPTION_ERROR,      // Problème crypto
    FILE_ERROR,           // Problème fichier
    NETWORK_ERROR,        // Problème réseau
    UNKNOWN_ERROR         // Inconnu
}
```

### Affichage d'Erreurs

```java
try {
    // Opération
} catch (ValidationException e) {
    ErrorHandler.handleValidationError("Enregistrement", e.getMessage());
    // Affiche une alerte ET log dans l'audit
} catch (SQLException e) {
    ErrorHandler.handleDatabaseError("Requête", e);
} catch (Exception e) {
    ErrorHandler.handleError(e);
}
```

### Exécution Protégée

```java
// Exécution avec gestion automatique d'erreurs
String result = ErrorHandler.executeProtected(
    "Opération sensible",
    () -> {
        // Code susceptible de lever des exceptions
        return complexOperation();
    }
);

if (result == null) {
    // Erreur gérée automatiquement
}
```

### Boîtes de Dialogue

```java
// Erreur
ErrorHandler.showErrorDialog("Une erreur s'est produite", "Détails...");

// Avertissement
ErrorHandler.showWarning("Attention", "Opération irréversible");

// Information
ErrorHandler.showInfo("Succès", "Opération réussie");

// Confirmation
if (ErrorHandler.showConfirmation("Confirmation", "Êtes-vous sûr?")) {
    // Utilisateur a cliqué OK
}
```

## 5. Service de Journalisation (AuditLogger)

### Objectif
Maintenir un audit complet de toutes les opérations pour:
- La conformité réglementaire
- La détection des anomalies
- L'investigation des incidents

### Logging par Type d'Opération

#### Actions Utilisateur
```java
AuditLogger.logUserAction(
    userId,
    "LOGIN",
    "Connexion réussie depuis IP: 192.168.1.1"
);
```

#### Accès aux Ressources
```java
AuditLogger.logResourceAccess(
    userId,
    "/student/view/123",
    "READ"
);
```

#### Tentatives d'Authentification
```java
AuditLogger.logAuthenticationAttempt(
    "john_doe",
    true,  // success
    "Connexion réussie"
);
```

#### Modifications de Données
```java
AuditLogger.logDataModification(
    userId,
    "student",
    studentId,
    "email=old@example.com",
    "email=new@example.com"
);
```

#### Transactions Financières
```java
AuditLogger.logFinancialTransaction(
    paymentId,
    "PAYMENT",
    1500.00,
    studentId,
    accountId,
    "SUCCESS"
);
```

#### Accès Non Autorisé
```java
AuditLogger.logUnauthorizedAccess(
    userId,
    "/admin/dashboard",
    "Permissions insuffisantes"
);
```

### Localisation des Logs

Les logs sont stockés dans: `logs/audit/audit_*.log`
- **Fichiers rotatifs**: 10 fichiers de 1MB chacun
- **Format**: `[TIMESTAMP] [LEVEL] [LOGGER] message`
- **Exemple**: `[2024-01-15 10:30:45] [INFO] [AuditLogger] User login: john_doe`

### Export d'Audit

```java
// Exporter les logs d'une période
AuditLogger.exportAuditLog(
    "audit_report_jan2024.txt",
    LocalDate.of(2024, 1, 1),
    LocalDate.of(2024, 1, 31)
);
```

## 6. Contraintes de Base de Données (DatabaseConstraints)

### Activation des Clés Étrangères

```java
DatabaseConstraints.enableForeignKeys();
// Important pour SQLite - doit être appelé au démarrage
```

### Types de Contraintes

#### Clés Étrangères
```java
// Automatiquement créées
// Student.class_id → Class.id
// Payment.student_id → Student.id
```

#### Unique
```java
// Automatiquement créées
// user.email UNIQUE
// user.username UNIQUE
// student.email UNIQUE
```

#### Not Null
```java
// Colonnes essentielles
// user: username, email, password, role
// student: first_name, last_name, class_id
```

### Validation d'Intégrité

```java
// Vérifier l'intégrité totale de la BD
if (DatabaseConstraints.validateConstraints()) {
    System.out.println("Base de données valide");
} else {
    System.err.println("Problèmes d'intégrité détectés");
}
```

### Affichage des Contraintes

```java
// Afficher toutes les FK
DatabaseConstraints.printForeignKeyInfo();

// Afficher tous les index
DatabaseConstraints.printIndexInfo();
```

## 7. Migrations de Base de Données (DatabaseMigration)

### Concepts

Les migrations permettent de versionner le schéma de la BD:
- Historique des changements
- Rollback sûr
- Déploiement reproductible

### Initialisation

```java
// Doit être appelé au démarrage
DatabaseMigration.initializeMigrationsTable();
```

### Exécuter une Migration

```java
String migrationSQL = """
    ALTER TABLE student ADD COLUMN phone TEXT;
    ALTER TABLE student ADD COLUMN address TEXT;
    """;

if (DatabaseMigration.executeMigration("001_add_contact_fields", migrationSQL)) {
    System.out.println("Migration réussie");
}
```

### Afficher l'Historique

```java
DatabaseMigration.printMigrationHistory();
// Output:
// Ver  Nom                      Date                    Temps (ms)
// 1    001_initial_schema       2024-01-15 10:00:00    245
// 2    002_add_users_table      2024-01-16 11:30:00    180
```

### Obtenir la Version Actuelle

```java
int version = DatabaseMigration.getCurrentVersion();
// Utile pour les déploiements
```

## 8. Service de Sauvegarde (BackupService)

### Objectif
Protéger contre la perte de données par:
- Sauvegardes manuelles
- Sauvegardes automatiques planifiées
- Restauration facile

### Sauvegarde Manuelle

```java
// Créer une sauvegarde maintenant
String backupFile = BackupService.createBackup();
// Résultat: "backups/backup_2024-01-15_14-30-45.zip"
```

### Sauvegardes Automatiques

```java
// Planifier des sauvegardes toutes les 24 heures
BackupService.scheduleAutomaticBackups(24);

// Arrêter les sauvegardes
BackupService.stopAutomaticBackups();
```

### Restauration

```java
// Restaurer depuis une sauvegarde
if (BackupService.restoreBackup("backups/backup_2024-01-15_14-30-45.zip")) {
    System.out.println("Restauration réussie");
} else {
    System.err.println("Erreur lors de la restauration");
}
```

### Lister les Sauvegardes

```java
String[] backups = BackupService.getAvailableBackups();
for (String backup : backups) {
    long size = BackupService.getBackupSize(backup);
    String date = BackupService.getBackupDate(backup);
    System.out.println(backup + " (" + size + " bytes) - " + date);
}
```

### Politique de Rétention

Les sauvegardes sont conservées par ordre de récence:
- **Garder**: Les 30 dernières sauvegardes
- **Supprimer**: Les plus anciennes automatiquement
- **Format**: ZIP compressé pour économiser l'espace

## 9. Meilleures Pratiques de Sécurité

### Validation
1. ✅ Valider **TOUS** les inputs utilisateur
2. ✅ Utiliser `ValidationService` dans les contrôleurs
3. ✅ Afficher les erreurs sans révéler les détails d'implémentation
4. ❌ Ne jamais faire confiance aux données du client

### Authentification & Cryptage
1. ✅ Hasher **TOUJOURS** les mots de passe avec `EncryptionService`
2. ✅ Utiliser des salts (16+ bytes)
3. ✅ Implémenter une politique de complexité de mot de passe
4. ✅ Chiffrer les données sensibles (numéros de compte, etc.)
5. ❌ Ne jamais stocker les mots de passe en clair

### Transactions
1. ✅ Utiliser `TransactionManager` pour les opérations multi-étapes
2. ✅ Implémenter les savepoints pour les opérations complexes
3. ✅ Toujours committer ou rollback explicitement
4. ✅ Gérer les `SQLException`
5. ❌ Ne jamais laisser les transactions ouvertes

### Audit & Monitoring
1. ✅ Logger **TOUS** les accès aux données sensibles
2. ✅ Utiliser `AuditLogger` pour les événements importants
3. ✅ Exporter régulièrement les logs d'audit
4. ✅ Monitorer les tentatives d'accès non autorisées
5. ❌ Ne pas dépendre uniquement des logs système

### Sauvegarde & Récupération
1. ✅ Planifier les sauvegardes automatiques
2. ✅ Tester régulièrement les restaurations
3. ✅ Stocker les sauvegardes en lieu sûr
4. ✅ Implémenter une politique de rétention
5. ❌ Ne pas garder de sauvegardes non chiffrées

## 10. Checklist de Déploiement en Production

- [ ] Tester tous les cas d'erreur
- [ ] Activer les contraintes d'intégrité (`DatabaseConstraints.enableForeignKeys()`)
- [ ] Exécuter toutes les migrations
- [ ] Effectuer une sauvegarde de sécurité
- [ ] Mettre en place la sauvegarde automatique (24h)
- [ ] Vérifier les logs d'audit
- [ ] Tester la restauration depuis une sauvegarde
- [ ] Documenter les procédures de sécurité
- [ ] Former les administrateurs
- [ ] Implémenter la monitoring des logs

## Support

Pour les questions ou problèmes:
1. Vérifier les logs: `logs/audit/`
2. Valider l'intégrité: `DatabaseConstraints.validateConstraints()`
3. Consulter la documentation en ligne
4. Contacter l'équipe de sécurité

---

**Version**: 1.0  
**Date**: Janvier 2024  
**Status**: Production Ready
