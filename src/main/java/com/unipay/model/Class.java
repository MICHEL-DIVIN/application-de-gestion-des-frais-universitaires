package com.unipay.model;

/**
 * Modèle représentant une classe
 */
public class Class {
    private int id;
    private String name;
    private String code;
    private String level; // L1, L2, L3, M1, M2
    private String department;
    private double annualFee;
    private int academicYearId;
    private boolean active;

    public Class() {
        this.active = true;
    }

    public Class(String name, String code, String level, String department, double annualFee) {
        this();
        this.name = name;
        this.code = code;
        this.level = level;
        this.department = department;
        this.annualFee = annualFee;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public double getAnnualFee() {
        return annualFee;
    }

    public void setAnnualFee(double annualFee) {
        this.annualFee = annualFee;
    }

    public int getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(int academicYearId) {
        this.academicYearId = academicYearId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return name != null ? name : (code != null ? code : ("Classe " + id));
    }
}
