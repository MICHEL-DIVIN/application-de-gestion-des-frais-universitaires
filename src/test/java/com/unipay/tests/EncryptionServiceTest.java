package com.unipay.tests;

import com.unipay.security.EncryptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour le service de cryptage
 */
@DisplayName("Encryption Service Tests")
public class EncryptionServiceTest {

    @BeforeEach
    void setUp() throws Exception {
        // Initialisation avant chaque test
    }

    @Test
    @DisplayName("Générer une clé AES-256")
    void testGenerateKey() throws Exception {
        assertNotNull(EncryptionService.generateKey());
    }

    @Test
    @DisplayName("Chiffrer et déchiffrer un message")
    void testEncryptDecrypt() throws Exception {
        String plainText = "Données sensibles";
        String encrypted = EncryptionService.encrypt(plainText);
        
        assertNotNull(encrypted);
        assertNotEquals(plainText, encrypted);
        
        String decrypted = EncryptionService.decrypt(encrypted);
        assertEquals(plainText, decrypted);
    }

    @Test
    @DisplayName("Hash et vérifier un mot de passe")
    void testPasswordHashingAndVerification() throws Exception {
        String password = "SecurePassword123!";
        String hash = EncryptionService.hashPassword(password);
        
        assertNotNull(hash);
        assertNotEquals(password, hash);
        
        boolean verified = EncryptionService.verifyPassword(password, hash);
        assertTrue(verified);
    }

    @Test
    @DisplayName("Rejeter un mauvais mot de passe")
    void testPasswordVerificationFailure() throws Exception {
        String password = "CorrectPassword123!";
        String wrongPassword = "WrongPassword123!";
        String hash = EncryptionService.hashPassword(password);
        
        assertFalse(EncryptionService.verifyPassword(wrongPassword, hash));
    }

    @Test
    @DisplayName("Générer une clé à partir d'un mot de passe")
    void testGenerateKeyFromPassword() throws Exception {
        String password = "MyPassword123!";
        assertNotNull(EncryptionService.generateKeyFromPassword(password));
    }

    @Test
    @DisplayName("Hash SHA-256")
    void testHashSHA256() throws Exception {
        String input = "test data";
        String hash = EncryptionService.hashSHA256(input);
        
        assertNotNull(hash);
        assertEquals(64, hash.length()); // SHA-256 produit 64 caractères hex
    }

    @Test
    @DisplayName("Générer un token sécurisé")
    void testGenerateSecureToken() throws Exception {
        String token1 = EncryptionService.generateSecureToken();
        String token2 = EncryptionService.generateSecureToken();
        
        assertNotNull(token1);
        assertNotNull(token2);
        assertNotEquals(token1, token2); // Les tokens doivent être uniques
    }

    @Test
    @DisplayName("Valider un mot de passe fort")
    void testStrongPassword() throws Exception {
        assertTrue(EncryptionService.isStrongPassword("StrongPass123!"));
        assertTrue(EncryptionService.isStrongPassword("SecurePassword2024@"));
    }

    @Test
    @DisplayName("Rejeter un mot de passe faible")
    void testWeakPassword() throws Exception {
        assertFalse(EncryptionService.isStrongPassword("weak"));
        assertFalse(EncryptionService.isStrongPassword("12345678")); // Pas de lettres
        assertFalse(EncryptionService.isStrongPassword("password123")); // Pas de caractère spécial
    }

    @Test
    @DisplayName("Chiffrer plusieurs fois produit des résultats différents")
    void testDifferentEncryptionResults() throws Exception {
        String plainText = "Same text";
        String encrypted1 = EncryptionService.encrypt(plainText);
        String encrypted2 = EncryptionService.encrypt(plainText);
        
        // Même texte => résultats différents (normal avec IV aléatoire)
        assertNotEquals(encrypted1, encrypted2);
    }

    @Test
    @DisplayName("Gérer les caractères spéciaux")
    void testSpecialCharacters() throws Exception {
        String plainText = "Données: éàù€ !@#$%^&*()";
        String encrypted = EncryptionService.encrypt(plainText);
        String decrypted = EncryptionService.decrypt(encrypted);
        
        assertEquals(plainText, decrypted);
    }

    @Test
    @DisplayName("Gérer le texte vide")
    void testEmptyText() throws Exception {
        String encrypted = EncryptionService.encrypt("");
        String decrypted = EncryptionService.decrypt(encrypted);
        
        assertEquals("", decrypted);
    }
}
