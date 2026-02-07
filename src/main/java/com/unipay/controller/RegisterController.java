package com.unipay.controller;

import com.unipay.dao.UserDAO;
import com.unipay.model.User;
import com.unipay.security.ValidationService;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Timer;
import java.util.TimerTask;
import java.util.regex.Pattern;

/**
 * Contrôleur pour la page d'inscription
 * Gère la création de nouveaux comptes utilisateur avec validation complète
 *
 * @author UniPay Team
 * @version 1.0
 */
public class RegisterController {

    // ============================================
    // FXML FIELDS - Correspondant au FXML
    // ============================================
    @FXML private TextField fullNameField;          // Nom
    @FXML private TextField usernameField;          // Prénom
    @FXML private TextField emailField;             // Nom d'utilisateur (login)
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField visiblePasswordField;
    @FXML private TextField visibleConfirmPasswordField;
    @FXML private CheckBox showPasswordCheckBox;
    @FXML private ComboBox<String> posteComboBox;   // Au lieu de roleComboBox
    @FXML private Label errorLabel;                 // Au lieu de messageLabel

    // ============================================
    // CONSTANTS
    // ============================================
    private static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int SUCCESS_REDIRECT_DELAY = 2000; // 2 secondes

    // ============================================
    // FIELDS
    // ============================================
    private UserDAO userDAO;

    // ============================================
    // INITIALIZATION
    // ============================================

    /**
     * Initialise le contrôleur après que tous les éléments FXML soient chargés
     * Configure les ComboBox, listeners et état initial
     */
    @FXML
    public void initialize() {
        initializeDAO();
        initializePosteComboBox();
        initializeErrorLabel();
        setupInputValidationListeners();
        setupPasswordToggle();
    }

    /**
     * Initialise le DAO pour la gestion des utilisateurs
     */
    private void initializeDAO() {
        try {
            userDAO = new UserDAO();
        } catch (Exception e) {
            showErrorMessage("Erreur de connexion à la base de données");
            e.printStackTrace();
        }
    }

    /**
     * Initialise le ComboBox avec les postes disponibles
     */
    private void initializePosteComboBox() {
        posteComboBox.getItems().addAll(
                "ADMINISTRATEUR",
                "CAISSIER",
                "GESTIONNAIRE"
        );

        // Sélectionner "GESTIONNAIRE" par défaut (rôle le plus commun)
        posteComboBox.getSelectionModel().selectLast();
    }

    /**
     * Initialise l'état du label d'erreur
     */
    private void initializeErrorLabel() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    /**
     * Configure la synchronisation entre PasswordField et TextField
     */
    private void setupPasswordToggle() {
        // Synchroniser le texte du mot de passe
        passwordField.textProperty().addListener((obs, old, newVal) -> {
            if (!visiblePasswordField.isFocused()) {
                visiblePasswordField.setText(newVal);
            }
        });

        visiblePasswordField.textProperty().addListener((obs, old, newVal) -> {
            if (!passwordField.isFocused()) {
                passwordField.setText(newVal);
            }
        });

        // Synchroniser le texte de confirmation
        confirmPasswordField.textProperty().addListener((obs, old, newVal) -> {
            if (!visibleConfirmPasswordField.isFocused()) {
                visibleConfirmPasswordField.setText(newVal);
            }
        });

        visibleConfirmPasswordField.textProperty().addListener((obs, old, newVal) -> {
            if (!confirmPasswordField.isFocused()) {
                confirmPasswordField.setText(newVal);
            }
        });
    }

