package com.unipay.controller;

import com.unipay.model.ReportData;
import com.unipay.service.GraphicsService;
import com.unipay.service.ReportSchedulingService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

/**
 * Contrôleur pour les fonctionnalités avancées de rapports
 */
public class AdvancedReportController {
    private final GraphicsService graphicsService = new GraphicsService();
    private final ReportSchedulingService schedulingService = new ReportSchedulingService();

    // Tab: Tendances
    @FXML
    private Spinner<Integer> trendMonthsSpinner;
    @FXML
    private LineChart<String, Number> trendLineChart;
    @FXML
    private CategoryAxis trendXAxis;
    @FXML
    private NumberAxis trendYAxis;

    // Tab: Taux Tendances
    @FXML
    private Spinner<Integer> rateMonthsSpinner;
    @FXML
    private AreaChart<String, Number> rateTrendChart;
    @FXML
    private CategoryAxis rateXAxis;
    @FXML
    private NumberAxis rateYAxis;

    // Tab: Comparaison
    @FXML
    private DatePicker period1StartDate;
    @FXML
    private DatePicker period1EndDate;
    @FXML
    private DatePicker period2StartDate;
    @FXML
    private DatePicker period2EndDate;
    @FXML
    private BarChart<String, Number> comparisonChart;
    @FXML
    private CategoryAxis comparisonXAxis;
    @FXML
    private NumberAxis comparisonYAxis;
    @FXML
    private TableView<Map<String, String>> comparisonTable;

    // Tab: Prévisions
    @FXML
    private Spinner<Integer> historicalMonthsSpinner;
    @FXML
    private Spinner<Integer> forecastMonthsSpinner;
    @FXML
    private LineChart<String, Number> forecastChart;
    @FXML
    private CategoryAxis forecastXAxis;
    @FXML
    private NumberAxis forecastYAxis;
    @FXML
    private TableView<Map<String, String>> forecastTable;

    // Tab: Analyse Retards
    @FXML
    private PieChart overdueChart;
    @FXML
    private TableView<Map<String, String>> overdueAnalysisTable;

    // Tab: Planification
    @FXML
    private ComboBox<String> scheduleReportCombo;
    @FXML
    private ComboBox<String> scheduleFrequencyCombo;
    @FXML
    private Spinner<Integer> scheduleHourSpinner;
    @FXML
    private Spinner<Integer> scheduleMinSpinner;
    @FXML
    private TextField scheduleRecipientsField;
    @FXML
    private TableView<Map<String, String>> scheduledReportsTable;

    @FXML
    public void initialize() {
        // Initialisation des valeurs des ComboBox de planification
        scheduleReportCombo.setItems(
            FXCollections.observableArrayList(
                "Paiements par Date",
                "Étudiants en Retard",
                "Taux de Paiement",
                "Impayés"
            )
        );

        scheduleFrequencyCombo.setItems(
            FXCollections.observableArrayList(
                "Quotidien",
                "Hebdomadaire",
                "Mensuel"
            )
        );
    }

