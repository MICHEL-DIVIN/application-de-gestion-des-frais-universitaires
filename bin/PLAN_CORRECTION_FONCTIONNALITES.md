# 🔧 PLAN DE CORRECTION - FONCTIONNALITÉS MANQUANTES
## Roadmap Détaillée & Priorités

---

## 🎯 SOMMAIRE EXÉCUTIF

| Phase | Durée | Fonctionnalités | Impact |
|-------|-------|---|---|
| **🔴 CRITIQUE** | 2-3j | 6 items | **Blocker** |
| **🟡 HAUTE** | 1-2 semaines | 15 items | **V1 Stable** |
| **🟢 MOYENNE** | 2-3 semaines | 20 items | **V1.1** |
| **🔵 BASSE** | À discuter | 10 items | **V2** |

---

## 🔴 PHASE CRITIQUE (Bloquer Production) 
### Durée: 2-3 jours | Équipe: 1-2 devs

### ✋ STOPPER ICI - Résoudre d'abord

```javascript
┌─────────────────────────────────────────────┐
│ STATUS: ❌ APPLICATION NE COMPILE PAS       │
│ CAUSE: Maven ne peut télécharger deps       │
│ FIX: Configurer proxy ou offline mode       │
└─────────────────────────────────────────────┘
```

---

## TÂCHE 1: Résoudre Compilation Maven
**Priorité:** 🔴 CRITIQUE  
**Durée:** 2-4 heures  
**Responsable:** Dev Senior  

### Problème
```
Erreurs lors de `mvn clean compile`:
- org.openjfx:javafx-controls:jar:17.0.2 non téléchargé
- org.xerial:sqlite-jdbc:jar:3.42.0.0 non téléchargé
- Cause: java.net.UnknownHostException: repo.maven.apache.org
```

### Solutions (par ordre de priorité)

#### Option A: Configurer Proxy Maven (SI derrière firewall)
```xml
<!-- Éditer: ${MAVEN_HOME}/conf/settings.xml -->
<proxies>
  <proxy>
    <id>proxy</id>
    <active>true</active>
    <protocol>http</protocol>
    <host>votre.proxy.com</host>
    <port>8080</port>
  </proxy>
  <proxy>
    <id>https-proxy</id>
    <active>true</active>
    <protocol>https</protocol>
    <host>votre.proxy.com</host>
    <port>8080</port>
  </proxy>
</proxies>
```

#### Option B: Force Maven à utiliser le cache local
```bash
cd "d:\ Consultation\GESTION"

# Nettoyer cache Maven
rmdir /s %USERPROFILE%\.m2\repository

# Ou force offline (si dépendances en local)
mvn clean compile -o
```

#### Option C: Télécharger JAR manuellement
```bash
# Télécharger depuis Maven central
# JavaFX: https://search.maven.org/artifact/org.openjfx/javafx-controls/17.0.2/jar
# SQLite: https://search.maven.org/artifact/org.xerial/sqlite-jdbc/3.42.0.0/jar

# Placer dans: %USERPROFILE%\.m2\repository\org\...
```

#### Option D: Utiliser Gradle à la place
```gradle
// Remplacer pom.xml par build.gradle
plugins {
  id 'java'
  id 'org.openjfx.javafxmod' version '0.0.8'
}

repositories {
  mavenCentral()
}

dependencies {
  implementation 'org.openjfx:javafx-controls:17.0.2'
  implementation 'org.openjfx:javafx-fxml:17.0.2'
  implementation 'org.xerial:sqlite-jdbc:3.42.0.0'
}
```

### Vérification
```bash
mvn clean compile  # Doit passer sans erreurs
mvn javafx:run     # Doit lancer l'app
```

---

## TÂCHE 2: Implémenter StyleLoader.java
**Priorité:** 🔴 CRITIQUE  
**Durée:** 1-2 heures  
**Dépend de:** Tâche 1  
**Responsable:** Dev Frontend  

