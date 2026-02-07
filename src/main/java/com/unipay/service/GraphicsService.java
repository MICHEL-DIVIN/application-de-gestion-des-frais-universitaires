package com.unipay.service;

import com.unipay.dao.ReportDAO;
import com.unipay.model.ReportData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Service pour les graphiques et analyses avancées
 */
public class GraphicsService {
    private final ReportDAO reportDAO;

    public GraphicsService() {
        this.reportDAO = new ReportDAO();
    }

    /**
     * Génère les données pour le graphique de tendances
     */
    public ReportData generateTrendGraphicData(int months) throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Tendances des Paiements");
        report.setDescription("Évolution des paiements sur " + months + " mois");
        report.setGeneratedDate(LocalDate.now());
        report.setReportType("TREND_GRAPHICS");

        Map<String, Double> trends = reportDAO.getPaymentTrends(months);
        
        double totalAmount = 0;
        for (Map.Entry<String, Double> entry : trends.entrySet()) {
            Map<String, Object> data = new HashMap<>();
            data.put("month", entry.getKey());
            data.put("amount", entry.getValue());
            report.addRecord(data);
            totalAmount += entry.getValue();
        }
        
        report.setTotalRecords(trends.size());
        report.setTotalAmount(totalAmount);
        
        return report;
    }

    /**
     * Génère les données pour le graphique du taux de paiement
     */
    public ReportData generatePaymentRateTrendData(int months) throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Tendances du Taux de Paiement");
        report.setDescription("Évolution du taux de paiement sur " + months + " mois");
        report.setGeneratedDate(LocalDate.now());
        report.setReportType("PAYMENT_RATE_TREND");

        Map<String, Double> trends = reportDAO.getPaymentRateTrends(months);
        
        for (Map.Entry<String, Double> entry : trends.entrySet()) {
            Map<String, Object> data = new HashMap<>();
            data.put("month", entry.getKey());
            data.put("rate", entry.getValue());
            report.addRecord(data);
        }
        
        report.setTotalRecords(trends.size());
        
        return report;
    }

    /**
     * Compare deux périodes de paiement
     */
    public Map<String, Object> comparePeriods(LocalDate period1Start, LocalDate period1End,
                                              LocalDate period2Start, LocalDate period2End) throws SQLException {
        Map<String, Object> comparison = reportDAO.comparePeriods(period1Start, period1End, period2Start, period2End);
        
        // Ajouter des labels
        comparison.put("period1Label", period1Start + " à " + period1End);
        comparison.put("period2Label", period2Start + " à " + period2End);
        
        return comparison;
    }

    /**
     * Génère les prévisions de paiements
     */
    public ReportData generateForecast(int historicalMonths, int forecastMonths) throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Prévisions des Paiements");
        report.setDescription("Prévisions basées sur les " + historicalMonths + " derniers mois");
        report.setGeneratedDate(LocalDate.now());
        report.setReportType("FORECAST");

        Map<String, Double> forecasts = reportDAO.getForecast(historicalMonths, forecastMonths);
        
        double totalForecast = 0;
        for (Map.Entry<String, Double> entry : forecasts.entrySet()) {
            Map<String, Object> data = new HashMap<>();
            data.put("month", entry.getKey());
            data.put("forecast", entry.getValue());
            data.put("type", "FORECAST"); // Pour différencier des données réelles
            report.addRecord(data);
            totalForecast += entry.getValue();
        }
        
        report.setTotalRecords(forecasts.size());
        report.setTotalAmount(totalForecast);
        
        return report;
    }

    /**
     * Génère un rapport de comparaison entre deux périodes
     */
    public ReportData generateComparisonReport(LocalDate period1Start, LocalDate period1End,
                                              LocalDate period2Start, LocalDate period2End) throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Comparatif de Périodes");
        report.setDescription("Comparaison entre deux périodes");
        report.setGeneratedDate(LocalDate.now());
        report.setReportType("PERIOD_COMPARISON");

        Map<String, Object> comparison = comparePeriods(period1Start, period1End, period2Start, period2End);
        report.addRecord(comparison);
        report.setTotalRecords(1);
        
        return report;
    }

    /**
     * Récupère les statistiques de retard détaillées
     */
    public Map<String, Object> getOverdueAnalysis() throws SQLException {
        Map<String, Object> analysis = new HashMap<>();
        
        Map<String, Integer> stats = reportDAO.getOverdueStatistics();
        analysis.putAll(stats);
        
        // Calcul des pourcentages
        int total = stats.getOrDefault("veryOverdue", 0) + 
                   stats.getOrDefault("overdue", 0) + 
                   stats.getOrDefault("slightlyOverdue", 0);
        
        if (total > 0) {
            analysis.put("veryOverduePercent", (stats.getOrDefault("veryOverdue", 0) / (double) total) * 100);
            analysis.put("overduePercent", (stats.getOrDefault("overdue", 0) / (double) total) * 100);
            analysis.put("slightlyOverduePercent", (stats.getOrDefault("slightlyOverdue", 0) / (double) total) * 100);
        }
        
        analysis.put("totalOverdue", total);
        
        return analysis;
    }

    /**
     * Génère les données pour planification de rapports
     */
    public ReportData generateSchedulingData() throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Planification des Rapports");
        report.setDescription("Configuration de la planification automatique des rapports");
        report.setGeneratedDate(LocalDate.now());
        report.setReportType("SCHEDULING");

        // Configuration par défaut
        Map<String, Object> weekly = new HashMap<>();
        weekly.put("type", "WEEKLY");
        weekly.put("day", "Jeudi");
        weekly.put("time", "14:00");
        weekly.put("reports", "Paiements, Impayés, Taux");
        weekly.put("recipients", "direction@unipay.edu");
        weekly.put("enabled", true);
        report.addRecord(weekly);

        Map<String, Object> monthly = new HashMap<>();
        monthly.put("type", "MONTHLY");
        monthly.put("day", "Dernier jour du mois");
        monthly.put("time", "18:00");
        monthly.put("reports", "Tous les rapports");
        monthly.put("recipients", "admin@unipay.edu");
        monthly.put("enabled", true);
        report.addRecord(monthly);

        report.setTotalRecords(2);
        
        return report;
    }
}
