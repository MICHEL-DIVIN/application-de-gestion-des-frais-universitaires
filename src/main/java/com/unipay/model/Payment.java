package com.unipay.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modèle représentant un paiement
 */
public class Payment {
    private int id;
    private String receiptNumber;
    private int studentId;
    private double amount;
    private String paymentMethod; // ESPECES, VIREMENT, MOBILE_MONEY, CARTE
    private LocalDate paymentDate;
    private String status; // EN_ATTENTE, VALIDE, ANNULE
    private String period; // Mois / période scolaire payée (ex: "Janvier 2026" ou "Trimestre 1")
    private String validatedBy; // Username de l'utilisateur qui a validé
    private LocalDateTime validatedAt;
    private String notes;
    private LocalDateTime createdAt;

    public Payment() {
        this.status = "EN_ATTENTE";
        this.createdAt = LocalDateTime.now();
        this.paymentDate = LocalDate.now();
    }

    public Payment(int studentId, double amount, String paymentMethod) {
        this();
        this.studentId = studentId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getValidatedBy() {
        return validatedBy;
    }

    public void setValidatedBy(String validatedBy) {
        this.validatedBy = validatedBy;
    }

    public LocalDateTime getValidatedAt() {
        return validatedAt;
    }

    public void setValidatedAt(LocalDateTime validatedAt) {
        this.validatedAt = validatedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