### Code à créer
```java
// File: src/main/java/com/unipay/util/StyleLoader.java
package com.unipay.util;

import javafx.scene.Scene;

public class StyleLoader {
    private static final String CSS_FOLDER = "/";

    /**
     * Applique les styles de base + login
     */
    public static void applyLoginStyles(Scene scene) {
        applyStyles(scene, 
            "style-modern.css",
            "unipay_login_css.css");
    }

    /**
     * Applique les styles dashboard complet
     */
    public static void applyDashboardStyles(Scene scene) {
        applyStyles(scene,
            "style-modern.css",
            "unipay_dashboard_css.css");
    }

    /**
     * Applique styles pour dialogs
     */
    public static void applyDialogStyles(Scene scene) {
        applyStyles(scene,
            "style-modern.css",
            "dialog-styles.css");
    }

    /**
     * Applique styles pour pages
     */
    public static void applyPageStyles(Scene scene) {
        applyStyles(scene,
            "style-modern.css",
            "pages-styles.css");
    }

    /**
     * Applique multiple CSS
     */
    private static void applyStyles(Scene scene, String... cssFiles) {
        try {
            for (String css : cssFiles) {
                String resource = StyleLoader.class.getResource(CSS_FOLDER + css);
                if (resource != null) {
                    scene.getStylesheets().add(resource);
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur chargement styles: " + e.getMessage());
        }
    }
}
```

### Mettre à jour Main.java
```java
// Dans Main.start():
FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
Parent root = loader.load();

Scene scene = new Scene(root);
StyleLoader.applyLoginStyles(scene);  // ← AJOUTER

primaryStage.setScene(scene);
```

---

## TÂCHE 3: Sécuriser Accès aux Données
**Priorité:** 🔴 CRITIQUE  
**Durée:** 4-6 heures  
**Dépend de:** Tâche 1  
**Responsable:** Dev Senior + Backend  

### Problème
Actuellement, tous les utilisateurs voient TOUTES les données.  
Les DAOs retournent tous les résultats sans filtre par utilisateur.

### Solution: Implémenter Row-Level Security

#### 1. Ajouter User Context
```java
// SessionManager.java - MODIFIER
public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
    
    public int getCurrentUserId() {
        return currentUser != null ? currentUser.getId() : 0;
    }
    
    public String getCurrentUserRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }
}
```

#### 2. Ajouter contrôle d'accès aux DAOs
```java
// Exemple: StudentDAO
public List<Student> findAll() throws SQLException {
    String role = SessionManager.getInstance().getCurrentUserRole();
    
    String sql;
    if ("ADMIN".equals(role)) {
        // Admin voit tout
        sql = "SELECT * FROM students";
    } else if ("TEACHER".equals(role)) {
        // Enseignant voit ses classes
        int userId = SessionManager.getInstance().getCurrentUserId();
        sql = "SELECT s.* FROM students s " +
              "INNER JOIN classes c ON s.class_id = c.id " +
              "WHERE c.teacher_id = ?";
    } else {
        // Autre: aucune donnée
        return new ArrayList<>();
    }
    
    // Exécuter requête
    ...
}
```

#### 3. Ajouter modèle User avec rôles
```java
// User.java - AJOUTER
public class User {
    private int id;
    private String username;
    private String password;
    private String role;  // ADMIN, TEACHER, REGISTRAR
    private boolean active;
    
    // ... getters/setters
}
```

---

## TÂCHE 4: Compléter CRUD Paiements
**Priorité:** 🔴 CRITIQUE  
**Durée:** 3-5 heures  
**Dépend de:** Tâche 1  
**Responsable:** Dev Backend  

### Manquants

#### A. Créer (Déjà 70% fait)
- ✅ Dialog d'enregistrement
- ⚠️ Générer numéro reçu
- ⚠️ Validation complète
- ❌ Logs audit

#### B. Lire (À faire)
```java
// PaymentDAO.java - AJOUTER

// Tous les paiements d'un étudiant
public List<Payment> findByStudentId(int studentId) throws SQLException {
    String sql = "SELECT * FROM payments WHERE student_id = ? " +
                 "ORDER BY payment_date DESC";
    // ... implémentation
}

// Tous les paiements d'une date
public List<Payment> findByDateRange(LocalDate from, LocalDate to) throws SQLException {
    String sql = "SELECT * FROM payments WHERE payment_date BETWEEN ? AND ? " +
                 "ORDER BY payment_date DESC";
    // ... implémentation
}

// Paiements en attente validation
public List<Payment> findPending() throws SQLException {
    String sql = "SELECT * FROM payments WHERE status = 'EN_ATTENTE'";
    // ... implémentation
}
```

