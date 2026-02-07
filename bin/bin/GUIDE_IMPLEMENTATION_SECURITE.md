# 💻 GUIDE IMPLÉMENTATION - Fonctionnalités de Sécurité Manquantes

## 1️⃣ Rate Limiting (Priorité: CRITIQUE)

### Créer: `src/main/java/com/unipay/security/RateLimiter.java`

```java
package com.unipay.security;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class RateLimiter {
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final long LOCKOUT_DURATION_MS = 15 * 60 * 1000; // 15 minutes
    
    private static class LoginAttempt {
        int failedAttempts = 0;
        long lastFailTime = 0;
        
        boolean isLockedOut() {
            if (failedAttempts >= MAX_LOGIN_ATTEMPTS) {
                long timeSinceLastFail = System.currentTimeMillis() - lastFailTime;
                return timeSinceLastFail < LOCKOUT_DURATION_MS;
            }
            return false;
        }
        
        void recordFailure() {
            this.failedAttempts++;
            this.lastFailTime = System.currentTimeMillis();
        }
        
        void reset() {
            this.failedAttempts = 0;
            this.lastFailTime = 0;
        }
    }
    
    private static final Map<String, LoginAttempt> attempts = new ConcurrentHashMap<>();
    
    public static void checkLoginAttempt(String username) throws SecurityException {
        LoginAttempt attempt = attempts.computeIfAbsent(username, k -> new LoginAttempt());
        
        if (attempt.isLockedOut()) {
            long remainingMs = LOCKOUT_DURATION_MS - 
                (System.currentTimeMillis() - attempt.lastFailTime);
            long remainingMin = remainingMs / 60000;
            throw new SecurityException(
                "Compte temporairement verrouillé. Réessayez dans " + 
                remainingMin + " minutes."
            );
        }
    }
    
    public static void recordFailedLogin(String username) {
        attempts.computeIfPresent(username, (k, v) -> {
            v.recordFailure();
            return v;
        });
    }
    
    public static void recordSuccessfulLogin(String username) {
        attempts.remove(username);
    }
}
```

### Modifier: `LoginController.java`

```java
import com.unipay.security.RateLimiter;

@FXML
private void handleLogin() {
    String username = usernameField.getText().trim();
    String password = passwordField.getText();

    if (username.isEmpty() || password.isEmpty()) {
        showError("Veuillez remplir tous les champs");
        return;
    }

    try {
        // ✅ Vérifier rate limiting
        RateLimiter.checkLoginAttempt(username);
        
        User user = userDAO.authenticate(username, password);
        if (user != null) {
            // ✅ Reset après succès
            RateLimiter.recordSuccessfulLogin(username);
            SessionManager.getInstance().setCurrentUser(user);
            loadDashboard();
        } else {
            // ✅ Enregistrer échec
            RateLimiter.recordFailedLogin(username);
            showError("Nom d'utilisateur ou mot de passe incorrect");
        }
    } catch (SQLException e) {
        showError("Erreur de connexion à la base de données");
        e.printStackTrace();
    } catch (SecurityException e) {
        // ✅ Afficher verrouillage
        showError(e.getMessage());
    }
}
```

---

## 2️⃣ Audit/Logging (Priorité: CRITIQUE)

### Créer table en BD

Ajouter à `DatabaseManager.java` dans `createTables()`:

```java
System.out.println("  ▪ Création table: audit_logs");
stmt.execute("""
    CREATE TABLE IF NOT EXISTS audit_logs (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        username TEXT NOT NULL,
        data_type TEXT NOT NULL,
        action TEXT NOT NULL,
        resource_id INTEGER,
        old_value TEXT,
        new_value TEXT,
        details TEXT,
        ip_address TEXT,
        timestamp TEXT NOT NULL,
        status TEXT CHECK(status IN ('SUCCESS', 'FAILURE'))
    )
""");

// Index pour requêtes rapides
stmt.execute("CREATE INDEX IF NOT EXISTS idx_audit_username ON audit_logs(username)");
stmt.execute("CREATE INDEX IF NOT EXISTS idx_audit_timestamp ON audit_logs(timestamp)");
stmt.execute("CREATE INDEX IF NOT EXISTS idx_audit_action ON audit_logs(action)");
```

