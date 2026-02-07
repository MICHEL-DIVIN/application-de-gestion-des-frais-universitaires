package com.unipay.service;

import com.unipay.dao.ReportDAO;
import com.unipay.model.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Service pour la génération et gestion des rapports
 */
public class ReportService {
    private final ReportDAO reportDAO;

    public ReportService() {
        this.reportDAO = new ReportDAO();
    }

    /**
     * Génère un rapport des paiements par date
     */
    public ReportData generatePaymentReportByDate(LocalDate startDate, LocalDate endDate) throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Rapport des Paiements par Date");
        report.setDescription("Détail de tous les paiements effectués");
        report.setGeneratedDate(LocalDate.now());
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setReportType("PAYMENT_BY_DATE");

        List<PaymentReportRecord> records = reportDAO.getPaymentsByDateRange(startDate, endDate);
        double totalAmount = 0;
        for (PaymentReportRecord record : records) {
            report.addRecord(record);
            totalAmount += record.getAmount();
        }
        report.setTotalRecords(records.size());
        report.setTotalAmount(totalAmount);

        return report;
    }

    /**
     * Génère un rapport des paiements par étudiant
     */
    public ReportData generatePaymentReportByStudent(int studentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Rapport des Paiements par Étudiant");
        report.setDescription("Historique des paiements d'un étudiant");
        report.setGeneratedDate(LocalDate.now());
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setReportType("PAYMENT_BY_STUDENT");

        List<PaymentReportRecord> records = reportDAO.getPaymentsByStudent(studentId, startDate, endDate);
        double totalAmount = 0;
        for (PaymentReportRecord record : records) {
            report.addRecord(record);
            totalAmount += record.getAmount();
        }
        report.setTotalRecords(records.size());
        report.setTotalAmount(totalAmount);

        return report;
    }

    /**
     * Génère un rapport des paiements par classe
     */
    public ReportData generatePaymentReportByClass(int classId, LocalDate startDate, LocalDate endDate) throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Rapport des Paiements par Classe");
        report.setDescription("Détail des paiements pour une classe");
        report.setGeneratedDate(LocalDate.now());
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setReportType("PAYMENT_BY_CLASS");

        List<PaymentReportRecord> records = reportDAO.getPaymentsByClass(classId, startDate, endDate);
        double totalAmount = 0;
        for (PaymentReportRecord record : records) {
            report.addRecord(record);
            totalAmount += record.getAmount();
        }
        report.setTotalRecords(records.size());
        report.setTotalAmount(totalAmount);

        return report;
    }

    /**
     * Génère un rapport des paiements par méthode
     */
    public ReportData generatePaymentReportByMethod(LocalDate startDate, LocalDate endDate) throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Rapport des Paiements par Méthode");
        report.setDescription("Analyse des paiements par méthode de paiement");
        report.setGeneratedDate(LocalDate.now());
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setReportType("PAYMENT_BY_METHOD");

        Map<String, Double> methodTotals = reportDAO.getPaymentsByMethod(startDate, endDate);
        double totalAmount = 0;
        for (Map.Entry<String, Double> entry : methodTotals.entrySet()) {
            PaymentStatistic stat = new PaymentStatistic(entry.getKey());
            stat.setTotalPaid(entry.getValue());
            report.addRecord(stat);
            totalAmount += entry.getValue();
        }
        report.setTotalRecords(methodTotals.size());
        report.setTotalAmount(totalAmount);

        return report;
    }

    /**
     * Génère un rapport des étudiants en retard
     */
    public ReportData generateOverdueStudentReport() throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Rapport des Étudiants en Retard");
        report.setDescription("Liste des étudiants ayant des impayés");
        report.setGeneratedDate(LocalDate.now());
        report.setReportType("OVERDUE_STUDENTS");

        List<StudentOverdueRecord> records = reportDAO.getStudentsOverdue();
        for (StudentOverdueRecord record : records) {
            report.addRecord(record);
        }
        report.setTotalRecords(records.size());

        return report;
    }

    /**
     * Génère un rapport du taux de paiement
     */
    public ReportData generatePaymentRateReport() throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Rapport du Taux de Paiement");
        report.setDescription("Taux de paiement par classe");
        report.setGeneratedDate(LocalDate.now());
        report.setReportType("PAYMENT_RATE");

        List<PaymentStatistic> stats = reportDAO.getPaymentStatisticsByClass();
        for (PaymentStatistic stat : stats) {
            report.addRecord(stat);
        }
        report.setTotalRecords(stats.size());

        return report;
    }

    /**
     * Génère un rapport des impayés
     */
    public ReportData generateUnpaidReport() throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Rapport des Impayés");
        report.setDescription("Liste des étudiants avec paiements incomplets");
        report.setGeneratedDate(LocalDate.now());
        report.setReportType("UNPAID");

        List<PaymentReportRecord> records = reportDAO.getUnpaidPayments();
        double totalAmount = 0;
        for (PaymentReportRecord record : records) {
            report.addRecord(record);
            totalAmount += record.getAmount();
        }
        report.setTotalRecords(records.size());
        report.setTotalAmount(totalAmount);

        return report;
    }

    /**
     * Génère un rapport par période (jour/semaine/mois)
     */
    public ReportData generatePaymentReportByPeriod(String period, LocalDate startDate, LocalDate endDate) throws SQLException {
        ReportData report = new ReportData();
        report.setTitle("Rapport des Paiements par " + getPeriodLabel(period));
        report.setDescription("Agrégation des paiements par " + getPeriodLabel(period).toLowerCase());
        report.setGeneratedDate(LocalDate.now());
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setReportType("PAYMENT_BY_PERIOD");

        Map<String, Double> periodTotals = reportDAO.getPaymentsByPeriod(period, startDate, endDate);
        double totalAmount = 0;
        for (Map.Entry<String, Double> entry : periodTotals.entrySet()) {
            PaymentStatistic stat = new PaymentStatistic(entry.getKey());
            stat.setTotalPaid(entry.getValue());
            report.addRecord(stat);
            totalAmount += entry.getValue();
        }
        report.setTotalRecords(periodTotals.size());
        report.setTotalAmount(totalAmount);

        return report;
    }

    /**
     * Récupère les statistiques globales
     */
    public Map<String, Object> getGlobalStatistics() throws SQLException {
        return reportDAO.getGlobalStatistics();
    }

    private String getPeriodLabel(String period) {
        return switch(period.toUpperCase()) {
            case "DAY" -> "Jour";
            case "WEEK" -> "Semaine";
            case "MONTH" -> "Mois";
            default -> "Jour";
        };
    }
}