#### C. Modifier (À faire)
```java
// PaymentDAO.java - AJOUTER

public void update(Payment payment) throws SQLException {
    String sql = "UPDATE payments SET " +
                 "amount = ?, payment_method = ?, payment_date = ?, " +
                 "status = ?, notes = ? " +
                 "WHERE id = ?";
    // ... implémentation avec log audit
}
```

#### D. Supprimer (À faire)
```java
// PaymentDAO.java - AJOUTER

// Soft delete (marquer comme annulé)
public void cancel(int paymentId, String reason) throws SQLException {
    String sql = "UPDATE payments SET status = 'ANNULE', notes = ? " +
                 "WHERE id = ?";
    // ... implémentation avec log audit
}

// Hard delete (si vraiment besoin)
public void delete(int paymentId) throws SQLException {
    String sql = "DELETE FROM payments WHERE id = ?";
    // ... implémentation
}
```

---

## TÂCHE 5: Générer Numéros Reçus Auto
**Priorité:** 🔴 CRITIQUE  
**Durée:** 1-2 heures  
**Dépend de:** Tâche 4  
**Responsable:** Dev Backend  

### Format Recommandé
```
REC-2026-0001
REC-2026-0002
...

Format: REC-{ANNÉE}-{SÉQUENCE:4 chiffres}
```

### Code
```java
// PaymentDAO.java - AJOUTER

public String generateReceiptNumber() throws SQLException {
    LocalDate now = LocalDate.now();
    int year = now.getYear();
    
    // Récupérer le dernier numéro pour cette année
    String sql = "SELECT COUNT(*) as count FROM payments " +
                 "WHERE YEAR(payment_date) = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setInt(1, year);
        ResultSet rs = stmt.executeQuery();
        rs.next();
        int count = rs.getInt("count") + 1;
        
        return String.format("REC-%d-%04d", year, count);
    }
}

// Utiliser lors de la création
public void create(Payment payment) throws SQLException {
    if (payment.getReceiptNumber() == null) {
        payment.setReceiptNumber(generateReceiptNumber());
    }
    
    String sql = "INSERT INTO payments " +
                 "(receipt_number, student_id, amount, payment_method, " +
                 "payment_date, status, created_at) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?)";
    // ... implémentation
}
```

---

## TÂCHE 6: Rapports Basiques
**Priorité:** 🔴 CRITIQUE  
**Durée:** 4-6 heures  
**Dépend de:** Tâche 4  
**Responsable:** Dev Backend + Frontend  

### Rapports Top 3

#### 1. Rapport Paiements par Date
```java
// PaymentDAO.java - AJOUTER

public List<PaymentReport> reportByDateRange(LocalDate from, LocalDate to) 
    throws SQLException {
    String sql = "SELECT " +
                 "DATE(payment_date) as date, " +
                 "payment_method, " +
                 "COUNT(*) as count, " +
                 "SUM(amount) as total " +
                 "FROM payments " +
                 "WHERE payment_date BETWEEN ? AND ? " +
                 "GROUP BY DATE(payment_date), payment_method " +
                 "ORDER BY date DESC";
    // ... implémentation
}
```

#### 2. Rapport Étudiants en Retard
```java
// StudentDAO.java - AJOUTER

public List<StudentPaymentStatus> reportOverdue() throws SQLException {
    String sql = "SELECT " +
                 "s.id, s.matricule, s.first_name, s.last_name, " +
                 "s.class_id, s.total_amount, s.paid_amount, " +
                 "(s.total_amount - s.paid_amount) as balance, " +
                 "MAX(p.payment_date) as last_payment_date " +
                 "FROM students s " +
                 "LEFT JOIN payments p ON s.id = p.student_id " +
                 "WHERE s.balance > 0 " +
                 "GROUP BY s.id " +
                 "HAVING MAX(p.payment_date) < DATE_SUB(NOW(), INTERVAL 30 DAY) " +
                 "OR MAX(p.payment_date) IS NULL";
    // ... implémentation
}
```

