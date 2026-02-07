package com.unipay.controller;

import com.unipay.model.AcademicYear;
import com.unipay.service.AcademicYearService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Contrôleur pour initialiser la prochaine année académique
 */
public class InitNextYearDialogController {
    
    private final AcademicYearService service = new AcademicYearService();
    
    @FXML private Label currentYearLabel;
    @FXML private TextField nextYearNameField;
    @FXML private DatePicker nextStartDatePicker;
    @FXML private DatePicker nextEndDatePicker;
    @FXML private CheckBox copyPeriodsCheckBox;
    @FXML private CheckBox copyHolidaysCheckBox;
    @FXML private Button initButton;
    @FXML private Button cancelButton;
    
    private AcademicYear currentYear;
    private AcademicYearController parentController;

    public void init(AcademicYear year, AcademicYearController parentController) {
        this.currentYear = year;
        this.parentController = parentController;
        
        currentYearLabel.setText(year.getName());
        
        // Proposer des valeurs par défaut pour l'année suivante
        LocalDate nextStartDate = year.getEndDate().plusDays(1);
        LocalDate nextEndDate = nextStartDate.plusYears(1).minusDays(1);
        
        nextStartDatePicker.setValue(nextStartDate);
        nextEndDatePicker.setValue(nextEndDate);
        
        // Générer un nom pour l'année suivante (ex: 2024-2025 → 2025-2026)
        int currentYear1 = year.getStartDate().getYear();
        int nextYear1 = currentYear1 + 1;
        nextYearNameField.setText(currentYear1 + "-" + nextYear1);
        
        copyPeriodsCheckBox.setSelected(true);
        copyHolidaysCheckBox.setSelected(true);
        
        initButton.setOnAction(e -> initializeYear());
        cancelButton.setOnAction(e -> cancel());
    }

    @FXML
    private void initializeYear() {
        if (!validateInputs()) return;
        
        try {
            String newYearName = nextYearNameField.getText().trim();
            LocalDate newStartDate = nextStartDatePicker.getValue();
            LocalDate newEndDate = nextEndDatePicker.getValue();
            
            AcademicYear newYear = service.initializeNextAcademicYear(
                currentYear.getId(),
                newYearName,
                newStartDate,
                newEndDate
            );
            
            showSuccess("Nouvelle année académique initialisée:\n" + newYear.getName());
            close();
        } catch (SQLException | IllegalArgumentException e) {
            showError("Erreur lors de l'initialisation", e.getMessage());
        }
    }

    private boolean validateInputs() {
        if (nextYearNameField.getText().trim().isEmpty()) {
            showError("Validation", "Le nom de l'année est obligatoire");
            return false;
        }
        if (nextStartDatePicker.getValue() == null || nextEndDatePicker.getValue() == null) {
            showError("Validation", "Les dates sont obligatoires");
            return false;
        }
        if (nextStartDatePicker.getValue().isAfter(nextEndDatePicker.getValue())) {
            showError("Validation", "La date de début doit être avant la date de fin");
            return false;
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
