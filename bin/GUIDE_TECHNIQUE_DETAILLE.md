# 🔧 GUIDE TECHNIQUE DÉTAILLÉ - Corrections à Apporter

**Audience:** Développeurs Senior  
**Complexité:** Intermédiaire à Avancée  
**Durée totale:** 2-3 semaines

---

## 📋 TABLE DES MATIÈRES

1. [Configuration Maven](#maven)
2. [Implémentation StyleLoader](#styleloader)
3. [Row-Level Security](#security)
4. [CRUD Paiements Complet](#crud-payments)
5. [Tests Unitaires](#tests)
6. [Rapports](#reports)

---

## <a name="maven"></a>1️⃣ RÉSOUDRE CONFIGURATION MAVEN

### Problème Exact
```
Erreur: java.net.UnknownHostException: repo.maven.apache.org
Cause: Maven ne peut accéder au repository central
Status: Application ne peut pas compiler
```

### Diagnostic
```bash
cd "d:\ Consultation\GESTION"

# Vérifier version Maven
mvn -v

# Nettoyer le cache
rmdir /s %USERPROFILE%\.m2\repository

# Tenter compilation
mvn clean compile -X  # -X pour debug verbeux
```

### Solution 1: Proxy Corporate (Si derrière firewall)

**Fichier:** `%APPDATA%\Maven\settings.xml` (Windows) ou `~/.m2/settings.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0
          http://maven.apache.org/xsd/settings-1.0.0.xsd">
  
  <!-- Proxy corporate -->
  <proxies>
    <proxy>
      <id>corporate-proxy</id>
      <active>true</active>
      <protocol>http</protocol>
      <host>proxy.corporate.com</host>  <!-- À REMPLACER -->
      <port>8080</port>
      <username>login</username>        <!-- SI NÉCESSAIRE -->
      <password>password</password>      <!-- SI NÉCESSAIRE -->
      <nonProxyHosts>localhost,127.0.0.1</nonProxyHosts>
    </proxy>
    <proxy>
      <id>corporate-proxy-https</id>
      <active>true</active>
      <protocol>https</protocol>
      <host>proxy.corporate.com</host>
      <port>8080</port>
      <username>login</username>
      <password>password</password>
      <nonProxyHosts>localhost,127.0.0.1</nonProxyHosts>
    </proxy>
  </proxies>

  <!-- Repositories alternatifs -->
  <repositories>
    <repository>
      <id>maven-central</id>
      <url>https://repo1.maven.org/maven2</url>
    </repository>
    <repository>
      <id>gluon-mirrors</id>
      <url>https://gluonhq.com/open-source/javafx/maven</url>
    </repository>
  </repositories>

</settings>
```

### Solution 2: Télécharger JARs Manuellement

```bash
# Créer structure locale
mkdir -p %USERPROFILE%\.m2\repository\org\openjfx
mkdir -p %USERPROFILE%\.m2\repository\org\xerial

# Télécharger depuis Maven Central
# https://mvnrepository.com/artifact/org.openjfx/javafx-controls/17.0.2
# https://mvnrepository.com/artifact/org.xerial/sqlite-jdbc/3.42.0.0

# Placer les JARs dans les dossiers créés
# Relancer: mvn clean compile
```

### Solution 3: Utiliser Gradle (Alternative)

**Créer:** `build.gradle`

```gradle
plugins {
    id 'java'
    id 'org.openjfx.javafxmod' version '0.0.8'
}

repositories {
    mavenCentral()
    maven { url 'https://gluonhq.com/open-source/javafx/maven' }
}

dependencies {
    implementation 'org.openjfx:javafx-controls:17.0.2'
    implementation 'org.openjfx:javafx-fxml:17.0.2'
    implementation 'org.xerial:sqlite-jdbc:3.42.0.0'
}

javafx {
    version = "17.0.2"
    modules = ['javafx.controls', 'javafx.fxml']
}
```

**Puis:**
```bash
gradle clean build
gradle run
```

### Vérification Succès

```bash
mvn clean compile
# Output final: [INFO] BUILD SUCCESS

mvn javafx:run
# Doit lancer l'application
```

---

## <a name="styleloader"></a>2️⃣ IMPLÉMENTER StyleLoader

### Créer Classe Utilitaire

**Fichier:** `src/main/java/com/unipay/util/StyleLoader.java`

```java
package com.unipay.util;

import javafx.scene.Scene;
import java.util.Objects;

/**
 * Gestionnaire centralisé du chargement des styles CSS
 * Permet de charger les bons styles selon le contexte
 */
public class StyleLoader {
    
    private static final String CSS_FOLDER = "/";
    
    /**
     * Applique les styles pour la page de connexion
     * @param scene La scène à styliser
     */
    public static void applyLoginStyles(Scene scene) {
        applyStyles(scene, 
            "style-modern.css",
            "unipay_login_css.css");
        System.out.println("✓ Styles login appliqués");
    }
    
    /**
     * Applique les styles pour le tableau de bord
     * @param scene La scène à styliser
     */
    public static void applyDashboardStyles(Scene scene) {
        applyStyles(scene,
            "style-modern.css",
            "unipay_dashboard_css.css");
        System.out.println("✓ Styles dashboard appliqués");
    }
    
    /**
     * Applique les styles pour les dialogs
     * @param scene La scène à styliser
     */
    public static void applyDialogStyles(Scene scene) {
        applyStyles(scene,
            "style-modern.css",
            "dialog-styles.css");
        System.out.println("✓ Styles dialogs appliqués");
    }
    
    /**
     * Applique les styles pour les pages principales
     * @param scene La scène à styliser
     */
    public static void applyPageStyles(Scene scene) {
        applyStyles(scene,
            "style-modern.css",
            "pages-styles.css");
        System.out.println("✓ Styles pages appliqués");
    }
    
    /**
     * Applique une liste de fichiers CSS à une scène
     * @param scene La scène à styliser
     * @param cssFiles Noms des fichiers CSS (ex: "style.css")
     */
    private static void applyStyles(Scene scene, String... cssFiles) {
        if (scene == null) {
            System.err.println("✗ Erreur: Scene null");
            return;
        }
        
        try {
            for (String cssFile : cssFiles) {
                String resource = Objects.requireNonNull(
                    StyleLoader.class.getResource(CSS_FOLDER + cssFile)
                ).toExternalForm();
                
                scene.getStylesheets().add(resource);
                System.out.println("  → " + cssFile);
            }
        } catch (NullPointerException e) {
            System.err.println("✗ Erreur: Fichier CSS non trouvé");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("✗ Erreur lors du chargement des styles");
            e.printStackTrace();
        }
    }
    
    /**
     * Supprime tous les styles et applique les nouveaux
     * Utile lors du changement de thème
     */
    public static void resetStyles(Scene scene) {
        if (scene != null) {
            scene.getStylesheets().clear();
            System.out.println("✓ Styles réinitialisés");
        }
    }
}
```

### Mettre à Jour Main.java

```java
package com.unipay;

import com.unipay.dao.DatabaseManager;
import com.unipay.util.StyleLoader;  // ← AJOUTER
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe principale de l'application UniPayGestion
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialiser la base de données
            DatabaseManager.getInstance();
            
            // Charger la page de connexion
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root);
            StyleLoader.applyLoginStyles(scene);  // ← REMPLACER
            
            primaryStage.setTitle("UniPayGestion - Connexion");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(1200);
            primaryStage.setMinHeight(700);
            primaryStage.centerOnScreen();
            primaryStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur démarrage: " + e.getMessage());
        }
    }

    @Override
    public void stop() {
        // Fermer BD
        try {
            DatabaseManager.getInstance().close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
```

### Mettre à Jour LoginController.java

```java
// Dans loadDashboard():
private void loadDashboard() {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/dasbord.fxml"));
        Parent root = loader.load();
        Stage stage = (Stage) usernameField.getScene().getWindow();
        
        Scene scene = new Scene(root);
        StyleLoader.applyDashboardStyles(scene);  // ← AJOUTER
        
        stage.setScene(scene);
        stage.setTitle("Tableau de bord - UniPayGestion");
        stage.setMaximized(true);
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

---

## <a name="security"></a>3️⃣ ROW-LEVEL SECURITY

### Mettre à Jour SessionManager

```java
// src/main/java/com/unipay/controller/SessionManager.java

package com.unipay.controller;

import com.unipay.model.User;

/**
 * Gestionnaire de session utilisateur
 * Singleton pattern
 */
public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    
    private SessionManager() {}
    
    public static SessionManager getInstance() {
        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager();
                }
            }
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
    
    public boolean hasRole(String role) {
        return currentUser != null && role.equals(currentUser.getRole());
    }
    
    public boolean hasPermission(String permission) {
        // À implémenter selon vos rôles
        return true;
    }
    
    public void logout() {
        currentUser = null;
    }
}
```

### Ajouter Rôles au Modèle User

```java
// src/main/java/com/unipay/model/User.java

public class User {
    private int id;
    private String username;
    private String password;
    private String email;
    private String role;  // ADMIN, TEACHER, REGISTRAR
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    
    public enum Role {
        ADMIN("Administrateur"),
        TEACHER("Enseignant"),
        REGISTRAR("Secrétaire");
        
        private final String label;
        Role(String label) {
            this.label = label;
        }
        public String getLabel() {
            return label;
        }
    }
    
    // Getters/Setters
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    // Vérifier rôle
    public boolean isAdmin() { return "ADMIN".equals(role); }
    public boolean isTeacher() { return "TEACHER".equals(role); }
    public boolean isRegistrar() { return "REGISTRAR".equals(role); }
}
```

### Implémenter Filtrage dans StudentDAO

```java
// src/main/java/com/unipay/dao/StudentDAO.java

public List<Student> findAll() throws SQLException {
    String role = SessionManager.getInstance().getCurrentUserRole();
    int userId = SessionManager.getInstance().getCurrentUserId();
    
    String sql;
    
    if ("ADMIN".equals(role)) {
        // Admin voit tous les étudiants
        sql = "SELECT * FROM students WHERE active = true";
        
    } else if ("TEACHER".equals(role)) {
        // Enseignant voit ses classes
        sql = "SELECT s.* FROM students s " +
              "INNER JOIN classes c ON s.class_id = c.id " +
              "WHERE c.teacher_id = ? AND s.active = true";
              
    } else if ("REGISTRAR".equals(role)) {
        // Secrétaire voit tout
        sql = "SELECT * FROM students WHERE active = true";
        
    } else {
        // Aucun accès
        return new ArrayList<>();
    }
    
    List<Student> students = new ArrayList<>();
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        if ("TEACHER".equals(role)) {
            stmt.setInt(1, userId);
        }
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Student student = new Student();
                student.setId(rs.getInt("id"));
                student.setMatricule(rs.getString("matricule"));
                student.setFirstName(rs.getString("first_name"));
                student.setLastName(rs.getString("last_name"));
                // ... autres champs
                students.add(student);
            }
        }
    }
    
    return students;
}
```

### Implémenter Filtrage dans PaymentDAO

```java
public List<Payment> findAll() throws SQLException {
    String role = SessionManager.getInstance().getCurrentUserRole();
    int userId = SessionManager.getInstance().getCurrentUserId();
    
    String sql;
    
    if ("ADMIN".equals(role)) {
        sql = "SELECT * FROM payments ORDER BY payment_date DESC";
        
    } else if ("TEACHER".equals(role)) {
        sql = "SELECT p.* FROM payments p " +
              "INNER JOIN students s ON p.student_id = s.id " +
              "INNER JOIN classes c ON s.class_id = c.id " +
              "WHERE c.teacher_id = ? " +
              "ORDER BY p.payment_date DESC";
              
    } else {
        return new ArrayList<>();
    }
    
    List<Payment> payments = new ArrayList<>();
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        if ("TEACHER".equals(role)) {
            stmt.setInt(1, userId);
        }
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Payment payment = new Payment();
                payment.setId(rs.getInt("id"));
                // ... mapping
                payments.add(payment);
            }
        }
    }
    
    return payments;
}
```

---

## <a name="crud-payments"></a>4️⃣ COMPLÉTER CRUD PAIEMENTS

### Lire Paiements

```java
// PaymentDAO.java - AJOUTER

