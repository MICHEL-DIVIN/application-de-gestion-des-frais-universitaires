# 🚀 PLAN D'IMPLÉMENTATION - Sécurité Complète

## Phase 1: CRITIQUE (Immédiat - Sprint Courant)

### ✅ DONE - Mots de Passe
- Hachage avec salt SHA-256
- Vérification cryptographique
- Status: **IMPLÉMENTÉ**

---

## Phase 2: IMPORTANTE (1-2 semaines)

### 1. Audit/Logging des Accès

**Fichier à créer**: `AuditService.java`

```java
public class AuditService {
    public static void logDataAccess(String username, String data, String action, String details) {
        // Log: qui accède à quoi, quand, comment
        // INSERT INTO audit_logs (username, data_type, action, timestamp, details)
    }
    
    public static void logLoginAttempt(String username, boolean success, String ipAddress) {
        // Track login attempts pour rate limiting
    }
}
```

**Utilisation**:
```java
// Dans StudentDAO
AuditService.logDataAccess(
    SessionManager.getInstance().getCurrentUser().getUsername(),
    "STUDENT_PII",
    "VIEW",
    "Student ID: " + studentId
);
```

### 2. Masquage des PII en Affichage

**Fichier à créer**: `PIIMasking.java`

```java
public class PIIMasking {
    public static String maskEmail(String email) {
        // user@example.com → u***@example.com
        String[] parts = email.split("@");
        return parts[0].charAt(0) + "***@" + parts[1];
    }
    
    public static String maskPhone(String phone) {
        // 0712345678 → 071-234-5678
        if (phone == null || phone.length() < 4) return phone;
        return phone.substring(0, 3) + "-" + 
               phone.substring(3, 6) + "-" + 
               phone.substring(6);
    }
    
    public static String maskAddress(String address) {
        // Afficher juste la ville
        if (address == null || address.length() < 5) return address;
        return address.substring(0, 5) + "...";
    }
}
```

**Utilisation dans Controllers**:
```java
// Au lieu de:
studentLabel.setText(student.getEmail());

// Faire:
studentLabel.setText(PIIMasking.maskEmail(student.getEmail()));
```

### 3. Rate Limiting Login

**Fichier à créer**: `RateLimiter.java`

```java
public class RateLimiter {
    private static final Map<String, LoginAttempt> attempts = new ConcurrentHashMap<>();
    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCKOUT_DURATION_MS = 15 * 60 * 1000; // 15 minutes
    
    public static boolean canAttemptLogin(String username) {
        LoginAttempt attempt = attempts.get(username);
        
        if (attempt == null) {
            attempts.put(username, new LoginAttempt());
            return true;
        }
        
        if (attempt.isLockedOut()) {
            throw new SecurityException("Compte verrouillé - Trop de tentatives");
        }
        
        return true;
    }
    
    public static void recordFailedAttempt(String username) {
        attempts.computeIfPresent(username, (k, v) -> {
            v.incrementFailed();
            return v;
        });
    }
    
    public static void recordSuccessfulLogin(String username) {
        attempts.remove(username);
    }
}
```

**Utilisation dans LoginController**:
```java
try {
    if (!RateLimiter.canAttemptLogin(username)) {
        return;
    }
    
    User user = userDAO.authenticate(username, password);
    if (user != null) {
        RateLimiter.recordSuccessfulLogin(username);
        loadDashboard();
    } else {
        RateLimiter.recordFailedAttempt(username);
        showError("Identifiants invalides");
    }
} catch (SecurityException e) {
    showError(e.getMessage());
}
```

---

## Phase 3: RECOMMANDÉE (2-4 semaines)

### Option A: Email/Phone Hachés (Non-Réversible)

**StudentDAO.java - Création**:
```java
student.setEmail(EncryptionService.hashSHA256(student.getEmail()));
student.setPhone(EncryptionService.hashSHA256(student.getPhone()));
```

**Problème**: Plus impossible de chercher par email!
**Solution**: Créer colonnes `email_hash` et `phone_hash` pour recherche.

### Option B: Email/Phone Chiffrés (Réversible) ← RECOMMANDÉ

**StudentDAO.java - Création**:
```java
String encryptedEmail = EncryptionService.encrypt(student.getEmail());
pstmt.setString(5, encryptedEmail);

String encryptedPhone = EncryptionService.encrypt(student.getPhone());
pstmt.setString(4, encryptedPhone);
```

