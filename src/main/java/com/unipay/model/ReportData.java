package com.unipay.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Données de base pour un rapport
 */
public class ReportData {
    private String title;
    private String description;
    private LocalDate generatedDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reportType; // PAYMENT_BY_DATE, PAYMENT_BY_STUDENT, etc
    private int totalRecords;
    private double totalAmount;
    private List<Object> data = new ArrayList<>();

    public ReportData() {
        this.generatedDate = LocalDate.now();
        this.title = "Rapport";
        this.reportType = "GENERAL";
    }

    public ReportData(String title, String reportType) {
        this.title = title;
        this.reportType = reportType;
        this.generatedDate = LocalDate.now();
    }

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(LocalDate generatedDate) { this.generatedDate = generatedDate; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public int getTotalRecords() { return totalRecords; }
    public void setTotalRecords(int totalRecords) { this.totalRecords = totalRecords; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public List<Object> getData() { return data; }
    public void setData(List<Object> data) { this.data = data; }

    public void addRecord(Object record) {
        this.data.add(record);
    }
}
