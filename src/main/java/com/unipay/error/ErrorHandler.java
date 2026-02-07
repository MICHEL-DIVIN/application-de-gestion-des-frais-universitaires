package com.unipay.error;

import com.unipay.audit.AuditLogger;
import javafx.scene.control.Alert;

/**
 * Gestionnaire centralisé des erreurs avec logging
 */
public class ErrorHandler {

    /**
     * Types d'erreurs
     */
    public enum ErrorType {
        VALIDATION_ERROR("Erreur de Validation", "Les données entrées sont invalides"),
        DATABASE_ERROR("Erreur de Base de Données", "Une erreur est survenue lors de l'accès à la BD"),
        AUTHENTICATION_ERROR("Erreur d'Authentification", "Identifiants invalides"),
        AUTHORIZATION_ERROR("Erreur d'Autorisation", "Vous n'avez pas accès à cette ressource"),
        ENCRYPTION_ERROR("Erreur de Cryptage", "Erreur lors du traitement de sécurité"),
        FILE_ERROR("Erreur de Fichier", "Impossible de traiter le fichier"),
        NETWORK_ERROR("Erreur Réseau", "Problème de connexion"),
        UNKNOWN_ERROR("Erreur Inconnue", "Une erreur inattendue s'est produite");

        private final String title;
        private final String defaultMessage;

        ErrorType(String title, String defaultMessage) {
            this.title = title;
            this.defaultMessage = defaultMessage;
        }

        public String getTitle() {
            return title;
        }

        public String getDefaultMessage() {
            return defaultMessage;
        }
    }

    /**
     * Gère une erreur de validation
     */
    public static void handleValidationError(String field, String message) {
        String errorMsg = "Erreur de validation dans " + field + ": " + message;
        logError(ErrorType.VALIDATION_ERROR, errorMsg, null);
        showErrorDialog(ErrorType.VALIDATION_ERROR, errorMsg);
    }

    /**
     * Gère une erreur de base de données
     */
    public static void handleDatabaseError(String operation, Exception exception) {
        String errorMsg = "Erreur BD lors de " + operation + ": " + exception.getMessage();
        logError(ErrorType.DATABASE_ERROR, errorMsg, exception);
        showErrorDialog(ErrorType.DATABASE_ERROR, "Impossible de traiter l'opération de base de données");
    }

    /**
     * Gère une erreur d'authentification
     */
    public static void handleAuthenticationError(String username) {
        String errorMsg = "Authentification échouée pour l'utilisateur: " + username;
        AuditLogger.logAuthenticationAttempt(username, false, "Erreur de validation");
        logError(ErrorType.AUTHENTICATION_ERROR, errorMsg, null);
        showErrorDialog(ErrorType.AUTHENTICATION_ERROR, "Nom d'utilisateur ou mot de passe incorrect");
    }

    /**
     * Gère une erreur d'autorisation
     */
    public static void handleAuthorizationError(String userId, String resource) {
        String errorMsg = "Accès non autorisé: User=" + userId + " tentant d'accéder à " + resource;
        AuditLogger.logUnauthorizedAccess(userId, resource, "Permissions insuffisantes");
        logError(ErrorType.AUTHORIZATION_ERROR, errorMsg, null);
        showErrorDialog(ErrorType.AUTHORIZATION_ERROR, 
                       "Vous n'avez pas la permission d'accéder à cette ressource");
    }

    /**
     * Gère une erreur de cryptage
     */
    public static void handleEncryptionError(String operation, Exception exception) {
        String errorMsg = "Erreur de cryptage lors de " + operation + ": " + exception.getMessage();
        logError(ErrorType.ENCRYPTION_ERROR, errorMsg, exception);
        showErrorDialog(ErrorType.ENCRYPTION_ERROR, "Erreur de sécurité lors du traitement");
    }

    /**
     * Gère une erreur de fichier
     */
    public static void handleFileError(String operation, Exception exception) {
        String errorMsg = "Erreur fichier lors de " + operation + ": " + exception.getMessage();
        logError(ErrorType.FILE_ERROR, errorMsg, exception);
        showErrorDialog(ErrorType.FILE_ERROR, "Impossible de traiter le fichier");
    }

    /**
     * Gère une erreur réseau
     */
    public static void handleNetworkError(Exception exception) {
        String errorMsg = "Erreur réseau: " + exception.getMessage();
        logError(ErrorType.NETWORK_ERROR, errorMsg, exception);
        showErrorDialog(ErrorType.NETWORK_ERROR, 
                       "Problème de connexion. Veuillez vérifier votre connexion réseau");
    }

    /**
     * Gère une erreur générique
     */
    public static void handleError(Exception exception) {
        String errorMsg = "Erreur inattendue: " + exception.getClass().getName() + " - " + 
                         exception.getMessage();
        logError(ErrorType.UNKNOWN_ERROR, errorMsg, exception);
        showErrorDialog(ErrorType.UNKNOWN_ERROR, 
                       "Une erreur inattendue s'est produite. Veuillez contacter le support");
    }

    /**
     * Enregistre une erreur dans les logs d'audit
     */
    private static void logError(ErrorType type, String message, Exception exception) {
        if (exception != null) {
            AuditLogger.logSystemError(type.toString(), exception);
        } else {
            System.err.println("[" + type.getTitle() + "] " + message);
        }
    }

    /**
     * Affiche une boîte de dialogue d'erreur
     */
    private static void showErrorDialog(ErrorType type, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(type.getTitle());
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Affiche une boîte de dialogue d'avertissement
     */
    public static void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Affiche une boîte de dialogue d'information
     */
    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Affiche une boîte de confirmation
     */
    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait().get() == javafx.scene.control.ButtonType.OK;
    }

    /**
     * Valide une opération avant exécution
     */
    public static boolean validateOperation(String operationName, Validator validator) {
        try {
            return validator.validate();
        } catch (Exception e) {
            handleValidationError(operationName, e.getMessage());
            return false;
        }
    }

    /**
     * Interface pour la validation
     */
    @FunctionalInterface
    public interface Validator {
        boolean validate() throws Exception;
    }

    /**
     * Gère une opération protégée
     */
    public static <T> T executeProtected(String operationName, ProtectedOperation<T> operation) {
        try {
            return operation.execute();
        } catch (IllegalArgumentException e) {
            handleValidationError(operationName, e.getMessage());
            return null;
        } catch (SQLException e) {
            handleDatabaseError(operationName, e);
            return null;
        } catch (Exception e) {
            handleError(e);
            return null;
        }
    }

    /**
     * Interface pour les opérations protégées
     */
    @FunctionalInterface
    public interface ProtectedOperation<T> {
        T execute() throws Exception;
    }

    // Exception custom pour import
    public static class SQLException extends Exception {
        public SQLException(String message) {
            super(message);
        }
    }
}
