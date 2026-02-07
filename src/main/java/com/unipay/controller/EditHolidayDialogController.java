package com.unipay.controller;

import com.unipay.model.Holiday;
import com.unipay.model.AcademicYear;
import com.unipay.service.AcademicYearService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Contrôleur pour éditer un congé académique
 */
public class EditHolidayDialogController {
    
    private final AcademicYearService service = new AcademicYearService();
    
    @FXML private TextField nameField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextArea descriptionArea;
    @FXML private CheckBox mandatoryCheckBox;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    
    private Holiday holiday;
    private AcademicYear academicYear;
    private AcademicYearController parentController;
    private boolean isCreating = true;

    public void initForCreation(AcademicYear year, AcademicYearController parentController) {
        this.academicYear = year;
        this.parentController = parentController;
        this.isCreating = true;
        this.holiday = new Holiday();
        mandatoryCheckBox.setSelected(true);
        
        saveButton.setOnAction(e -> saveNewHoliday());
        cancelButton.setOnAction(e -> cancel());
    }

    public void initForEdit(Holiday holiday, AcademicYearController parentController) {
        this.holiday = holiday;
        this.parentController = parentController;
        this.isCreating = false;
        
        nameField.setText(holiday.getName());
        startDatePicker.setValue(holiday.getStartDate());
        endDatePicker.setValue(holiday.getEndDate());
        descriptionArea.setText(holiday.getDescription() != null ? holiday.getDescription() : "");
        mandatoryCheckBox.setSelected(holiday.isMandatory());
        
        saveButton.setOnAction(e -> updateHoliday());
        cancelButton.setOnAction(e -> cancel());
    }

    @FXML
    private void saveNewHoliday() {
        if (!validateInputs()) return;
        
        try {
            String name = nameField.getText().trim();
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();
            String description = descriptionArea.getText().trim();
            boolean mandatory = mandatoryCheckBox.isSelected();
            
            service.addHoliday(academicYear.getId(), name, startDate, endDate, description, mandatory);
            showSuccess("Congé créé avec succès");
            close();
        } catch (SQLException | IllegalArgumentException e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    private void updateHoliday() {
        if (!validateInputs()) return;
        
        try {
            holiday.setName(nameField.getText().trim());
            holiday.setStartDate(startDatePicker.getValue());
            holiday.setEndDate(endDatePicker.getValue());
            holiday.setDescription(descriptionArea.getText().trim());
            holiday.setMandatory(mandatoryCheckBox.isSelected());
            
            service.updateHoliday(holiday);
            showSuccess("Congé mis à jour");
            close();
        } catch (SQLException | IllegalArgumentException e) {
            showError("Erreur", e.getMessage());
        }
    }

    private boolean validateInputs() {
        if (nameField.getText().trim().isEmpty()) {
            showError("Validation", "Le nom est obligatoire");
            return false;
        }
        if (startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
            showError("Validation", "Les dates sont obligatoires");
            return false;
        }
        if (startDatePicker.getValue().isAfter(endDatePicker.getValue())) {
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
