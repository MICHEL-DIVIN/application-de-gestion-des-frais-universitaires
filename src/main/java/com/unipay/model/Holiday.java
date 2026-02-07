package com.unipay.model;

import java.time.LocalDate;

/**
 * Modèle représentant une période de congé académique
 */
public class Holiday {
    private int id;
    private int academicYearId;
    private String name; // Ex: "Vacances d'été", "Noël", "Pâques"
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private boolean isMandatory; // Si c'est un congé obligatoire ou optionnel

    public Holiday() {
    }

    public Holiday(int academicYearId, String name, LocalDate startDate, LocalDate endDate) {
        this.academicYearId = academicYearId;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isMandatory = true;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isMandatory() {
        return isMandatory;
    }

    public void setMandatory(boolean mandatory) {
        isMandatory = mandatory;
    }

    public long getDurationDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
    }

    @Override
    public String toString() {
        return name + " (" + startDate + " to " + endDate + ")";
    }
}
