package com.unipay.model;

import java.time.LocalDate;

/**
 * Modèle représentant une période de paiement
 * Chaque année académique peut avoir plusieurs périodes de paiement
 */
public class PaymentPeriod {
    private int id;
    private int academicYearId;
    private String name; // Ex: "1er Trimestre", "Q1", "Semestre 1"
    private LocalDate startDate;
    private LocalDate endDate;
    private double feeAmount; // Montant à payer pour cette période
    private boolean isPaid; // Flag pour savoir si la période est payée
    private LocalDate dueDate; // Date limite de paiement

    public PaymentPeriod() {
    }

    public PaymentPeriod(int academicYearId, String name, LocalDate startDate, LocalDate endDate, double feeAmount) {
        this.academicYearId = academicYearId;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.feeAmount = feeAmount;
        this.isPaid = false;
        this.dueDate = endDate.plusWeeks(2); // 2 semaines après la fin de la période
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(int academicYearId) {
        this.academicYearId = academicYearId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public double getFeeAmount() {
        return feeAmount;
    }

    public void setFeeAmount(double feeAmount) {
        this.feeAmount = feeAmount;
    }

    public boolean isPaid() {
        return isPaid;
    }

    public void setPaid(boolean paid) {
        isPaid = paid;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    @Override
    public String toString() {
        return name + " (" + startDate + " to " + endDate + ") - " + feeAmount;
    }
}
