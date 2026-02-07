package com.unipay.model;

import java.time.LocalDate;

/**
 * Représente un enregistrement de rapport d'étudiant en retard
 */
public class StudentOverdueRecord {
    private int studentId;
    private String studentName;
    private String className;
    private double dueAmount;
    private double paidAmount;
    private double pendingAmount;
    private LocalDate lastPaymentDate;
    private LocalDate dueDate;
    private long daysOverdue;
    private double paymentRate; // Pourcentage payé

    public StudentOverdueRecord() {}

    public StudentOverdueRecord(int studentId, String studentName, String className,
                               double dueAmount, double paidAmount) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.className = className;
        this.dueAmount = dueAmount;
        this.paidAmount = paidAmount;
        this.pendingAmount = dueAmount - paidAmount;
        this.paymentRate = (paidAmount / dueAmount) * 100;
    }

    // Getters and Setters
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public double getDueAmount() { return dueAmount; }
    public void setDueAmount(double dueAmount) { this.dueAmount = dueAmount; }

    public double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(double paidAmount) { this.paidAmount = paidAmount; }

    public double getPendingAmount() { return pendingAmount; }
    public void setPendingAmount(double pendingAmount) { this.pendingAmount = pendingAmount; }

    public LocalDate getLastPaymentDate() { return lastPaymentDate; }
    public void setLastPaymentDate(LocalDate lastPaymentDate) { this.lastPaymentDate = lastPaymentDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public long getDaysOverdue() { return daysOverdue; }
    public void setDaysOverdue(long daysOverdue) { this.daysOverdue = daysOverdue; }

    public double getPaymentRate() { return paymentRate; }
    public void setPaymentRate(double paymentRate) { this.paymentRate = paymentRate; }

    public String getStatusColor() {
        if (daysOverdue > 30) return "#FF5252"; // Rouge - Très en retard
        if (daysOverdue > 7) return "#FF9800";  // Orange - En retard
        return "#FFC107";                       // Jaune - Légèrement en retard
    }

    @Override
    public String toString() {
        return String.format("%s | %s | Retard: %d jours | Solde: %.2f", 
            studentName, className, daysOverdue, pendingAmount);
    }
}
