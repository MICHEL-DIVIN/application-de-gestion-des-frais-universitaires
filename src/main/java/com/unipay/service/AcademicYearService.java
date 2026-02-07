package com.unipay.service;

import com.unipay.dao.AcademicYearDAO;
import com.unipay.model.AcademicYear;
import com.unipay.model.PaymentPeriod;
import com.unipay.model.Holiday;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service métier pour la gestion des années académiques
 * Contient la logique métier et la validation
 */
public class AcademicYearService {
    private final AcademicYearDAO yearDAO;

    public AcademicYearService() {
        this.yearDAO = new AcademicYearDAO();
    }

    /**
     * Crée une nouvelle année académique avec validation
     */
    public AcademicYear createAcademicYear(String name, LocalDate startDate, LocalDate endDate, double totalFeeAmount) throws SQLException, IllegalArgumentException {
        // Validation
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'année académique ne peut pas être vide");
        }
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }
        if (totalFeeAmount < 0) {
            throw new IllegalArgumentException("Le montant total ne peut pas être négatif");
        }

        AcademicYear year = new AcademicYear(name, startDate, endDate);
        year.setTotalFeeAmount(totalFeeAmount);
        year.setStatus("ACTIVE");

        yearDAO.create(year);
        return year;
    }

    /**
     * Met à jour une année académique existante
     */
    public void updateAcademicYear(AcademicYear year) throws SQLException, IllegalArgumentException {
        if (year.getId() <= 0) {
            throw new IllegalArgumentException("ID d'année académique invalide");
        }
        
        // Validation
        if (year.getName() == null || year.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'année académique ne peut pas être vide");
        }
        if (year.getStartDate().isAfter(year.getEndDate())) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }

        year.setUpdatedAt(LocalDate.now());
        yearDAO.update(year);
    }

    /**
     * Supprime une année académique (avec vérifications)
     */
    public void deleteAcademicYear(int yearId) throws SQLException, IllegalStateException {
        AcademicYear year = yearDAO.findById(yearId);
        if (year == null) {
            throw new SQLException("Année académique non trouvée");
        }

        // Ne pas supprimer si c'est l'année courante
        if (year.isCurrent()) {
            throw new IllegalStateException("Impossible de supprimer l'année académique courante");
        }

        yearDAO.delete(yearId);
    }

    /**
     * Récupère une année académique par ID
     */
    public AcademicYear getAcademicYear(int id) throws SQLException {
        return yearDAO.findById(id);
    }

    /**
     * Récupère l'année académique courante
     */
    public AcademicYear getCurrentAcademicYear() throws SQLException {
        return yearDAO.findCurrent();
    }

    /**
     * Définit l'année académique courante (met à jour le flag is_current dans la base)
     */
    public void setCurrentAcademicYear(int yearId) throws SQLException {
        yearDAO.setCurrentYear(yearId);
    }

    /**
     * Récupère toutes les années académiques
     */
    public List<AcademicYear> getAllAcademicYears() throws SQLException {
        return yearDAO.findAll();
    }

    /**
     * Récupère les années académiques actives
     */
    public List<AcademicYear> getActiveAcademicYears() throws SQLException {
        return yearDAO.findActive();
    }

    /**
     * Clôt une année académique
     * - Marque le statut comme CLOSED
     * - Sauvegarde la date de clôture
     * - Retire le flag "is_current"
     */
    public void closeAcademicYear(int yearId) throws SQLException, IllegalStateException {
        AcademicYear year = yearDAO.findById(yearId);
        if (year == null) {
            throw new SQLException("Année académique non trouvée");
        }

        if ("CLOSED".equals(year.getStatus()) || "ARCHIVED".equals(year.getStatus())) {
            throw new IllegalStateException("Impossible de clôturer une année déjà fermée");
        }

        yearDAO.closeYear(yearId);
    }

    /**
     * Initialise une nouvelle année académique basée sur l'année précédente
     * - Copie les périodes de paiement
     * - Copie les congés
     * - Définit comme année courante
     * - Ferme l'année précédente
     */
    public AcademicYear initializeNextAcademicYear(int previousYearId, String newYearName, LocalDate newStartDate, LocalDate newEndDate) throws SQLException, IllegalArgumentException {
        if (newStartDate.isAfter(newEndDate)) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }

        AcademicYear previousYear = yearDAO.findById(previousYearId);
        if (previousYear == null) {
            throw new SQLException("Année académique précédente non trouvée");
        }

        // Initialise la nouvelle année
        AcademicYear newYear = yearDAO.initializeNextYear(previousYearId, newYearName, newStartDate, newEndDate);

        // Clôt l'année précédente
        if (!previousYear.isClosed()) {
            yearDAO.closeYear(previousYearId);
        }

        return newYear;
    }

    /**
     * Ajoute une période de paiement
     */
    public void addPaymentPeriod(int yearId, String name, LocalDate startDate, LocalDate endDate, double feeAmount) throws SQLException, IllegalArgumentException {
        AcademicYear year = yearDAO.findById(yearId);
        if (year == null) {
            throw new SQLException("Année académique non trouvée");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la période ne peut pas être vide");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }
        if (feeAmount < 0) {
            throw new IllegalArgumentException("Le montant de frais ne peut pas être négatif");
        }

        PaymentPeriod period = new PaymentPeriod(yearId, name, startDate, endDate, feeAmount);
        yearDAO.addPaymentPeriod(period);
    }

    /**
     * Met à jour une période de paiement
     */
    public void updatePaymentPeriod(PaymentPeriod period) throws SQLException, IllegalArgumentException {
        if (period.getId() <= 0) {
            throw new IllegalArgumentException("ID de période invalide");
        }

        yearDAO.updatePaymentPeriod(period);
    }

    /**
     * Supprime une période de paiement
     */
    public void deletePaymentPeriod(int periodId) throws SQLException {
        yearDAO.deletePaymentPeriod(periodId);
    }

    /**
     * Récupère les périodes de paiement d'une année
     */
    public List<PaymentPeriod> getPaymentPeriods(int yearId) throws SQLException {
        return yearDAO.getPaymentPeriods(yearId);
    }

    /**
     * Ajoute un congé
     */
    public void addHoliday(int yearId, String name, LocalDate startDate, LocalDate endDate, String description, boolean isMandatory) throws SQLException, IllegalArgumentException {
        AcademicYear year = yearDAO.findById(yearId);
        if (year == null) {
            throw new SQLException("Année académique non trouvée");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du congé ne peut pas être vide");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }

        Holiday holiday = new Holiday(yearId, name, startDate, endDate);
        holiday.setDescription(description);
        holiday.setMandatory(isMandatory);
        yearDAO.addHoliday(holiday);
    }

    /**
     * Met à jour un congé
     */
    public void updateHoliday(Holiday holiday) throws SQLException, IllegalArgumentException {
        if (holiday.getId() <= 0) {
            throw new IllegalArgumentException("ID de congé invalide");
        }

        yearDAO.updateHoliday(holiday);
    }

    /**
     * Supprime un congé
     */
    public void deleteHoliday(int holidayId) throws SQLException {
        yearDAO.deleteHoliday(holidayId);
    }

    /**
     * Récupère les congés d'une année
     */
    public List<Holiday> getHolidays(int yearId) throws SQLException {
        return yearDAO.getHolidays(yearId);
    }

    /**
     * Calcule les statistiques pour une année
     */
    public AcademicYearStatistics getStatistics(int yearId) throws SQLException {
        AcademicYear year = yearDAO.findById(yearId);
        if (year == null) {
            throw new SQLException("Année académique non trouvée");
        }

        List<PaymentPeriod> periods = yearDAO.getPaymentPeriods(yearId);
        List<Holiday> holidays = yearDAO.getHolidays(yearId);

        double totalFees = periods.stream().mapToDouble(PaymentPeriod::getFeeAmount).sum();
        long totalHolidayDays = holidays.stream().mapToLong(Holiday::getDurationDays).sum();
        long academicDays = year.getDurationDays();

        return new AcademicYearStatistics(
            year.getId(),
            year.getName(),
            periods.size(),
            totalFees,
            holidays.size(),
            totalHolidayDays,
            academicDays - totalHolidayDays
        );
    }

    /**
     * Classe utilitaire pour les statistiques d'une année académique
     */
    public static class AcademicYearStatistics {
        private final int yearId;
        private final String yearName;
        private final int periodCount;
        private final double totalFees;
        private final int holidayCount;
        private final long totalHolidayDays;
        private final long workingDays;

        public AcademicYearStatistics(int yearId, String yearName, int periodCount, double totalFees,
                                     int holidayCount, long totalHolidayDays, long workingDays) {
            this.yearId = yearId;
            this.yearName = yearName;
            this.periodCount = periodCount;
            this.totalFees = totalFees;
            this.holidayCount = holidayCount;
            this.totalHolidayDays = totalHolidayDays;
            this.workingDays = workingDays;
        }

        public int getYearId() { return yearId; }
        public String getYearName() { return yearName; }
        public int getPeriodCount() { return periodCount; }
        public double getTotalFees() { return totalFees; }
        public int getHolidayCount() { return holidayCount; }
        public long getTotalHolidayDays() { return totalHolidayDays; }
        public long getWorkingDays() { return workingDays; }
        
        public double getAverageFeePerPeriod() {
            return periodCount > 0 ? totalFees / periodCount : totalFees;
        }
    }
}
