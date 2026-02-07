package com.unipay.controller;

import com.unipay.dao.PaymentDAO;
import com.unipay.model.Payment;
import com.unipay.service.PaymentService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Gère la réconciliation bancaire
 */
public class ReconciliationController {
    @FXML private DatePicker reconciliationDatePicker;
    @FXML private TextField systemTotalField;
    @FXML private TextField bankTotalField;
    @FXML private TextField varianceField;
    @FXML private Label statusLabel;
    @FXML private TableView<Payment> paymentsTable;
    @FXML private Button generateButton;
    @FXML private Button saveButton;

    private PaymentDAO paymentDAO;
    private PaymentService paymentService;
    private ObservableList<Payment> paymentsList;

    @FXML
    public void initialize() {
        paymentDAO = new PaymentDAO();
        paymentService = new PaymentService();
        paymentsList = FXCollections.observableArrayList();
        
        reconciliationDatePicker.setValue(LocalDate.now());
        setupTable();
        setupListeners();
    }

    private void setupTable() {
        TableColumn<Payment, String> receiptCol = new TableColumn<>("N° Reçu");
        receiptCol.setCellValueFactory(new PropertyValueFactory<>("receiptNumber"));

        TableColumn<Payment, Integer> studentCol = new TableColumn<>("Étudiant");
        studentCol.setCellValueFactory(new PropertyValueFactory<>("studentId"));

        TableColumn<Payment, Double> amountCol = new TableColumn<>("Montant");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<Payment, String> methodCol = new TableColumn<>("Méthode");
        methodCol.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));

        TableColumn<Payment, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));

        paymentsTable.getColumns().addAll(receiptCol, studentCol, amountCol, methodCol, dateCol);
    }

    private void setupListeners() {
        bankTotalField.textProperty().addListener((obs, oldVal, newVal) -> {
            calculateVariance();
        });
    }

    @FXML
    private void handleGenerate() {
        try {
            LocalDate date = reconciliationDatePicker.getValue();
            
            // Charger les paiements du jour
            List<Payment> dailyPayments = paymentDAO.findByDateRange(date, date);
            dailyPayments = dailyPayments.stream()
                .filter(p -> "VALIDE".equals(p.getStatus()))
                .toList();
            
            paymentsList.clear();
            paymentsList.addAll(dailyPayments);
            paymentsTable.setItems(paymentsList);
            
            // Calculer le total système
            double systemTotal = dailyPayments.stream()
                .mapToDouble(Payment::getAmount)
                .sum();
            
            systemTotalField.setText(String.format("%.2f", systemTotal));
            statusLabel.setText("Nombre de transactions: " + dailyPayments.size());
        } catch (SQLException e) {
            showError("Erreur BD", "Impossible de charger les paiements");
            e.printStackTrace();
        }
    }

    private void calculateVariance() {
        try {
            double systemTotal = Double.parseDouble(systemTotalField.getText());
            double bankTotal = bankTotalField.getText().isEmpty() ? 0 : 
                             Double.parseDouble(bankTotalField.getText());
            
            double variance = systemTotal - bankTotal;
            varianceField.setText(String.format("%.2f", variance));
            
            // Mettre à jour le statut
            if (Math.abs(variance) < 0.01) {
                statusLabel.setStyle("-fx-text-fill: green;");
                statusLabel.setText("✓ Réconciliation OK");
            } else {
                statusLabel.setStyle("-fx-text-fill: orange;");
                statusLabel.setText("⚠ Variance: " + String.format("%.2f FCFA", variance));
            }
        } catch (NumberFormatException e) {
            // Ignorer si le champ n'est pas un nombre valide
        }
    }

    @FXML
    private void handleSave() {
        try {
            if (bankTotalField.getText().isEmpty()) {
                showError("Données manquantes", "Veuillez entrer le total bancaire");
                return;
            }
            
            LocalDate date = reconciliationDatePicker.getValue();
            String bankTotal = bankTotalField.getText();
            
            PaymentService.ReconciliationReport report = 
                paymentService.generateReconciliation(date, bankTotal);
            
            if (report.isMatched) {
                showInfo("Succès", "Réconciliation réussie! Les montants correspondent.");
            } else {
                showAlert("Attention", "Variance détectée: " + 
                         String.format("%.2f FCFA", report.variance));
            }
        } catch (SQLException | NumberFormatException e) {
            showError("Erreur", "Erreur lors de la réconciliation: " + e.getMessage());
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) generateButton.getScene().getWindow();
        stage.close();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
