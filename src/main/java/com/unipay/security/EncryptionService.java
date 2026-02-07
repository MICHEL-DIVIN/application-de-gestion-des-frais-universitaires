package com.unipay.security;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Service de cryptage pour les données sensibles
 */
public class EncryptionService {
    private static final String ALGORITHM = "AES";
    private static final int KEY_SIZE = 256;
    private static final String HASH_ALGORITHM = "SHA-256";
    
    private static SecretKey secretKey;

    static {
        try {
            secretKey = generateKey();
        } catch (Exception e) {
            System.err.println("Erreur lors de la génération de la clé: " + e.getMessage());
        }
    }

    /**
     * Génère une clé de cryptage AES
     */
    public static SecretKey generateKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
        keyGenerator.init(KEY_SIZE, new SecureRandom());
        return keyGenerator.generateKey();
    }

    /**
     * Crypte un texte en clair
     */
    public static String encrypt(String plainText) throws Exception {
        if (plainText == null || plainText.isEmpty()) {
            return plainText;
        }
        
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    /**
     * Décrypte un texte crypté
     */
    public static String decrypt(String encryptedText) throws Exception {
        if (encryptedText == null || encryptedText.isEmpty()) {
            return encryptedText;
        }
        
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        
        byte[] decodedBytes = Base64.getDecoder().decode(encryptedText);
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);
        
        return new String(decryptedBytes);
    }

    /**
     * Hash un mot de passe avec salt
     */
    public static String hashPassword(String password) throws Exception {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Mot de passe ne peut pas être vide");
        }
        
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        
        MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
        md.update(salt);
        
        byte[] hashedPassword = md.digest(password.getBytes());
        byte[] saltAndHash = new byte[salt.length + hashedPassword.length];
        
        System.arraycopy(salt, 0, saltAndHash, 0, salt.length);
        System.arraycopy(hashedPassword, 0, saltAndHash, salt.length, hashedPassword.length);
        
        return Base64.getEncoder().encodeToString(saltAndHash);
    }

    /**
     * Vérifie un mot de passe contre son hash
     */
    public static boolean verifyPassword(String password, String hash) throws Exception {
        if (password == null || hash == null) {
            return false;
        }
        
        byte[] saltAndHash = Base64.getDecoder().decode(hash);
        byte[] salt = new byte[16];
        System.arraycopy(saltAndHash, 0, salt, 0, 16);
        
        MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
        md.update(salt);
        
        byte[] hashedPassword = md.digest(password.getBytes());
        byte[] generatedHash = new byte[hashedPassword.length];
        System.arraycopy(saltAndHash, 16, generatedHash, 0, hashedPassword.length);
        
        return MessageDigest.isEqual(hashedPassword, generatedHash);
    }

    /**
     * Génère une clé secrète à partir d'une chaîne (utilisée pour les clés dérivées)
     */
    public static SecretKey generateKeyFromPassword(String password) throws Exception {
        MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
        byte[] hash = md.digest(password.getBytes());
        
        byte[] keyBytes = new byte[16];
        System.arraycopy(hash, 0, keyBytes, 0, 16);
        
        return new SecretKeySpec(keyBytes, 0, keyBytes.length, ALGORITHM);
    }

    /**
     * Hash une chaîne en SHA-256 (pour les empreintes numériques)
     */
    public static String hashSHA256(String input) throws Exception {
        if (input == null || input.isEmpty()) {
            return "";
        }
        
        MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
        byte[] hashBytes = digest.digest(input.getBytes());
        
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        
        return hexString.toString();
    }

    /**
     * Génère un token aléatoire sécurisé
     */
    public static String generateSecureToken() {
        byte[] randomBytes = new byte[32];
        new SecureRandom().nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    /**
     * Valide la complexité d'un mot de passe
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasUpperCase = password.matches(".*[A-Z].*");
        boolean hasLowerCase = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecialChar = password.matches(".*[@$!%*?&].*");
        
        return hasUpperCase && hasLowerCase && hasDigit && hasSpecialChar;
    }
}
