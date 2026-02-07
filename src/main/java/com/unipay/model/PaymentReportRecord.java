package com.unipay.model;

import java.time.LocalDate;

/**
 * Représente un enregistrement de rapport de paiement
 */
public class PaymentReportRecord {
    private int paymentId;
    private int studentId;
    private String studentName;
    private String className;
    private LocalDate paymentDate;
    private double amount;
    private String paymentMethod;
    private String receiptNumber;
    private String status; // PAID, PENDING, OVERDUE

    public PaymentReportRecord() {}

    public PaymentReportRecord(int paymentId, int studentId, String studentName, String className,
                             LocalDate paymentDate, double amount, String paymentMethod, String receiptNumber) {
        this.paymentId = paymentId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.className = className;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.receiptNumber = receiptNumber;
        this.status = "PAID";
    }

    // Getters and Setters
    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("%s | %s | %.2f | %s", studentName, className, amount, paymentDate);
    }
}