/**
 * Récupère tous les paiements d'un étudiant
 */
public List<Payment> findByStudentId(int studentId) throws SQLException {
    String sql = "SELECT * FROM payments " +
                 "WHERE student_id = ? " +
                 "ORDER BY payment_date DESC";
    
    List<Payment> payments = new ArrayList<>();
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setInt(1, studentId);
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
        }
    }
    
    return payments;
}

/**
 * Récupère les paiements pour une plage de dates
 */
public List<Payment> findByDateRange(LocalDate from, LocalDate to) 
    throws SQLException {
    String sql = "SELECT * FROM payments " +
                 "WHERE payment_date BETWEEN ? AND ? " +
                 "ORDER BY payment_date DESC";
    
    List<Payment> payments = new ArrayList<>();
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setDate(1, java.sql.Date.valueOf(from));
        stmt.setDate(2, java.sql.Date.valueOf(to));
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
        }
    }
    
    return payments;
}

/**
 * Récupère les paiements en attente de validation
 */
public List<Payment> findPending() throws SQLException {
    String sql = "SELECT * FROM payments " +
                 "WHERE status = 'EN_ATTENTE' " +
                 "ORDER BY created_at DESC";
    
    List<Payment> payments = new ArrayList<>();
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
        }
    }
    
    return payments;
}
```

### Modifier Paiements

```java
/**
 * Modifie un paiement existant
 */
