package com.unipay.controller;

import com.unipay.dao.UserDAO;
import com.unipay.model.User;
import com.unipay.security.ValidationService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;

/**
 * ✅ Contrôleur CORRIGÉ pour la page Login
 * Avec méthode loadDashboard uniformisée qui préserve les dimensions
 */
public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private CheckBox rememberCheckbox;

    private UserDAO userDAO;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }

        // Validation du format du nom d'utilisateur avec ValidationService
        if (!ValidationService.isValidUsername(username)) {
            String error = ValidationService.getValidationError("username", username);
            showError(error);
            return;
        }

        try {
            User user = userDAO.authenticate(username, password);
            if (user != null) {
                // Sauvegarder l'utilisateur connecté
                SessionManager.getInstance().setCurrentUser(user);

                // Charger le dashboard
                loadDashboard();
            } else {
                showError("Nom d'utilisateur ou mot de passe incorrect");
            }
        } catch (SQLException e) {
            showError("Erreur de connexion à la base de données");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/register.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();

            // ✅ Pour Register, on peut garder la taille de la fenêtre de Login
            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();

            Scene newScene = new Scene(root, currentWidth, currentHeight);
            stage.setScene(newScene);
            stage.setTitle("Inscription - UniPayGestion");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    /**
     * ✅ CORRECTION CRITIQUE: Méthode loadDashboard uniformisée
     *
     * Cette méthode est spéciale car Login est souvent dans une petite fenêtre,
     * mais Dashboard doit s'ouvrir maximisé. On gère ce cas particulier.
     */
    private void loadDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/dasbord.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();

            // ✅ CAS SPÉCIAL: Login → Dashboard
            // La fenêtre de login est petite, mais on veut que Dashboard soit maximisé
            // On doit d'abord définir une taille raisonnable AVANT de maximiser

            // Obtenir la taille actuelle (peut être petite si c'est Login)
            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();

            // Si la fenêtre est trop petite (Login), définir une taille par défaut
            if (currentWidth < 800 || currentHeight < 600) {
                currentWidth = 1200;
                currentHeight = 800;
            }

            // Créer la scène avec une taille raisonnable
            Scene newScene = new Scene(root, currentWidth, currentHeight);
            stage.setScene(newScene);
            stage.setTitle("Tableau de bord - UniPayGestion");

            // ✅ Maximiser APRÈS avoir défini la scène
            stage.setMaximized(true);

        } catch (IOException e) {
            e.printStackTrace();
            showError("Erreur lors du chargement du tableau de bord");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}