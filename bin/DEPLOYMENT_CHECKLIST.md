# Checklist de Déploiement en Production - Phase 8
## Module: Intégrité Données & Sécurité

**Date de Déploiement**: _______________  
**Version**: 1.0  
**Responsable**: _______________

---

## 1. PRÉ-DÉPLOIEMENT (24h avant)

### Sauvegardes et Récupération
- [ ] Effectuer une sauvegarde complète
  ```java
  String backup = BackupService.createBackup();
  // Vérifier: backups/backup_YYYY-MM-DD_HH-mm-ss.zip existe
  ```
- [ ] Vérifier la restauration
  ```java
  BackupService.restoreBackup("backups/backup_YYYY-MM-DD_HH-mm-ss.zip");
  // Tester avec données de test
  ```
- [ ] Archiver le backup en lieu sûr
- [ ] Documenter le chemin du backup

### Tests
- [ ] Exécuter les tests unitaires
  ```bash
  mvn test
  # Résultat attendu: 30+ tests ✅
  ```
- [ ] Exécuter les tests d'intégration
  ```bash
  mvn test -DexcludedGroups=integration
  # Tous les tests doivent passer
  ```
- [ ] Tester manuellement les flux critiques
  - [ ] Enregistrement utilisateur
  - [ ] Connexion
  - [ ] Modification étudiant
  - [ ] Création paiement

### Configuration
- [ ] Vérifier `security.properties`
  - [ ] `deployment.mode=PRODUCTION`
  - [ ] `backup.automatic.enabled=true`
  - [ ] `audit.enabled=true`
  - [ ] `database.foreign.keys.enabled=true`
- [ ] Vérifier les permissions de répertoire
  - [ ] `logs/audit/` accessible en écriture
  - [ ] `backups/` accessible en lecture/écriture
- [ ] Vérifier les logs
  - [ ] `logs/audit/` contient les logs récents
  - [ ] Pas d'erreurs critiques

---

## 2. JOUR DU DÉPLOIEMENT

### Avant le Go-Live
- [ ] Arrêter l'application actuelle
- [ ] Créer une sauvegarde finale
  ```java
  BackupService.createBackup();
  ```
- [ ] Déployer la nouvelle version
- [ ] Vérifier les permissions des fichiers

### Initialisation du Système
- [ ] Initialiser les services de sécurité
  ```java
  SecurityIntegration.initializeSecurity();
  // Devrait afficher: ✓ Système de Sécurité Prêt
  ```
- [ ] Valider l'intégrité de la BD
  ```java
  boolean ok = DatabaseConstraints.validateConstraints();
  // ok == true obligatoire
  ```
- [ ] Activer les clés étrangères
  ```java
  DatabaseConstraints.enableForeignKeys();
  ```
- [ ] Exécuter les migrations
  ```java
  DatabaseMigration.printMigrationHistory();
  // Vérifier version actuelle
  ```
- [ ] Vérifier les sauvegardes
  ```java
  String[] backups = BackupService.getAvailableBackups();
  // Devrait contenir au moins 1 backup récent
  ```

### Tests Post-Déploiement
- [ ] Tester enregistrement utilisateur
  - [ ] Validation email ✓
  - [ ] Mot de passe hashé ✓
  - [ ] Log audit créé ✓
- [ ] Tester connexion
  - [ ] Mot de passe vérifié correctement ✓
  - [ ] Session créée ✓
  - [ ] Tentative échouée loggée ✓
- [ ] Tester opération BD
  - [ ] Transaction réussie ✓
  - [ ] Rollback en cas d'erreur ✓
  - [ ] Log audit créé ✓
- [ ] Vérifier les logs
  - [ ] Logs d'audit générés ✓
  - [ ] Pas d'erreurs critiques ✓

### Monitoring Initial (1h après)
- [ ] Vérifier la disponibilité
  - [ ] Application répond ✓
  - [ ] BD accessible ✓
- [ ] Vérifier les logs
  ```bash
  tail -f logs/audit/audit_*.log
  # Devrait voir les opérations
  ```
- [ ] Vérifier les performances
  - [ ] Temps de réponse acceptable
  - [ ] Pas de erreurs
  - [ ] Pas de fuite mémoire visible

---

## 3. APRÈS DÉPLOIEMENT (24h)

### Vérifications
- [ ] État du système
  ```java
  SecurityIntegration.printSecurityStatus();
  ```
- [ ] Vérifier les sauvegardes automatiques
  ```java
  String[] backups = BackupService.getAvailableBackups();
  // Devrait avoir créé une sauvegarde automatique
  ```
- [ ] Exporter un rapport d'audit
  ```java
  AuditLogger.exportAuditLog("audit_report.txt", 
    LocalDate.now().minusDays(1), LocalDate.now());
  ```
- [ ] Analyser les performances
  - [ ] Logs d'erreurs?
  - [ ] Performances acceptables?
  - [ ] Transactions longues?

### Ajustements
- [ ] Affiner les paramètres si nécessaire
  - [ ] Intervalle de backup (24h recommandé)
  - [ ] Niveau d'isolation des transactions
  - [ ] Verbosité du logging
- [ ] Optimiser si nécessaire
  - [ ] Ajouter des index si requêtes lentes
  - [ ] Archiver les anciens logs si volumineux

---

## 4. EN CONTINU

### Tâches Quotidiennes
- [ ] Vérifier les backups
  ```bash
  ls -la backups/
  # Devrait avoir sauvegarde récente
  ```
- [ ] Monitorer les logs d'audit
  ```bash
  tail logs/audit/audit_*.log
  # Chercher les erreurs ou accès suspects
  ```
- [ ] Vérifier l'intégrité
  ```java
  DatabaseConstraints.validateConstraints();
  ```