    @FXML
    public void generateTrendChart() {
        try {
            showLoading("Génération du graphique de tendances...");
            int months = trendMonthsSpinner.getValue();
            ReportData report = graphicsService.generateTrendGraphicData(months);

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Paiements");

            for (Object obj : report.getData()) {
                if (obj instanceof Map) {
                    Map<String, Object> data = (Map<String, Object>) obj;
                    String month = (String) data.get("month");
                    Double amount = (Double) data.get("amount");
                    series.getData().add(new XYChart.Data<>(month, amount));
                }
            }

            trendLineChart.getData().clear();
            trendLineChart.getData().add(series);
            showInfo("Succès", "Graphique de tendances généré");
        } catch (SQLException e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void generateRateTrendChart() {
        try {
            showLoading("Génération du graphique du taux...");
            int months = rateMonthsSpinner.getValue();
            ReportData report = graphicsService.generatePaymentRateTrendData(months);

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Taux %");

            for (Object obj : report.getData()) {
                if (obj instanceof Map) {
                    Map<String, Object> data = (Map<String, Object>) obj;
                    String month = (String) data.get("month");
                    Double rate = (Double) data.get("rate");
                    series.getData().add(new XYChart.Data<>(month, rate));
                }
            }

            rateTrendChart.getData().clear();
            rateTrendChart.getData().add(series);
            showInfo("Succès", "Graphique du taux généré");
        } catch (SQLException e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void generateComparisonChart() {
        try {
            showLoading("Comparaison des périodes...");
            Map<String, Object> comparison = graphicsService.comparePeriods(
                period1StartDate.getValue(),
                period1EndDate.getValue(),
                period2StartDate.getValue(),
                period2EndDate.getValue()
            );

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Comparaison");

            int count1 = (Integer) comparison.getOrDefault("period1Count", 0);
            int count2 = (Integer) comparison.getOrDefault("period2Count", 0);
            double total1 = (Double) comparison.getOrDefault("period1Total", 0.0);
            double total2 = (Double) comparison.getOrDefault("period2Total", 0.0);

            series.getData().add(new XYChart.Data<>("Nombre", count1));
            series.getData().add(new XYChart.Data<>("Montant P1", total1));
            series.getData().add(new XYChart.Data<>("Montant P2", total2));

            comparisonChart.getData().clear();
            comparisonChart.getData().add(series);
            showInfo("Succès", "Comparaison générée");
        } catch (SQLException e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void generateForecast() {
        try {
            showLoading("Génération des prévisions...");
            int historicalMonths = historicalMonthsSpinner.getValue();
            int forecastMonths = forecastMonthsSpinner.getValue();
            ReportData report = graphicsService.generateForecast(historicalMonths, forecastMonths);

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Prévisions");

            for (Object obj : report.getData()) {
                if (obj instanceof Map) {
                    Map<String, Object> data = (Map<String, Object>) obj;
                    String month = (String) data.get("month");
                    Double forecast = (Double) data.get("forecast");
                    series.getData().add(new XYChart.Data<>(month, forecast));
                }
            }

            forecastChart.getData().clear();
            forecastChart.getData().add(series);
            showInfo("Succès", "Prévisions générées");
        } catch (SQLException e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void generateOverdueAnalysis() {
        try {
            showLoading("Analyse des retards...");
            Map<String, Object> analysis = graphicsService.getOverdueAnalysis();

            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            
            int veryOverdue = (Integer) analysis.getOrDefault("veryOverdue", 0);
            int overdue = (Integer) analysis.getOrDefault("overdue", 0);
            int slightlyOverdue = (Integer) analysis.getOrDefault("slightlyOverdue", 0);

            if (veryOverdue > 0) {
                pieData.add(new PieChart.Data("Très en retard (>30j)", veryOverdue));
            }
            if (overdue > 0) {
                pieData.add(new PieChart.Data("En retard (7-30j)", overdue));
            }
            if (slightlyOverdue > 0) {
                pieData.add(new PieChart.Data("Légèrement en retard (<7j)", slightlyOverdue));
            }

            overdueChart.setData(pieData);
            overdueChart.setLegendSide(Side.LEFT);
            showInfo("Succès", "Analyse complétée");
        } catch (SQLException e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void scheduleNewReport() {
        String report = scheduleReportCombo.getValue();
        String frequency = scheduleFrequencyCombo.getValue();
        String hour = String.valueOf(scheduleHourSpinner.getValue());
        String min = String.format("%02d", scheduleMinSpinner.getValue());
        String recipients = scheduleRecipientsField.getText();

        if (report == null || frequency == null || recipients.isEmpty()) {
            showError("Erreur", "Veuillez remplir tous les champs");
            return;
        }

        try {
            String frequencyCode = frequency.equals("Quotidien") ? "DAILY" : 
                                  frequency.equals("Hebdomadaire") ? "WEEKLY" : "MONTHLY";
            
            schedulingService.scheduleReport(report, frequencyCode, hour + ":" + min, recipients);
            showInfo("Succès", "Rapport planifié avec succès");
            scheduleRecipientsField.clear();
            refreshScheduledReports();
        } catch (Exception e) {
            showError("Erreur", e.getMessage());
        }
    }

    private void refreshScheduledReports() {
        List<Map<String, String>> tasks = schedulingService.getScheduledTasks();
        ObservableList<Map<String, String>> items = FXCollections.observableArrayList(tasks);
        scheduledReportsTable.setItems(items);
    }

    private void showLoading(String message) {
        Platform.runLater(() -> System.out.println(message));
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
