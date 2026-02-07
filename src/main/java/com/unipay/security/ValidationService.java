package com.unipay.security;

import java.util.regex.Pattern;

/**
 * Service de validation côté serveur pour tous les inputs
 */
public class ValidationService {
    
    // Patterns de validation
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^[0-9+\\-\\s()]{7,}$");
    
    private static final Pattern USERNAME_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    
    private static final Pattern PASSWORD_PATTERN = 
        Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");
    
    private static final Pattern AMOUNT_PATTERN = 
        Pattern.compile("^\\d+(\\.\\d{1,2})?$");

    /**
     * Valide une adresse email
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Valide un numéro de téléphone
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * Valide un nom d'utilisateur (3-20 caractères alphanumériques/underscore)
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.isEmpty()) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username).matches();
    }

    /**
     * Valide un mot de passe (min 8 chars, majuscule, minuscule, chiffre, caractère spécial)
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }

    /**
     * Valide un montant (nombre décimal positif)
     */
    public static boolean isValidAmount(Double amount) {
        if (amount == null) {
            return false;
        }
        return amount > 0 && amount <= 999999.99;
    }

    /**
     * Valide un montant (String)
     */
    public static boolean isValidAmount(String amount) {
        if (amount == null || amount.isEmpty()) {
            return false;
        }
        return AMOUNT_PATTERN.matcher(amount).matches();
    }

    /**
     * Valide un nom (non vide, 2-100 caractères)
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return name.length() >= 2 && name.length() <= 100;
    }

    /**
     * Valide une année (format 4 chiffres)
     */
    public static boolean isValidYear(int year) {
        int currentYear = java.time.Year.now().getValue();
        return year >= 1900 && year <= currentYear + 10;
    }

    /**
     * Prévient l'injection SQL (sanitization basique)
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }
        return input.trim()
                   .replaceAll("([';\"\\-])", "\\\\$1")
                   .replaceAll("(--|/\\*|\\*/|xp_|sp_)", "");
    }

    /**
     * Valide l'absence de caractères malveillants
     */
    public static boolean isSafeInput(String input) {
        if (input == null) {
            return false;
        }
        return !input.contains("'") && !input.contains("\"") && !input.contains(";");
    }

    /**
     * Valide un ID (doit être un nombre positif)
     */
    public static boolean isValidId(int id) {
        return id > 0;
    }

    /**
     * Obtient les messages d'erreur de validation
     */
    public static String getValidationError(String field, Object value) {
        if (value == null) {
            return field + " ne peut pas être vide";
        }
        
        if (field.equalsIgnoreCase("email")) {
            return "Email invalide";
        } else if (field.equalsIgnoreCase("phone")) {
            return "Numéro de téléphone invalide";
        } else if (field.equalsIgnoreCase("username")) {
            return "Nom d'utilisateur: 3-20 caractères alphanumériques";
        } else if (field.equalsIgnoreCase("password")) {
            return "Mot de passe: min 8 caractères, majuscule, minuscule, chiffre, caractère spécial";
        } else if (field.equalsIgnoreCase("amount")) {
            return "Montant invalide (nombre positif avec max 2 décimales)";
        }
        
        return field + " invalide";
    }
}