public void update(Payment payment) throws SQLException {
    String sql = "UPDATE payments SET " +
                 "amount = ?, payment_method = ?, payment_date = ?, " +
                 "status = ?, notes = ? " +
                 "WHERE id = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setDouble(1, payment.getAmount());
        stmt.setString(2, payment.getPaymentMethod());
        stmt.setDate(3, java.sql.Date.valueOf(payment.getPaymentDate()));
        stmt.setString(4, payment.getStatus());
        stmt.setString(5, payment.getNotes());
        stmt.setInt(6, payment.getId());
        
        int rowsUpdated = stmt.executeUpdate();
        
        if (rowsUpdated > 0) {
            logAudit("UPDATE_PAYMENT", payment.getId(), "Payment updated");
        }
    }
}
```

### Supprimer Paiements (Soft Delete)

```java
/**
 * Annule un paiement (marque comme ANNULE)
 */
public void cancel(int paymentId, String reason) throws SQLException {
    String sql = "UPDATE payments SET status = 'ANNULE', notes = ? " +
                 "WHERE id = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setString(1, reason != null ? reason : "Annulé");
        stmt.setInt(2, paymentId);
        
        int rowsUpdated = stmt.executeUpdate();
        
        if (rowsUpdated > 0) {
            logAudit("CANCEL_PAYMENT", paymentId, reason);
        }
    }
}

