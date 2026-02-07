package com.unipay.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle représentant une année académique
 * Contient les informations d'une année académique et ses périodes associées
 */
public class AcademicYear {
    private int id;
    private String name; // Ex: "2024-2025"
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean isCurrent;
    private LocalDate closureDate; // Date de clôture de l'année
    private double totalFeeAmount; // Montant total des frais pour l'année
    private String status; // ACTIVE, CLOSED, ARCHIVED
    private List<PaymentPeriod> paymentPeriods = new ArrayList<>();
    private List<Holiday> holidays = new ArrayList<>();
    private LocalDate createdAt;
    private LocalDate updatedAt;

    public AcademicYear() {
        this.createdAt = LocalDate.now();
        this.updatedAt = LocalDate.now();
        this.status = "ACTIVE";
    }

    public AcademicYear(String name, LocalDate startDate, LocalDate endDate) {
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isCurrent = false;
        this.createdAt = LocalDate.now();
        this.updatedAt = LocalDate.now();
        this.status = "ACTIVE";
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public boolean isCurrent() {
        return isCurrent;
    }

    public void setCurrent(boolean current) {
        isCurrent = current;
    }

    public LocalDate getClosureDate() {
        return closureDate;
    }

    public void setClosureDate(LocalDate closureDate) {
        this.closureDate = closureDate;
    }

    public double getTotalFeeAmount() {
        return totalFeeAmount;
    }

    public void setTotalFeeAmount(double totalFeeAmount) {
        this.totalFeeAmount = totalFeeAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<PaymentPeriod> getPaymentPeriods() {
        return paymentPeriods;
    }

    public void setPaymentPeriods(List<PaymentPeriod> paymentPeriods) {
        this.paymentPeriods = paymentPeriods;
    }

    public void addPaymentPeriod(PaymentPeriod period) {
        this.paymentPeriods.add(period);
    }

    public List<Holiday> getHolidays() {
        return holidays;
    }

    public void setHolidays(List<Holiday> holidays) {
        this.holidays = holidays;
    }

    public void addHoliday(Holiday holiday) {
        this.holidays.add(holiday);
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDate updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Calcule la durée de l'année académique en jours
     */
    public long getDurationDays() {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    /**
     * Calcule le montant moyen par période de paiement
     */
    public double getAverageFeePerPeriod() {
        if (paymentPeriods.isEmpty()) {
            return totalFeeAmount;
        }
        return totalFeeAmount / paymentPeriods.size();
    }

    /**
     * Vérifie si l'année académique est en cours
     */
    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return !today.isBefore(startDate) && !today.isAfter(endDate) && "ACTIVE".equals(status);
    }

    /**
     * Vérifie si l'année académique est fermée
     */
    public boolean isClosed() {
        return "CLOSED".equals(status) || "ARCHIVED".equals(status);
    }

    @Override
    public String toString() {
        return name + " (" + startDate + " to " + endDate + ") - Status: " + status;
    }
}