#### 3. Rapport Taux Paiement par Classe
```java
// ClassDAO.java - AJOUTER

public List<ClassPaymentStats> reportPaymentByClass() throws SQLException {
    String sql = "SELECT " +
                 "c.id, c.name, " +
                 "COUNT(DISTINCT s.id) as student_count, " +
                 "SUM(s.total_amount) as total_fees, " +
                 "SUM(s.paid_amount) as paid_total, " +
                 "ROUND(100 * SUM(s.paid_amount) / SUM(s.total_amount), 2) as percentage_paid " +
                 "FROM classes c " +
                 "LEFT JOIN students s ON c.id = s.class_id " +
                 "GROUP BY c.id";
    // ... implémentation
}
```

---

## 🟡 PHASE HAUTE PRIORITÉ (V1 Stable)
### Durée: 1-2 semaines | Équipe: 2-3 devs

### Tâche 7: Mot de Passe Oublié
**Durée:** 2-3 heures | **Dépend de:** Tâche 1

```java
// UserDAO.java - AJOUTER

public void resetPassword(String email, String newPassword) throws SQLException {
    String sql = "UPDATE users SET password = ? WHERE email = ?";
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setString(1, hashPassword(newPassword));
        stmt.setString(2, email);
        stmt.executeUpdate();
    }
}

// Helper pour hash password
private String hashPassword(String password) {
    return BCrypt.hashpw(password, BCrypt.gensalt());
}
```

### Tâche 8: Verrouillage Après 3 Tentatives
**Durée:** 2 heures | **Dépend de:** Tâche 1

```java
// UserDAO.java - MODIFIER authenticate()

private static final int MAX_ATTEMPTS = 3;

public User authenticate(String username, String password) throws SQLException {
    // Vérifier tentatives
    String checkSql = "SELECT failed_attempts FROM users WHERE username = ?";
    try (PreparedStatement stmt = connection.prepareStatement(checkSql)) {
        stmt.setString(1, username);
        ResultSet rs = stmt.executeQuery();
        if (rs.next() && rs.getInt("failed_attempts") >= MAX_ATTEMPTS) {
            throw new SQLException("Compte verrouillé");
        }
    }
    
    // Vérifier password
    User user = findByUsername(username);
    if (user != null && BCrypt.checkpw(password, user.getPassword())) {
        // Réinitialiser compteur
        resetFailedAttempts(username);
        return user;
    } else {
        // Incrémenter compteur
        incrementFailedAttempts(username);
        return null;
    }
}
```

### Tâche 9: Gestion Utilisateurs (Admin Panel)
**Durée:** 4-6 heures | **Dépend de:** Tâche 1-3

#### Créer AdminController
```java
public class AdminController {
    @FXML private TableView<User> usersTable;
    @FXML private TextField usernameField;
    @FXML private ComboBox<String> roleCombo;
    
    private UserDAO userDAO;
    
    @FXML
    public void initialize() {
        userDAO = new UserDAO();
        loadUsers();
    }
    
    @FXML
    private void handleAddUser() {
        User user = new User(usernameField.getText(), roleCombo.getValue());
        userDAO.create(user);
        loadUsers();
    }
    
    @FXML
    private void handleDeleteUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            userDAO.delete(selected.getId());
            loadUsers();
        }
    }
    
    private void loadUsers() {
        try {
            ObservableList<User> users = FXCollections.observableArrayList(
                userDAO.findAll()
            );
            usersTable.setItems(users);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
```

### Tâche 10: Années Académiques (CRUD)
**Durée:** 3-4 heures | **Dépend de:** Tâche 1

```java
// AcademicYearDAO.java - COMPLÉTER

public void create(AcademicYear year) throws SQLException {
    String sql = "INSERT INTO academic_years (name, start_date, end_date, is_active) " +
                 "VALUES (?, ?, ?, ?)";
    // ... implémentation
}

public AcademicYear findById(int id) throws SQLException {
    String sql = "SELECT * FROM academic_years WHERE id = ?";
    // ... implémentation
}

public List<AcademicYear> findAll() throws SQLException {
    String sql = "SELECT * FROM academic_years ORDER BY start_date DESC";
    // ... implémentation
}

public void update(AcademicYear year) throws SQLException {
    String sql = "UPDATE academic_years SET name = ?, start_date = ?, " +
                 "end_date = ?, is_active = ? WHERE id = ?";
    // ... implémentation
}

public void delete(int id) throws SQLException {
    String sql = "DELETE FROM academic_years WHERE id = ?";
    // ... implémentation
}
```