/**
 * Supprime un paiement (hard delete - utiliser avec prudence)
 */
public void delete(int paymentId) throws SQLException {
    String sql = "DELETE FROM payments WHERE id = ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setInt(1, paymentId);
        
        int rowsDeleted = stmt.executeUpdate();
        
        if (rowsDeleted > 0) {
            logAudit("DELETE_PAYMENT", paymentId, "Payment permanently deleted");
        }
    }
}

/**
 * Enregistre un audit trail
 */
private void logAudit(String action, int paymentId, String details) {
    try {
        int userId = SessionManager.getInstance().getCurrentUserId();
        String sql = "INSERT INTO audit_log (action, payment_id, user_id, details, created_at) " +
                     "VALUES (?, ?, ?, ?, NOW())";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, action);
            stmt.setInt(2, paymentId);
            stmt.setInt(3, userId);
            stmt.setString(4, details);
            stmt.executeUpdate();
        }
    } catch (Exception e) {
        System.err.println("Erreur audit: " + e.getMessage());
    }
}
```

---

## <a name="tests"></a>5️⃣ TESTS UNITAIRES

### Créer Tests de Base

**Fichier:** `src/test/java/com/unipay/dao/PaymentDAOTest.java`

```java
package com.unipay.dao;

import com.unipay.model.Payment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PaymentDAOTest {
    
    private PaymentDAO paymentDAO;
    
    @BeforeEach
    public void setUp() {
        paymentDAO = new PaymentDAO();
    }
    
    @Test
    public void testCreatePayment() throws Exception {
        Payment payment = new Payment(1, 1000.0, "VIREMENT");
        paymentDAO.create(payment);
        
        assertNotNull(payment.getId());
        assertTrue(payment.getId() > 0);
    }
    
    @Test
    public void testFindByStudentId() throws Exception {
        List<Payment> payments = paymentDAO.findByStudentId(1);
        
        assertNotNull(payments);
        assertTrue(payments.size() >= 0);
    }
    
    @Test
    public void testUpdatePayment() throws Exception {
        Payment payment = new Payment(1, 1000.0, "VIREMENT");
        paymentDAO.create(payment);
        
        payment.setAmount(1500.0);
        paymentDAO.update(payment);
        
        Payment updated = paymentDAO.findById(payment.getId());
        assertEquals(1500.0, updated.getAmount());
    }
    
    @Test
    public void testCancelPayment() throws Exception {
        Payment payment = new Payment(1, 1000.0, "VIREMENT");
        paymentDAO.create(payment);
        
        paymentDAO.cancel(payment.getId(), "Erreur");
        
        Payment cancelled = paymentDAO.findById(payment.getId());
        assertEquals("ANNULE", cancelled.getStatus());
    }
}
```

### Ajouter dépendance JUnit

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.9.2</version>
    <scope>test</scope>
</dependency>
```

