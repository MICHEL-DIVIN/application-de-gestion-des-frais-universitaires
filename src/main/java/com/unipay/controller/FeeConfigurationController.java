package com.unipay.controller;

import com.unipay.model.Class;
import com.unipay.service.ClassService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Contrôleur pour la configuration des frais
 */
public class FeeConfigurationController {

    @FXML private TextField totalAmountField;
    @FXML private TextField partialAmountField;
    @FXML private TextArea descriptionArea;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private Stage dialogStage;
    private Class clazz;
    private final ClassService classService = new ClassService();

    @FXML
    public void initialize() {
        // Rien de particulier pour l'instant
    }

    /**
     * Initialise le contrôleur pour une classe donnée et pré-remplit les champs.
     */
    public void initForClass(Class clazz) {
        this.clazz = clazz;
        if (dialogStage != null) {
            dialogStage.setTitle("Configuration des frais - " + clazz.getName());
        }

        try {
            double currentAnnualFee = classService.getAnnualFee(clazz.getId());
            if (currentAnnualFee > 0) {
                totalAmountField.setText(String.valueOf(currentAnnualFee));
            }
        } catch (Exception e) {
            showError("Impossible de charger les frais actuels: " + e.getMessage());
        }
    }

    @FXML
    private void handleSave() {
        try {
            if (clazz == null) {
                showError("Aucune classe sélectionnée pour la configuration des frais.");
                return;
            }

            String totalAmount = totalAmountField.getText();
            String partialAmount = partialAmountField.getText();

            if (totalAmount == null || totalAmount.isBlank()) {
                showError("Veuillez saisir le montant total des frais.");
                return;
            }

            double total;
            try {
                total = Double.parseDouble(totalAmount.replace(',', '.'));
            } catch (NumberFormatException nfe) {
                showError("Montant total invalide.");
                return;
            }

            if (partialAmount != null && !partialAmount.isBlank()) {
                try {
                    Double.parseDouble(partialAmount.replace(',', '.'));
                } catch (NumberFormatException nfe) {
                    showError("Montant partiel invalide.");
                    return;
                }
            }

            try {
                classService.setAnnualFee(clazz.getId(), total);
            } catch (ClassService.ValidationException ve) {
                showError(ve.getMessage());
                return;
            }

            showInfo("Configuration des frais sauvegardée avec succès");
            closeDialog();
        } catch (Exception e) {
            showError("Erreur lors de la sauvegarde: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText("Succès");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText("Erreur");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeDialog() {
        if (dialogStage != null) {
            dialogStage.close();
        }
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }
}
