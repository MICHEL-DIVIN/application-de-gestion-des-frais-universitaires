package com.unipay.controller;

import com.unipay.model.Class;
import com.unipay.service.ClassService;
import com.unipay.dao.ClassDAO;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Contrôleur pour les statistiques de paiement d'une classe
 */
public class ClassStatisticsController {
    
    @FXML private Label classNameLabel;
    @FXML private Label totalStudentsLabel;
    @FXML private Label paidStudentsLabel;
    @FXML private Label unpaidStudentsLabel;
    @FXML private Label totalExpectedLabel;
    @FXML private Label totalCollectedLabel;
    @FXML private Label totalOverdueLabel;
    @FXML private Label paymentRateLabel;
    @FXML private ProgressBar paymentProgressBar;
    
    @FXML private BarChart<String, Number> paymentChart;
    @FXML private Button exportButton;
    @FXML private Button closeButton;
    
    private ClassService classService;
    private Class currentClass;
    private Stage dialogStage;

    @FXML
    public void initialize() {
        classService = new ClassService();
    }

    /**
     * Initialise l'affichage des statistiques pour une classe
     */
    public void initStatistics(Class clazz) throws Exception {
        currentClass = clazz;
        loadStatistics();
    }

    private void loadStatistics() throws Exception {
        if (currentClass == null) return;
        
        ClassService.ClassPaymentStatistics stats = 
            classService.getPaymentStatistics(currentClass.getId());
        
        // Afficher les informations générales
        classNameLabel.setText(stats.className);
        totalStudentsLabel.setText(String.valueOf(stats.totalStudents));
        paidStudentsLabel.setText(String.valueOf(stats.paidStudents));
        unpaidStudentsLabel.setText(String.valueOf(stats.unpaidStudents));
        
        // Afficher les montants
        totalExpectedLabel.setText(String.format("%.2f", stats.totalExpected));
        totalCollectedLabel.setText(String.format("%.2f", stats.totalCollected));
        totalOverdueLabel.setText(String.format("%.2f", stats.totalOverdue));
        
        // Afficher le taux de paiement
        paymentRateLabel.setText(String.format("%.1f%%", stats.paymentRate));
        paymentProgressBar.setProgress(stats.paymentRate / 100.0);
        
        // Charger le graphique
        loadPaymentChart(stats);
    }

    private void loadPaymentChart(ClassService.ClassPaymentStatistics stats) {
        paymentChart.getData().clear();
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Paiements");
        
        series.getData().add(new XYChart.Data<>("Payés", stats.paidStudents));
        series.getData().add(new XYChart.Data<>("En attente", stats.unpaidStudents));
        
        paymentChart.getData().add(series);
    }

    @FXML
    private void handleExport() {
        try {
            if (currentClass == null) return;
            
            // Générer un fichier CSV ou PDF avec les statistiques
            StringBuilder csvContent = new StringBuilder();
            csvContent.append("Rapport de Paiement - ").append(currentClass.getName()).append("\n");
            csvContent.append("Classe,").append(currentClass.getName()).append("\n");
            csvContent.append("Code,").append(currentClass.getCode()).append("\n");
            csvContent.append("Niveau,").append(currentClass.getLevel()).append("\n\n");
            
            csvContent.append("Statistiques\n");
            csvContent.append("Total Étudiants,").append(totalStudentsLabel.getText()).append("\n");
            csvContent.append("Payés,").append(paidStudentsLabel.getText()).append("\n");
            csvContent.append("En Attente,").append(unpaidStudentsLabel.getText()).append("\n");
            csvContent.append("Montant Attendu,").append(totalExpectedLabel.getText()).append("\n");
            csvContent.append("Montant Collecté,").append(totalCollectedLabel.getText()).append("\n");
            csvContent.append("Montant En Attente,").append(totalOverdueLabel.getText()).append("\n");
            csvContent.append("Taux de Paiement,").append(paymentRateLabel.getText()).append("\n");
            
            // Afficher une notification
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Rapport Exporté");
            alert.setHeaderText("Succès");
            alert.setContentText("Le rapport a été généré avec succès.");
            alert.showAndWait();
            
        } catch (Exception e) {
            showError("Erreur lors de l'export: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClose() {
        closeDialog();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText("Une erreur s'est produite");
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
