package com.unipay.controller;

import com.unipay.model.AcademicYear;
import com.unipay.service.AcademicYearService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Contrôleur pour éditer une année académique
 */
public class EditAcademicYearDialogController {
    
    private final AcademicYearService service = new AcademicYearService();
    
    @FXML private TextField nameField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextField totalFeeField;
    @FXML private ComboBox<String> statusCombo;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    
    private AcademicYear academicYear;
    private AcademicYearController parentController;
    private boolean isCreating = true;

    public void initForCreation(AcademicYearController parentController) {
        this.parentController = parentController;
        this.isCreating = true;
        this.academicYear = new AcademicYear();
        
        statusCombo.getItems().addAll("ACTIVE", "CLOSED", "ARCHIVED");
        statusCombo.setValue("ACTIVE");
        
        saveButton.setOnAction(e -> saveNewYear());
        cancelButton.setOnAction(e -> cancel());
    }

    public void initForEdit(AcademicYear year, AcademicYearController parentController) {
        this.parentController = parentController;
        this.academicYear = year;
        this.isCreating = false;
        
        nameField.setText(year.getName());
        startDatePicker.setValue(year.getStartDate());
        endDatePicker.setValue(year.getEndDate());
        totalFeeField.setText(String.valueOf(year.getTotalFeeAmount()));
        
        statusCombo.getItems().addAll("ACTIVE", "CLOSED", "ARCHIVED");
        statusCombo.setValue(year.getStatus());
        
        saveButton.setOnAction(e -> updateYear());
        cancelButton.setOnAction(e -> cancel());
    }

    @FXML
    private void saveNewYear() {
        if (!validateInputs()) return;
        
        try {
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();
            String name = nameField.getText() != null ? nameField.getText().trim() : "";
            if (name.isEmpty()) {
                // Générer automatiquement un nom à partir des années des dates
                int startYear = startDate.getYear();
                int endYear = endDate.getYear();
                name = startYear + "-" + endYear;
            }
            String feeText = totalFeeField.getText() != null ? totalFeeField.getText().trim() : "";
            double totalFee = feeText.isEmpty() ? 0.0 : Double.parseDouble(feeText);
            
            service.createAcademicYear(name, startDate, endDate, totalFee);
            showSuccess("Année académique créée avec succès");
            close();
        } catch (SQLException | IllegalArgumentException e) {
            showError("Erreur lors de la création", e.getMessage());
        }
    }

    @FXML
    private void updateYear() {
        if (!validateInputs()) return;
        
        try {
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();
            String name = nameField.getText() != null ? nameField.getText().trim() : "";
            if (name.isEmpty()) {
                int startYear = startDate.getYear();
                int endYear = endDate.getYear();
                name = startYear + "-" + endYear;
            }

            academicYear.setName(name);
            academicYear.setStartDate(startDate);
            academicYear.setEndDate(endDate);
            String feeText = totalFeeField.getText() != null ? totalFeeField.getText().trim() : "";
            double totalFee = feeText.isEmpty() ? 0.0 : Double.parseDouble(feeText);
            academicYear.setTotalFeeAmount(totalFee);
            academicYear.setStatus(statusCombo.getValue());
            
            service.updateAcademicYear(academicYear);
            showSuccess("Année académique mise à jour");
            close();
        } catch (SQLException | IllegalArgumentException e) {
            showError("Erreur lors de la mise à jour", e.getMessage());
        }
    }

    private boolean validateInputs() {
        if (startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
            showError("Validation", "Les dates sont obligatoires");
            return false;
        }
        if (startDatePicker.getValue().isAfter(endDatePicker.getValue())) {
            showError("Validation", "La date de début doit être avant la date de fin");
            return false;
        }
        String feeText = totalFeeField.getText() != null ? totalFeeField.getText().trim() : "";
        if (!feeText.isEmpty()) {
            try {
                Double.parseDouble(feeText);
            } catch (NumberFormatException e) {
                showError("Validation", "Le montant doit être un nombre");
                return false;
            }
        }
        return true;
    }

    @FXML
    private void cancel() {
        close();
    }

    private void close() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
