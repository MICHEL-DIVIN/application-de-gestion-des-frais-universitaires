package com.unipay.tests;

import com.unipay.security.ValidationService;
import com.unipay.security.EncryptionService;
import com.unipay.error.ErrorHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour le service de validation
 */
@DisplayName("Validation Service Tests")
public class ValidationServiceTest {

    private ValidationService validationService;

    @BeforeEach
    void setUp() {
        // Initialisation avant chaque test
    }

    @Test
    @DisplayName("Valider un email correct")
    void testValidEmailSuccess() {
        assertTrue(ValidationService.isValidEmail("user@example.com"));
        assertTrue(ValidationService.isValidEmail("test.user@domain.co.uk"));
    }

    @Test
    @DisplayName("Rejeter un email invalide")
    void testValidEmailFailure() {
        assertFalse(ValidationService.isValidEmail("invalid-email"));
        assertFalse(ValidationService.isValidEmail("user@"));
        assertFalse(ValidationService.isValidEmail("@domain.com"));
    }

    @Test
    @DisplayName("Valider un numéro de téléphone")
    void testValidPhone() {
        assertTrue(ValidationService.isValidPhone("+33123456789"));
        assertTrue(ValidationService.isValidPhone("0123456789"));
        assertTrue(ValidationService.isValidPhone("+1 (123) 456-7890"));
    }

    @Test
    @DisplayName("Rejeter un numéro de téléphone invalide")
    void testInvalidPhone() {
        assertFalse(ValidationService.isValidPhone("123"));
        assertFalse(ValidationService.isValidPhone("abc"));
    }

    @Test
    @DisplayName("Valider un nom d'utilisateur")
    void testValidUsername() {
        assertTrue(ValidationService.isValidUsername("user123"));
        assertTrue(ValidationService.isValidUsername("test_user"));
        assertTrue(ValidationService.isValidUsername("admin"));
    }

    @Test
    @DisplayName("Rejeter un nom d'utilisateur invalide")
    void testInvalidUsername() {
        assertFalse(ValidationService.isValidUsername("ab"));  // Trop court
        assertFalse(ValidationService.isValidUsername("user name")); // Espace
        assertFalse(ValidationService.isValidUsername("user@123")); // Caractère spécial
    }

    @Test
    @DisplayName("Valider un mot de passe fort")
    void testValidStrongPassword() {
        assertTrue(ValidationService.isValidPassword("SecurePass123!"));
        assertTrue(ValidationService.isValidPassword("MyPassword2024@"));
    }

    @Test
    @DisplayName("Rejeter un mot de passe faible")
    void testInvalidWeakPassword() {
        assertFalse(ValidationService.isValidPassword("weak"));
        assertFalse(ValidationService.isValidPassword("12345678")); // Pas de lettres
        assertFalse(ValidationService.isValidPassword("password")); // Pas de chiffres
    }

    @Test
    @DisplayName("Valider un montant")
    void testValidAmount() {
        assertTrue(ValidationService.isValidAmount("100.50"));
        assertTrue(ValidationService.isValidAmount("1000"));
        assertTrue(ValidationService.isValidAmount("0.99"));
    }

    @Test
    @DisplayName("Rejeter un montant invalide")
    void testInvalidAmount() {
        assertFalse(ValidationService.isValidAmount("-100"));
        assertFalse(ValidationService.isValidAmount("100.999")); // Trop de décimales
        assertFalse(ValidationService.isValidAmount("abc"));
    }

    @Test
    @DisplayName("Valider un nom")
    void testValidName() {
        assertTrue(ValidationService.isValidName("Jean Dupont"));
        assertTrue(ValidationService.isValidName("Marie-Claire"));
    }

    @Test
    @DisplayName("Rejeter un nom invalide")
    void testInvalidName() {
        assertFalse(ValidationService.isValidName("A")); // Trop court
        assertFalse(ValidationService.isValidName("123456")); // Pas de lettres
    }

    @Test
    @DisplayName("Nettoyer l'entrée contre l'injection SQL")
    void testSanitizeInput() {
        String unsafe = "'; DROP TABLE users; --";
        String safe = ValidationService.sanitizeInput(unsafe);
        assertNotEquals(unsafe, safe);
        assertFalse(safe.contains(";"));
    }

    @Test
    @DisplayName("Détecter les entrées dangereuses")
    void testIsSafeInput() {
        assertTrue(ValidationService.isSafeInput("normal text"));
        assertFalse(ValidationService.isSafeInput("<script>alert('xss')</script>"));
    }
}