**StudentDAO.java - Lecture**:
```java
String encryptedEmail = rs.getString("email");
student.setEmail(EncryptionService.decrypt(encryptedEmail));

String encryptedPhone = rs.getString("phone");
student.setPhone(EncryptionService.decrypt(encryptedPhone));
```

**Problème**: Performance (déchiffrement à chaque lecture)
**Solution**: Cache redis ou requête optimisée

### Option C: Colonnes de Recherche Séparées

```sql
-- Nouvelle colonne pour recherche
ALTER TABLE students ADD COLUMN email_search TEXT;

-- Contient un hash déterministe (dangereux mais retrouvable)
email_search = EncryptionService.hashSHA256(email)

-- Recherche
WHERE email_search = EncryptionService.hashSHA256(searchInput)
```

---

## Phase 4: ADVANCED (À Long Terme)

### MFA (Multi-Factor Authentication)

```java
public class MFAService {
    public static String generateTOTPSecret(User user) {
        // Générer secret 2FA
        // Retourner QR code
    }
    
    public static boolean verifyTOTP(String secret, String code) {
        // Vérifier code TOTP (Google Authenticator)
    }
}
```

### Session Security

```java
public class SessionService {
    public static void createSecureSession(User user, HttpRequest request) {
        // JWT avec expiration 30 min
        // Refresh token avec expiration 7 jours
        // Bind à IP address (optionnel)
    }
    
    public static void invalidateSession(String sessionId) {
        // Logout
        // Ajouter à blacklist
    }
}
```

### Key Rotation

```java
public class KeyRotationService {
    public static void rotateEncryptionKey() {
        // Générer nouvelle clé
        // Réchiffrer toutes les données
        // Archiver ancienne clé
    }
}
```

---

## 📊 Priorité Recommandée

```
CRITIQUE         | IMPORTANT        | NICE-TO-HAVE
═════════════════╤═════════════════╤══════════════
✅ Passwords     | Audit/Logging   | Email Encrypt
                 | Rate Limiting   | MFA
                 | PII Masking     | Key Rotation
                 | (FAIT)          | JWT Sessions
```

---

## ✅ Checklist d'Implémentation

### Phase 2 (Immédiat)
- [ ] Créer `AuditService.java`
- [ ] Créer table `audit_logs` en BD
- [ ] Créer `PIIMasking.java`
- [ ] Modifier tous les contrôleurs pour masquer PII
- [ ] Créer `RateLimiter.java`
- [ ] Tester rate limiting

### Phase 3 (Optionnel)
- [ ] Choisir Option A/B/C pour Email/Phone
- [ ] Implémenter selon choix
- [ ] Tester recherche si applicable
- [ ] Tester performance

### Phase 4 (Futur)
- [ ] MFA pour admin
- [ ] JWT sessions
- [ ] Key rotation annuelle

---

## 📝 Testing

### Tests à Ajouter
```java
@Test
void testPasswordHashing() {
    String password = "TestPassword123!";
    String hash = EncryptionService.hashPassword(password);
    
    // Même password avec différents salts = hash différents
    String hash2 = EncryptionService.hashPassword(password);
    assertNotEquals(hash, hash2);
    
    // Les deux hash vérifient le même password
    assertTrue(EncryptionService.verifyPassword(password, hash));
    assertTrue(EncryptionService.verifyPassword(password, hash2));
}

@Test
void testRateLimiter() {
    RateLimiter.recordFailedAttempt("admin");
    RateLimiter.recordFailedAttempt("admin");
    RateLimiter.recordFailedAttempt("admin");
    RateLimiter.recordFailedAttempt("admin");
    RateLimiter.recordFailedAttempt("admin");
    
    assertThrows(SecurityException.class, () -> {
        RateLimiter.canAttemptLogin("admin");
    });
}
```

---

## 🎯 Résumé

**Situation Actuelle**: ✅ Mots de passe sécurisés
**Risque Résiduel**: 🟡 Autres PII en clair
**Solution Immédiate**: Audit + Masquage + Rate Limiting
**Solution Long Terme**: Chiffrement PII + MFA + Key Rotation

**Effort Estimé**:
- Phase 2: 2-3 jours
- Phase 3: 3-5 jours (optionnel)
- Phase 4: 5-10 jours (optionnel)
