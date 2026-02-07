package com.unipay.model;

import java.time.LocalDate;

/**
 * Modèle représentant un étudiant
 */
public class Student {
    private int id;
    private String matricule;
    private String firstName;
    private String lastName;
    private String phone;
    private String email;
    private LocalDate dateOfBirth;
    private String address;
    private int classId;
    private int academicYearId;
    private double totalAmount; // Montant total des frais
    private double paidAmount; // Montant payé
    private double balance; // Solde restant
    private String status; // A_JOUR, EN_RETARD, IMPAYE
    private LocalDate enrollmentDate;
    private boolean active;

    public Student() {
        this.active = true;
        this.enrollmentDate = LocalDate.now();
        this.totalAmount = 0.0;
        this.paidAmount = 0.0;
        this.balance = 0.0;
        this.status = "IMPAYE";
    }

    public Student(String matricule, String firstName, String lastName, String phone, int classId) {
        this();
        this.matricule = matricule;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.classId = classId;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public int getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(int academicYearId) {
        this.academicYearId = academicYearId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
        updateBalance();
    }

    public double getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(double paidAmount) {
        this.paidAmount = paidAmount;
        updateBalance();
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    private void updateBalance() {
        this.balance = this.totalAmount - this.paidAmount;
        if (this.balance <= 0) {
            this.status = "A_JOUR";
        } else if (this.paidAmount > 0) {
            this.status = "EN_RETARD";
        } else {
            this.status = "IMPAYE";
        }
    }

    @Override
    public String toString() {
        String baseName = getFullName() != null ? getFullName() : "";
        if (matricule != null && !matricule.isEmpty()) {
            return matricule + " - " + baseName;
        }
        return baseName.isEmpty() ? ("Étudiant " + id) : baseName;
    }
}