---

## 🟢 PHASE MOYENNE (V1.1)
### Durée: 2-3 semaines | Équipe: 2 devs

### Tâche 11: Graphiques (iText pour PDF)
```xml
<!-- pom.xml - AJOUTER -->
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itextpdf</artifactId>
    <version>5.5.13.3</version>
</dependency>
```

### Tâche 12: Recherche Avancée
```java
// PaymentDAO.java - AJOUTER

public List<Payment> searchAdvanced(String query, LocalDate from, LocalDate to, 
                                   String status) throws SQLException {
    String sql = "SELECT p.* FROM payments p " +
                 "JOIN students s ON p.student_id = s.id " +
                 "WHERE (s.first_name LIKE ? OR s.matricule LIKE ?) " +
                 "AND p.payment_date BETWEEN ? AND ? ";
    
    if (status != null && !status.isEmpty()) {
        sql += "AND p.status = ? ";
    }
    
    // ... implémentation
}
```

### Tâche 13: Import/Export Étudiants
```xml
<!-- pom.xml - AJOUTER pour Excel -->
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.0</version>
</dependency>
```

---

## 📋 TABLEAU RÉCAPITULATIF DES TÂCHES

| # | Tâche | Durée | Dépend de | Status |
|---|-------|-------|-----------|--------|
| **CRITIQUE** | | | | |
| 1 | Résoudre Maven | 2-4h | - | ❌ TODO |
| 2 | StyleLoader | 1-2h | 1 | ❌ TODO |
| 3 | Row-Level Security | 4-6h | 1 | ❌ TODO |
| 4 | CRUD Paiements Complet | 3-5h | 1 | ❌ TODO |
| 5 | Numéros Reçus Auto | 1-2h | 4 | ❌ TODO |
| 6 | Rapports Basiques | 4-6h | 4 | ❌ TODO |
| **HAUTE** | | | | |
| 7 | Mot de Passe Oublié | 2-3h | 1 | ❌ TODO |
| 8 | Verrouillage 3 Tentatives | 2h | 1 | ❌ TODO |
| 9 | Admin Panel | 4-6h | 1-3 | ❌ TODO |
| 10 | Années Académiques | 3-4h | 1 | ❌ TODO |
| 11 | Édition Paiements | 2-3h | 4 | ❌ TODO |
| 12 | Alertes Retard | 2-3h | 6 | ❌ TODO |
| 13 | Messages UX | 2-3h | 1 | ❌ TODO |
| 14 | Validation Côté Serveur | 3-4h | 1 | ❌ TODO |
| 15 | Logs d'Audit | 2-3h | 1 | ❌ TODO |
| **MOYENNE** | | | | |
| 16 | Graphiques PDF | 3-4h | 1 | ❌ TODO |
| 17 | Export Excel | 2-3h | 1 | ❌ TODO |
| 18 | Recherche Avancée | 2-3h | 4 | ❌ TODO |
| 19 | Filtres Dynamiques | 2h | 4 | ❌ TODO |
| 20 | Import CSV | 2-3h | 4 | ❌ TODO |

---

## 🎯 PLANNING FINAL

```
SEMAINE 1 (Critique)
├─ Jour 1-2: Tâches 1-2 (Maven + StyleLoader)
├─ Jour 3-4: Tâche 3 (Sécurité)
├─ Jour 5: Tâches 4-5 (CRUD + Numéros)
└─ Jour 5: Tests basiques

SEMAINE 2-3 (Haute)
├─ Tests: Tâches 1-6
├─ Tâches 7-10: Authentification & Admin
├─ Tâches 11-15: Éditions & Logs
└─ Tests intégration

SEMAINE 4-5 (Moyenne)
├─ Tâches 16-20: Export & Graphiques
└─ Polishing

SEMAINE 6: Release Candidate
├─ Tests de performance
├─ Documentation
└─ Déploiement staging
```

---

**Prochaine étape:** Résoudre Tâche 1 (Compilation Maven)

