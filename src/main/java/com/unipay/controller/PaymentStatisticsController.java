package com.unipay.controller;

import com.unipay.dao.PaymentDAO;
import com.unipay.model.Payment;
import com.unipay.service.PaymentService;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Affiche les statistiques détaillées des paiements
 */
public class PaymentStatisticsController {
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Label totalLabel;
    @FXML private Label cashLabel;
    @FXML private Label transferLabel;
    @FXML private Label mobileLabel;
    @FXML private Label cardLabel;
    @FXML private ProgressBar totalProgressBar;
    @FXML private ProgressBar cashProgressBar;
    @FXML private ProgressBar transferProgressBar;
    @FXML private ProgressBar mobileProgressBar;
    @FXML private ProgressBar cardProgressBar;
    @FXML private Label countLabel;
    @FXML private Label validatedLabel;
    @FXML private Label pendingLabel;
    @FXML private Label cancelledLabel;
    @FXML private TextArea detailsArea;
    @FXML private Button generateButton;

    private PaymentDAO paymentDAO;
    private PaymentService paymentService;

    @FXML
    public void initialize() {
        paymentDAO = new PaymentDAO();
        paymentService = new PaymentService();
        
        // Initialiser les dates
        LocalDate now = LocalDate.now();
        endDatePicker.setValue(now);
        startDatePicker.setValue(now.withDayOfMonth(1));
        
        loadStatistics();
    }

    private String formatCompactAmount(double amount) {
        double abs = Math.abs(amount);

        if (abs < 1_000) {
            return String.format("%.0f FCFA", amount);
        } else if (abs < 1_000_000) {
            return String.format("%.1fK FCFA", amount / 1_000);
        } else if (abs < 1_000_000_000) {
            return String.format("%.1fM FCFA", amount / 1_000_000);
        } else {
            return String.format("%.1fB FCFA", amount / 1_000_000_000);
        }
    }

    @FXML
    private void handleGenerate() {
        loadStatistics();
    }

    private void loadStatistics() {
        try {
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();
            
            if (startDate == null || endDate == null) {
                showError("Erreur", "Veuillez sélectionner les dates");
                return;
            }
            
            if (startDate.isAfter(endDate)) {
                showError("Erreur", "La date de début doit être avant la date de fin");
                return;
            }
            
            // Charger les statistiques
            PaymentService.PaymentStatistics stats = 
                paymentService.getPaymentStatistics(startDate, endDate);
            
            // Afficher les totaux (format compact K/M pour les cartes de stats)
            totalLabel.setText(formatCompactAmount(stats.total));
            cashLabel.setText(formatCompactAmount(stats.cash));
            transferLabel.setText(formatCompactAmount(stats.transfer));
            mobileLabel.setText(formatCompactAmount(stats.mobile));
            cardLabel.setText(formatCompactAmount(stats.card));
            
            // Mettre à jour les barres de progression
            if (stats.total > 0) {
                cashProgressBar.setProgress(stats.cash / stats.total);
                transferProgressBar.setProgress(stats.transfer / stats.total);
                mobileProgressBar.setProgress(stats.mobile / stats.total);
                cardProgressBar.setProgress(stats.card / stats.total);
                totalProgressBar.setProgress(1.0);
            }
            
            // Afficher les compteurs par statut
            List<Payment> allPayments = paymentDAO.findByDateRange(startDate, endDate);
            long validated = allPayments.stream().filter(p -> "VALIDE".equals(p.getStatus())).count();
            long pending = allPayments.stream().filter(p -> "EN_ATTENTE".equals(p.getStatus())).count();
            long cancelled = allPayments.stream().filter(p -> "ANNULE".equals(p.getStatus())).count();
            
            countLabel.setText("Total: " + allPayments.size() + " transactions");
            validatedLabel.setText("Validés: " + validated);
            pendingLabel.setText("En attente: " + pending);
            cancelledLabel.setText("Annulés: " + cancelled);
            
            // Générer le détail
            StringBuilder details = new StringBuilder();
            details.append("=== RAPPORT STATISTIQUE ===\n\n");
            details.append(String.format("Période: %s à %s\n", startDate, endDate));
            details.append(String.format("Total paiements: %.2f FCFA\n", stats.total));
            details.append(String.format("Nombre de transactions: %d\n\n", stats.count));
            
            details.append("=== PAR MÉTHODE ===\n");
            details.append(String.format("Espèces: %.2f FCFA (%.1f%%)\n", stats.cash, 
                (stats.total > 0 ? stats.cash/stats.total*100 : 0)));
            details.append(String.format("Virements: %.2f FCFA (%.1f%%)\n", stats.transfer,
                (stats.total > 0 ? stats.transfer/stats.total*100 : 0)));
            details.append(String.format("Paiement mobile: %.2f FCFA (%.1f%%)\n", stats.mobile,
                (stats.total > 0 ? stats.mobile/stats.total*100 : 0)));
            details.append(String.format("Cartes: %.2f FCFA (%.1f%%)\n", stats.card,
                (stats.total > 0 ? stats.card/stats.total*100 : 0)));
            
            details.append("\n=== PAR STATUT ===\n");
            details.append("Validés: " + validated + " (" + 
                (stats.count > 0 ? String.format("%.1f", validated*100.0/stats.count) : "0") + "%)\n");
            details.append("En attente: " + pending + " (" + 
                (stats.count > 0 ? String.format("%.1f", pending*100.0/stats.count) : "0") + "%)\n");
            details.append("Annulés: " + cancelled + " (" + 
                (stats.count > 0 ? String.format("%.1f", cancelled*100.0/stats.count) : "0") + "%)\n");
            
            detailsArea.setText(details.toString());
        } catch (SQLException e) {
            showError("Erreur BD", "Impossible de charger les statistiques");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExport() {
        try {
            String content = detailsArea.getText();
            if (content.isEmpty()) {
                showAlert("Export", "Aucune donnée à exporter");
                return;
            }
            
            // Copier dans le presse-papiers
            java.awt.datatransfer.Clipboard clipboard = 
                java.awt.Toolkit.getDefaultToolkit().getSystemClipboard();
            java.awt.datatransfer.StringSelection selection = 
                new java.awt.datatransfer.StringSelection(content);
            clipboard.setContents(selection, null);
            
            showInfo("Export", "Rapport copié dans le presse-papiers");
        } catch (Exception e) {
            showError("Erreur", "Erreur lors de l'export");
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