### Tâches Hebdomadaires
- [ ] Exporter un rapport d'audit
  ```java
  AuditLogger.exportAuditLog("audit_week_" + date + ".txt", 
    startOfWeek, endOfWeek);
  ```
- [ ] Vérifier les migrations
  ```java
  DatabaseMigration.printMigrationHistory();
  ```
- [ ] Analyser les performances
  - [ ] Temps réponse moyen?
  - [ ] Nombre d'erreurs?
  - [ ] Taille des logs?

### Tâches Mensuelles
- [ ] Archiver les sauvegardes anciennes
  ```java
  BackupService.cleanOldBackups(30);
  // Garde 30, supprime les plus anciennes
  ```
- [ ] Archiver les logs d'audit anciens
  ```bash
  # Compresser et archiver les logs > 30 jours
  ```
- [ ] Générer un rapport de sécurité
  ```java
  SecurityIntegration.generateAuditReport();
  ```

---

## 5. PROCÉDURES D'URGENCE

### En Cas d'Erreur de Production

#### Étape 1: Isoler le Problème (5 min)
- [ ] Arrêter l'application
- [ ] Vérifier les logs
  ```bash
  tail -n 100 logs/audit/audit_*.log | grep ERROR
  ```
- [ ] Vérifier l'intégrité BD
  ```java
  DatabaseConstraints.validateConstraints();
  ```

#### Étape 2: Restaurer (10 min)
```java
// Restaurer depuis la dernière sauvegarde réussie
String[] backups = BackupService.getAvailableBackups();
// Choisir la sauvegarde la plus récente avant l'erreur
BackupService.restoreBackup(backups[0]);
```

#### Étape 3: Redémarrer (5 min)
```java
SecurityIntegration.initializeSecurity();
// Attendre la confirmation: ✓ Système de Sécurité Prêt
```

#### Étape 4: Vérifier (5 min)
- [ ] Application démarre sans erreurs
- [ ] Tests fonctionnels passent
- [ ] Logs normaux

**Temps total récupération: ~25 minutes**

### En Cas de Compromission Sécurité

#### Immédiat
- [ ] Arrêter l'application
- [ ] Notifier l'équipe de sécurité
- [ ] Exporter les logs d'audit complets
  ```java
  AuditLogger.exportAuditLog("security_incident.txt",
    LocalDate.now().minusDays(7), LocalDate.now());
  ```

#### Analyse
- [ ] Examiner les logs d'audit pour activités suspectes
- [ ] Vérifier les accès non autorisés
- [ ] Identifier les données compromises

#### Récupération
- [ ] Restaurer depuis backup sûr
- [ ] Réinitialiser les mots de passe
- [ ] Forcer nouvelle authentification utilisateurs

---

## 6. CHECKLIST FINALE

### Avant Go-Live
- [ ] Tous les tests passent
- [ ] Configuration correcte
- [ ] Backup effectué
- [ ] Plan de restauration testé
- [ ] Documentation mise à jour
- [ ] Équipe formée

### Go-Live
- [ ] Déploiement réussi
- [ ] Initialisation réussie
- [ ] Tests post-déploiement passent
- [ ] Monitoring actif

### Production Stable (24h)
- [ ] Pas d'erreurs critiques
- [ ] Performances acceptables
- [ ] Sauvegardes fonctionnelles
- [ ] Audit trail complet

### Sign-Off
- [ ] Responsable déploiement: _______________
- [ ] Date: _______________
- [ ] Statut: ☐ SUCCÈS   ☐ PROBLÈME

---

## 7. CONTACTS D'URGENCE

| Rôle | Nom | Téléphone | Email |
|------|-----|-----------|-------|
| Chef Projet | _____________ | _____________ | _____________ |
| Admin BD | _____________ | _____________ | _____________ |
| Responsable Sécurité | _____________ | _____________ | _____________ |
| Support 24/7 | _____________ | _____________ | _____________ |

---

## 8. NOTES ET PROBLÈMES

### Problèmes Rencontrés
```
_________________________________________________________________
_________________________________________________________________
_________________________________________________________________
```

### Solutions Appliquées
```
_________________________________________________________________
_________________________________________________________________
_________________________________________________________________
```

### Améliorations Futures
```
_________________________________________________________________
_________________________________________________________________
_________________________________________________________________
```

---

**Document signé le**: _______________  
**Responsable**: _______________  
**Approuvé par**: _______________

---

## Annexes

### A. Commandes Utiles
```bash
# Vérifier les logs
tail -f logs/audit/audit_*.log

# Vérifier les sauvegardes
ls -la backups/

# Vérifier la taille de la BD
ls -la *.db

# Archiver les logs
tar czf logs_archive.tar.gz logs/

# Copier backup en lieu sûr
cp backups/backup_*.zip /mnt/backup_externe/
```

### B. Méthodes Java d'Urgence
```java
// État complet du système
SecurityIntegration.printSecurityStatus();

// Valider l'intégrité
DatabaseConstraints.validateConstraints();

// Créer une sauvegarde d'urgence
String backup = BackupService.createBackup();

// Restaurer
BackupService.restoreBackup("chemin/backup.zip");

// Exporter audit
AuditLogger.exportAuditLog("emergency_report.txt", 
  LocalDate.now().minusDays(30), LocalDate.now());
```

### C. Références
- Security Implementation: [SECURITY_IMPLEMENTATION.md](SECURITY_IMPLEMENTATION.md)
- Phase 8 Summary: [PHASE_8_IMPLEMENTATION_SUMMARY.md](PHASE_8_IMPLEMENTATION_SUMMARY.md)
- Configuration: [security.properties](security.properties)

---

**Dernière mise à jour**: Janvier 2024  
**Version**: 1.0