### Créer: `src/main/java/com/unipay/service/AuditService.java`

```java
package com.unipay.service;

import com.unipay.dao.DatabaseManager;
import java.sql.*;
import java.time.LocalDateTime;

public class AuditService {
    private static final DatabaseManager dbManager = DatabaseManager.getInstance();
    
    public enum Action {
        LOGIN_SUCCESS, LOGIN_FAILURE,
        VIEW_PII, EXPORT_DATA,
        CREATE_PAYMENT, UPDATE_PAYMENT, DELETE_PAYMENT,
        CREATE_STUDENT, UPDATE_STUDENT, DELETE_STUDENT,
        CREATE_USER, UPDATE_USER, DELETE_USER
    }
    
    public static void log(String username, Action action, String dataType, 
                          Integer resourceId, String details, String status) {
        String sql = """
            INSERT INTO audit_logs 
            (username, data_type, action, resource_id, details, timestamp, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, dataType);
            pstmt.setString(3, action.name());
            pstmt.setObject(4, resourceId);
            pstmt.setString(5, details);
            pstmt.setString(6, LocalDateTime.now().toString());
            pstmt.setString(7, status);
            
            pstmt.executeUpdate();
            conn.commit();
        } catch (SQLException e) {
            System.err.println("Erreur audit: " + e.getMessage());
        }
    }
}
```

### Utilisation dans Controllers

```java
// Lors d'un accès à des PII
AuditService.log(
    SessionManager.getInstance().getCurrentUser().getUsername(),
    AuditService.Action.VIEW_PII,
    "STUDENT",
    studentId,
    "View student email: " + student.getEmail(),
    "SUCCESS"
);
```

---

## 3️⃣ PII Masking (Priorité: IMPORTANT)

### Créer: `src/main/java/com/unipay/util/PIIMasking.java`

```java
package com.unipay.util;

public class PIIMasking {
    
    /**
     * Masque email: user@example.com → u***@example.com
     */
    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        String[] parts = email.split("@");
        String username = parts[0];
        String domain = parts[1];
        
        if (username.length() <= 1) {
            return username + "***@" + domain;
        }
        return username.charAt(0) + "***@" + domain;
    }
    
    /**
     * Masque téléphone: 0712345678 → 071-234-****
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) {
            return "****";
        }
        return phone.substring(0, Math.min(3, phone.length())) + "-" +
               phone.substring(3, Math.min(6, phone.length())) + "-****";
    }
    
    /**
     * Masque adresse: "123 Rue de Paris, 75000 Paris" → "123 Rue de Paris, ****"
     */
    public static String maskAddress(String address) {
        if (address == null || address.isEmpty()) {
            return "***";
        }
        int commaIndex = address.lastIndexOf(",");
        if (commaIndex > 0) {
            return address.substring(0, commaIndex) + ", ****";
        }
        return "****";
    }
    
    /**
     * Masque DOB: "1990-05-15" → "1990-*-**"
     */
    public static String maskDOB(String dob) {
        if (dob == null || dob.length() < 4) {
            return "****";
        }
        return dob.substring(0, 4) + "-*-**";
    }
}
```

### Utilisation dans Controllers

```java
// Avant
studentLabel.setText(student.getEmail());

// Après
studentLabel.setText(PIIMasking.maskEmail(student.getEmail()));

// Dans les cellules TableView
nameCol.setCellValueFactory(cellData -> 
    new SimpleStringProperty(
        cellData.getValue().getFirstName() + " " + 
        cellData.getValue().getLastName()
    )
);

emailCol.setCellValueFactory(cellData -> 
    new SimpleStringProperty(
        PIIMasking.maskEmail(cellData.getValue().getEmail())
    )
);

phoneCol.setCellValueFactory(cellData -> 
    new SimpleStringProperty(
        PIIMasking.maskPhone(cellData.getValue().getPhone())
    )
);
```

---

## 4️⃣ Unit Tests (Priorité: IMPORTANT)

### Créer: `src/test/java/com/unipay/security/EncryptionServiceTest.java`

