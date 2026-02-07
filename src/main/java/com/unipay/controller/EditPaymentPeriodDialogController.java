package com.unipay.controller;

import com.unipay.model.PaymentPeriod;
import com.unipay.model.AcademicYear;
import com.unipay.service.AcademicYearService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Contrôleur pour éditer une période de paiement
 */
public class EditPaymentPeriodDialogController {
    
    private final AcademicYearService service = new AcademicYearService();
    
    @FXML private TextField nameField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private DatePicker dueDatePicker;
    @FXML private TextField feeAmountField;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    
    private PaymentPeriod period;
    private AcademicYear academicYear;
    private AcademicYearController parentController;
    private boolean isCreating = true;

    public void initForCreation(AcademicYear year, AcademicYearController parentController) {
        this.academicYear = year;
        this.parentController = parentController;
        this.isCreating = true;
        this.period = new PaymentPeriod();
        
        saveButton.setOnAction(e -> saveNewPeriod());
        cancelButton.setOnAction(e -> cancel());
    }

    public void initForEdit(PaymentPeriod period, AcademicYearController parentController) {
        this.period = period;
        this.parentController = parentController;
        this.isCreating = false;
        
        nameField.setText(period.getName());
        startDatePicker.setValue(period.getStartDate());
        endDatePicker.setValue(period.getEndDate());
        dueDatePicker.setValue(period.getDueDate());
        feeAmountField.setText(String.valueOf(period.getFeeAmount()));
        
        saveButton.setOnAction(e -> updatePeriod());
        cancelButton.setOnAction(e -> cancel());
    }

    @FXML
    private void saveNewPeriod() {
        if (!validateInputs()) return;
        
        try {
            String name = nameField.getText().trim();
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();
            double fee = Double.parseDouble(feeAmountField.getText());
            
            service.addPaymentPeriod(academicYear.getId(), name, startDate, endDate, fee);
            
            // Mettre à jour la date d'échéance
            PaymentPeriod newPeriod = new PaymentPeriod(academicYear.getId(), name, startDate, endDate, fee);
            newPeriod.setDueDate(dueDatePicker.getValue());
            
            showSuccess("Période créée avec succès");
            close();
        } catch (SQLException | IllegalArgumentException e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    private void updatePeriod() {
        if (!validateInputs()) return;
        
        try {
            period.setName(nameField.getText().trim());
            period.setStartDate(startDatePicker.getValue());
            period.setEndDate(endDatePicker.getValue());
            period.setDueDate(dueDatePicker.getValue());
            period.setFeeAmount(Double.parseDouble(feeAmountField.getText()));
            
            service.updatePaymentPeriod(period);
            showSuccess("Période mise à jour");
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
        try {
            Double.parseDouble(feeAmountField.getText());
        } catch (NumberFormatException e) {
            showError("Validation", "Le montant doit être un nombre");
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
