package com.unipay.model;

/**
 * Statistiques de paiement pour une classe ou période
 */
public class PaymentStatistic {
    private String label; // Nom classe, méthode, etc
    private int totalStudents;
    private int paidStudents;
    private int unpaidStudents;
    private double totalDue;
    private double totalPaid;
    private double totalPending;
    private double paymentRate; // En pourcentage
    private double averagePayment;

    public PaymentStatistic(String label) {
        this.label = label;
    }

    public void calculatePaymentRate() {
        if (totalDue > 0) {
            this.paymentRate = (totalPaid / totalDue) * 100;
        }
    }

    public void calculateAveragePayment() {
        if (paidStudents > 0) {
            this.averagePayment = totalPaid / paidStudents;
        }
    }

    // Getters and Setters
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public int getTotalStudents() { return totalStudents; }
    public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

    public int getPaidStudents() { return paidStudents; }
    public void setPaidStudents(int paidStudents) { this.paidStudents = paidStudents; }

    public int getUnpaidStudents() { return unpaidStudents; }
    public void setUnpaidStudents(int unpaidStudents) { this.unpaidStudents = unpaidStudents; }

    public double getTotalDue() { return totalDue; }
    public void setTotalDue(double totalDue) { this.totalDue = totalDue; }

    public double getTotalPaid() { return totalPaid; }
    public void setTotalPaid(double totalPaid) { this.totalPaid = totalPaid; }

    public double getTotalPending() { return totalPending; }
    public void setTotalPending(double totalPending) { this.totalPending = totalPending; }

    public double getPaymentRate() { return paymentRate; }
    public void setPaymentRate(double paymentRate) { this.paymentRate = paymentRate; }

    public double getAveragePayment() { return averagePayment; }
    public void setAveragePayment(double averagePayment) { this.averagePayment = averagePayment; }

    @Override
    public String toString() {
        return String.format("%s: %.1f%% (%d/%d étudiants)", 
            label, paymentRate, paidStudents, totalStudents);
    }
}