    /**
     * Configure les listeners de validation en temps réel
     */
    private void setupInputValidationListeners() {
        // Validation du nom complet (lettres et espaces uniquement)
        fullNameField.textProperty().addListener((obs, old, newVal) -> {
            if (errorLabel.isVisible()) {
                hideMessage();
            }
        });

        // Validation de l'email en temps réel
        emailField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused && !emailField.getText().isEmpty()) {
                validateEmailField();
            }
        });

        // Validation du nom d'utilisateur (prénom)
        usernameField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused && !usernameField.getText().isEmpty()) {
                validateUsernameField();
            }
        });

        // Validation de confirmation du mot de passe
        confirmPasswordField.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.isEmpty() && !newVal.equals(passwordField.getText())) {
                confirmPasswordField.setStyle("-fx-border-color: #ef4444; -fx-border-width: 2px;");
            } else {
                confirmPasswordField.setStyle("");
            }
        });
    }

    // ============================================
    // EVENT HANDLERS
    // ============================================

    /**
     * Gère l'affichage/masquage du mot de passe
     */
    @FXML
    private void togglePasswordVisibility() {
        boolean showPassword = showPasswordCheckBox.isSelected();

        // Toggle mot de passe principal
        passwordField.setVisible(!showPassword);
        passwordField.setManaged(!showPassword);
        visiblePasswordField.setVisible(showPassword);
        visiblePasswordField.setManaged(showPassword);

        // Toggle confirmation mot de passe
        confirmPasswordField.setVisible(!showPassword);
        confirmPasswordField.setManaged(!showPassword);
        visibleConfirmPasswordField.setVisible(showPassword);
        visibleConfirmPasswordField.setManaged(showPassword);
    }

    /**
     * Gère le processus d'inscription
     * Valide les entrées, vérifie les doublons et crée le compte utilisateur
     */
    @FXML
    private void handleRegister() {
        if (!validateAllInputs()) {
            return;
        }

        try {
            // Vérifier les doublons
            if (checkDuplicateUsername()) {
                return;
            }

            if (checkDuplicateEmail()) {
                return;
            }

            // Créer et enregistrer l'utilisateur
            User newUser = createUserFromInputs();
            userDAO.create(newUser);

            // Afficher le message de succès
            showSuccessMessage("✓ Compte créé avec succès !");

            // Rediriger vers la page de connexion après un délai
            scheduleRedirectToLogin();

        } catch (SQLException e) {
            showErrorMessage("Erreur lors de la création du compte. Veuillez réessayer.");
            e.printStackTrace();
        } catch (Exception e) {
            showErrorMessage("Une erreur inattendue s'est produite.");
            e.printStackTrace();
        }
    }

    /**
     * Retourne à la page de connexion
     */
    @FXML
    private void handleBackToLogin() {
        try {
            loadScene("/Login.fxml", "Connexion - UniPayGestion");
        } catch (IOException e) {
            showErrorMessage("Erreur lors du chargement de la page de connexion");
            e.printStackTrace();
        }
    }

    /**
     * Ferme la fenêtre de l'application
     */
    @FXML
    private void handleClose() {
        Stage stage = (Stage) fullNameField.getScene().getWindow();
        stage.close();
    }

    // ============================================
    // VALIDATION METHODS
    // ============================================

    /**
     * Valide tous les champs du formulaire
     * @return true si tous les champs sont valides, false sinon
     */
    private boolean validateAllInputs() {
        // Validation du nom complet
        if (fullNameField.getText().trim().isEmpty()) {
            showErrorMessage("⚠ Le nom est requis");
            fullNameField.requestFocus();
            return false;
        }

        if (fullNameField.getText().trim().length() < 3) {
            showErrorMessage("⚠ Le nom doit contenir au moins 3 caractères");
            fullNameField.requestFocus();
            return false;
        }

        // Validation du prénom (usernameField dans le FXML)
        if (usernameField.getText().trim().isEmpty()) {
            showErrorMessage("⚠ Le prénom est requis");
            usernameField.requestFocus();
            return false;
        }

        if (usernameField.getText().trim().length() < 3) {
            showErrorMessage("⚠ Le prénom doit contenir au moins 3 caractères");
            usernameField.requestFocus();
            return false;
        }

        // Validation du nom d'utilisateur (login - emailField dans le FXML)
        if (emailField.getText().trim().isEmpty()) {
            showErrorMessage("⚠ Le nom d'utilisateur est requis");
            emailField.requestFocus();
            return false;
        }

        String username = emailField.getText().trim();
        if (!ValidationService.isValidUsername(username)) {
            showErrorMessage(ValidationService.getValidationError("username", username));
            emailField.requestFocus();
            return false;
        }

        // Validation du poste
        if (posteComboBox.getValue() == null) {
            showErrorMessage("⚠ Veuillez sélectionner un poste");
            posteComboBox.requestFocus();
            return false;
        }

        // Validation du mot de passe
        String password = showPasswordCheckBox.isSelected() ?
                visiblePasswordField.getText() : passwordField.getText();

        if (password.isEmpty()) {
            showErrorMessage("⚠ Le mot de passe est requis");
            passwordField.requestFocus();
            return false;
        }

        if (!ValidationService.isValidPassword(password)) {
            showErrorMessage(ValidationService.getValidationError("password", password));
            passwordField.requestFocus();
            return false;
        }

        // Validation de la confirmation du mot de passe
        String confirmPassword = showPasswordCheckBox.isSelected() ?
                visibleConfirmPasswordField.getText() : confirmPasswordField.getText();

        if (!password.equals(confirmPassword)) {
            showErrorMessage("⚠ Les mots de passe ne correspondent pas");
            confirmPasswordField.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Valide le format de l'email en temps réel
     */
    private void validateEmailField() {
        String text = emailField.getText().trim();
        if (text.length() < MIN_USERNAME_LENGTH) {
            emailField.setStyle("-fx-border-color: #ef4444; -fx-border-width: 2px;");
        } else {
            emailField.setStyle("");
        }
    }

    /**
     * Valide le nom d'utilisateur en temps réel
     */
    private void validateUsernameField() {
        if (usernameField.getText().trim().length() < MIN_USERNAME_LENGTH) {
            usernameField.setStyle("-fx-border-color: #ef4444; -fx-border-width: 2px;");
        } else {
            usernameField.setStyle("");
        }
    }

    /**
     * Vérifie si l'email est valide selon le pattern défini
     * @param email L'email à valider
     * @return true si l'email est valide, false sinon
     */
    private boolean isValidEmail(String email) {
        return Pattern.compile(EMAIL_PATTERN).matcher(email).matches();
    }

    /**
     * Vérifie si le nom d'utilisateur existe déjà
     * @return true si le username existe déjà, false sinon
     */
    private boolean checkDuplicateUsername() throws SQLException {
        String username = emailField.getText().trim(); // emailField = login/username dans FXML
        if (userDAO.findByUsername(username) != null) {
            showErrorMessage("⚠ Ce nom d'utilisateur est déjà pris");
            emailField.requestFocus();
            return true;
        }
        return false;
    }

    /**
     * Vérifie si l'email existe déjà
     * @return true si l'email existe déjà, false sinon
     */
    private boolean checkDuplicateEmail() throws SQLException {
        // Construire l'email à partir du nom et prénom si nécessaire
        // Ou utiliser un autre champ si disponible
        // Pour l'instant, on skip cette validation car pas de champ email dans FXML
        return false;
    }

    // ============================================
    // USER CREATION
    // ============================================

    /**
     * Crée un objet User à partir des champs du formulaire
     * @return Nouvel objet User avec les données du formulaire
     */
    private User createUserFromInputs() {
        String password = showPasswordCheckBox.isSelected() ?
                visiblePasswordField.getText() : passwordField.getText();

        // Adapter selon la structure de votre modèle User
        return new User(
                fullNameField.getText().trim() + " " + usernameField.getText().trim(), // Nom complet
                emailField.getText().trim() + "@dgepat.cg", // Email généré ou à adapter
                emailField.getText().trim(), // Username (login)
                password,
                posteComboBox.getValue()
        );
    }

    // ============================================
    // UI FEEDBACK METHODS
    // ============================================

    /**
     * Affiche un message d'erreur avec animation
     * @param message Le message à afficher
     */
    private void showErrorMessage(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        animateFadeIn(errorLabel);
    }

    /**
     * Affiche un message de succès avec animation
     * @param message Le message à afficher
     */
    private void showSuccessMessage(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: green; -fx-font-size: 12px;");
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        animateFadeIn(errorLabel);
    }

    /**
     * Cache le message avec animation
     */
    private void hideMessage() {
        animateFadeOut(errorLabel);
    }

    // ============================================
    // NAVIGATION METHODS
    // ============================================

    /**
     * Charge une nouvelle scène
     * @param fxmlPath Chemin vers le fichier FXML
     * @param title Titre de la fenêtre
     */
    private void loadScene(String fxmlPath, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();
        Stage stage = (Stage) fullNameField.getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle(title);
    }

    /**
     * Programme la redirection vers la page de connexion
     */
    private void scheduleRedirectToLogin() {
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    try {
                        handleBackToLogin();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        }, SUCCESS_REDIRECT_DELAY);
    }

    // ============================================
    // ANIMATION METHODS
    // ============================================

    /**
     * Animation de fade-in pour un élément
     * @param node L'élément à animer
     */
    private void animateFadeIn(javafx.scene.Node node) {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), node);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();
    }

    /**
     * Animation de fade-out pour un élément
     * @param node L'élément à animer
     */
    private void animateFadeOut(javafx.scene.Node node) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), node);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> {
            node.setVisible(false);
            node.setManaged(false);
        });
        fadeOut.play();
    }
}