```java
package com.unipay.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EncryptionServiceTest {
    
    @Test
    void testHashPassword() throws Exception {
        String password = "TestPassword123!";
        String hash = EncryptionService.hashPassword(password);
        
        // Hash n'est pas vide
        assertNotNull(hash);
        assertFalse(hash.isEmpty());
        
        // Hash ne contient pas le password en clair
        assertFalse(hash.contains(password));
    }
    
    @Test
    void testPasswordHashing_DifferentSalts() throws Exception {
        String password = "TestPassword123!";
        
        // Même password, différents salts = hash différents
        String hash1 = EncryptionService.hashPassword(password);
        String hash2 = EncryptionService.hashPassword(password);
        assertNotEquals(hash1, hash2);
        
        // Mais les deux vérifient le password
        assertTrue(EncryptionService.verifyPassword(password, hash1));
        assertTrue(EncryptionService.verifyPassword(password, hash2));
    }
    
    @Test
    void testVerifyPassword_Correct() throws Exception {
        String password = "Correct123!";
        String hash = EncryptionService.hashPassword(password);
        
        assertTrue(EncryptionService.verifyPassword(password, hash));
    }
    
    @Test
    void testVerifyPassword_Incorrect() throws Exception {
        String password = "Correct123!";
        String wrongPassword = "Wrong123!";
        String hash = EncryptionService.hashPassword(password);
        
        assertFalse(EncryptionService.verifyPassword(wrongPassword, hash));
    }
    
    @Test
    void testEncryption() throws Exception {
        String plaintext = "sensitive@email.com";
        String encrypted = EncryptionService.encrypt(plaintext);
        
        assertNotNull(encrypted);
        assertFalse(encrypted.contains(plaintext));
        
        String decrypted = EncryptionService.decrypt(encrypted);
        assertEquals(plaintext, decrypted);
    }
}
```

### Créer: `src/test/java/com/unipay/security/RateLimiterTest.java`

```java
package com.unipay.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class RateLimiterTest {
    
    @BeforeEach
    void setUp() {
        // Reset rate limiter entre tests
        RateLimiter.reset();
    }
    
    @Test
    void testFirstLoginAttempt() {
        assertDoesNotThrow(() -> 
            RateLimiter.checkLoginAttempt("testuser")
        );
    }
    
    @Test
    void testFailedLoginAttempts() {
        String username = "testuser";
        
        // 5 tentatives échouées
        for (int i = 0; i < 5; i++) {
            RateLimiter.recordFailedLogin(username);
        }
        
        // La 6e devrait échouer
        SecurityException ex = assertThrows(SecurityException.class, () ->
            RateLimiter.checkLoginAttempt(username)
        );
        
        assertTrue(ex.getMessage().contains("verrouillé"));
    }
    
    @Test
    void testSuccessfulLoginResetsAttempts() throws Exception {
        String username = "testuser";
        
        // Enregistrer quelques tentatives
        RateLimiter.recordFailedLogin(username);
        RateLimiter.recordFailedLogin(username);
        
        // Vérifier que la prochaine tentative est toujours possible
        assertDoesNotThrow(() -> RateLimiter.checkLoginAttempt(username));
        
        // Login réussi
        RateLimiter.recordSuccessfulLogin(username);
        
        // Compteur resetté
        assertDoesNotThrow(() -> RateLimiter.checkLoginAttempt(username));
    }
}
```

---

## 5️⃣ Ordre d'Implémentation Recommandé

```
Jour 1 (2h):
├─ RateLimiter.java (1h)
└─ Intégration LoginController (1h)

Jour 2 (2h):
├─ Table audit_logs (30min)
└─ AuditService.java (1.5h)

Jour 3 (1.5h):
└─ PIIMasking.java (1.5h)

Jour 4 (2h):
└─ Unit Tests (2h)

Total: ~7.5 heures de travail
```

---

## ✅ Validation

- [ ] Rate Limiting: Test 6 tentatives → verrouillage
- [ ] Audit: Vérifier logs en BD
- [ ] PII Masking: Vérifier email masqué en UI
- [ ] Tests: Tous les tests passent

**Après implémentation: Production-ready! 🚀**