---

## <a name="reports"></a>6️⃣ RAPPORTS BASIQUES

### Rapport 1: Paiements par Date

```java
// PaymentDAO.java

public Map<String, PaymentStats> reportByDate(LocalDate from, LocalDate to) 
    throws SQLException {
    
    String sql = "SELECT " +
                 "DATE(payment_date) as date, " +
                 "COUNT(*) as count, " +
                 "SUM(amount) as total " +
                 "FROM payments " +
                 "WHERE payment_date BETWEEN ? AND ? " +
                 "GROUP BY DATE(payment_date) " +
                 "ORDER BY date DESC";
    
    Map<String, PaymentStats> stats = new LinkedHashMap<>();
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setDate(1, java.sql.Date.valueOf(from));
        stmt.setDate(2, java.sql.Date.valueOf(to));
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String date = rs.getDate("date").toString();
                int count = rs.getInt("count");
                double total = rs.getDouble("total");
                
                stats.put(date, new PaymentStats(count, total));
            }
        }
    }
    
    return stats;
}

public static class PaymentStats {
    public int count;
    public double total;
    
    public PaymentStats(int count, double total) {
        this.count = count;
        this.total = total;
    }
}
```

### Rapport 2: Étudiants en Retard

```java
// StudentDAO.java

public List<StudentPaymentStatus> reportOverdue() throws SQLException {
    String sql = "SELECT " +
                 "s.id, s.matricule, s.first_name, s.last_name, " +
                 "c.name as class_name, " +
                 "s.total_amount, s.paid_amount, " +
                 "(s.total_amount - s.paid_amount) as balance, " +
                 "COALESCE(MAX(p.payment_date), s.enrollment_date) as last_payment " +
                 "FROM students s " +
                 "LEFT JOIN payments p ON s.id = p.student_id " +
                 "LEFT JOIN classes c ON s.class_id = c.id " +
                 "WHERE s.balance > 0 " +
                 "GROUP BY s.id " +
                 "HAVING DATEDIFF(NOW(), last_payment) > 30 " +
                 "ORDER BY balance DESC";
    
    List<StudentPaymentStatus> results = new ArrayList<>();
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                StudentPaymentStatus status = new StudentPaymentStatus();
                status.studentId = rs.getInt("id");
                status.matricule = rs.getString("matricule");
                status.fullName = rs.getString("first_name") + " " + 
                                 rs.getString("last_name");
                status.className = rs.getString("class_name");
                status.balance = rs.getDouble("balance");
                status.lastPayment = rs.getDate("last_payment").toLocalDate();
                results.add(status);
            }
        }
    }
    
    return results;
}

public static class StudentPaymentStatus {
    public int studentId;
    public String matricule;
    public String fullName;
    public String className;
    public double balance;
    public LocalDate lastPayment;
}
```

---

## ✅ CHECKLIST IMPLÉMENTATION

### Phase 1 (Critique)
- [ ] Résoudre Maven
- [ ] Créer StyleLoader
- [ ] Mettre à jour Main.java
- [ ] Tester compilation
- [ ] Implémenter SessionManager
- [ ] Ajouter rôles User
- [ ] Filtrer StudentDAO
- [ ] Filtrer PaymentDAO
- [ ] Tester compilation finale

### Phase 2 (CRUD)
- [ ] Ajouter findByStudentId
- [ ] Ajouter findByDateRange
- [ ] Ajouter update
- [ ] Ajouter cancel/delete
- [ ] Implémenter audit trail
- [ ] Écrire tests

### Phase 3 (Rapports)
- [ ] Rapport 1: Paiements par date
- [ ] Rapport 2: Étudiants retard
- [ ] Ajouter dans contrôleurs
- [ ] Créer vues tableau de bord

---

**Durée estimée:** 2-3 semaines pour équipe 2-3 devs

