package com.unipay.dao;

import com.unipay.model.AcademicYear;
import com.unipay.model.PaymentPeriod;
import com.unipay.model.Holiday;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour gérer les années académiques avec toutes les opérations CRUD
 * et les opérations spécialisées (clôture, initialisation année suivante, etc.)
 */
public class AcademicYearDAO {
    private final DatabaseManager dbManager;

    public AcademicYearDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /**
     * Crée une nouvelle année académique
     */
    public void create(AcademicYear year) throws SQLException {
        String sql = """
            INSERT INTO academic_years (name, start_date, end_date, is_current, closure_date, total_fee_amount, status, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, year.getName());
            pstmt.setString(2, year.getStartDate().toString());
            pstmt.setString(3, year.getEndDate().toString());
            pstmt.setInt(4, year.isCurrent() ? 1 : 0);
            pstmt.setString(5, year.getClosureDate() != null ? year.getClosureDate().toString() : null);
            pstmt.setDouble(6, year.getTotalFeeAmount());
            pstmt.setString(7, year.getStatus());
            pstmt.setString(8, year.getCreatedAt().toString());
            pstmt.setString(9, year.getUpdatedAt().toString());
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    year.setId(rs.getInt(1));
                }
            }
            conn.commit();
        }
    }

    /**
     * Met à jour une période de paiement existante
     */
    public void updatePaymentPeriod(PaymentPeriod period) throws SQLException {
        String sql = """
            UPDATE payment_periods 
            SET name = ?, start_date = ?, end_date = ?, fee_amount = ?, due_date = ?, is_paid = ?
            WHERE id = ?
        """;

        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, period.getName());
            pstmt.setString(2, period.getStartDate().toString());
            pstmt.setString(3, period.getEndDate().toString());
            pstmt.setDouble(4, period.getFeeAmount());
            pstmt.setString(5, period.getDueDate().toString());
            pstmt.setInt(6, period.isPaid() ? 1 : 0);
            pstmt.setInt(7, period.getId());

            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /**
     * Supprime une période de paiement
     */
    public void deletePaymentPeriod(int periodId) throws SQLException {
        String sql = "DELETE FROM payment_periods WHERE id = ?";

        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, periodId);
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /**
     * Met à jour une année académique existante
     */
    public void update(AcademicYear year) throws SQLException {
        String sql = """
            UPDATE academic_years 
            SET name = ?, start_date = ?, end_date = ?, is_current = ?, closure_date = ?, 
                total_fee_amount = ?, status = ?, updated_at = ?
            WHERE id = ?
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, year.getName());
            pstmt.setString(2, year.getStartDate().toString());
            pstmt.setString(3, year.getEndDate().toString());
            pstmt.setInt(4, year.isCurrent() ? 1 : 0);
            pstmt.setString(5, year.getClosureDate() != null ? year.getClosureDate().toString() : null);
            pstmt.setDouble(6, year.getTotalFeeAmount());
            pstmt.setString(7, year.getStatus());
            pstmt.setString(8, LocalDate.now().toString());
            pstmt.setInt(9, year.getId());
            
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /**
     * Supprime une année académique
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM academic_years WHERE id = ?";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /**
     * Récupère une année académique par ID
     */
    public AcademicYear findById(int id) throws SQLException {
        String sql = "SELECT * FROM academic_years WHERE id = ?";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAcademicYear(rs);
                }
            }
        }
        return null;
    }

    /**
     * Récupère l'année académique actuelle
     */
    public AcademicYear findCurrent() throws SQLException {
        String sql = "SELECT * FROM academic_years WHERE is_current = 1 LIMIT 1";
        Connection conn = dbManager.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return mapResultSetToAcademicYear(rs);
            }
        }
        return null;
    }

    /**
     * Récupère toutes les années académiques triées par date
     */
    public List<AcademicYear> findAll() throws SQLException {
        List<AcademicYear> years = new ArrayList<>();
        String sql = "SELECT * FROM academic_years ORDER BY start_date DESC";
        Connection conn = dbManager.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                AcademicYear year = mapResultSetToAcademicYear(rs);
                // Charger les périodes et congés associés
                year.setPaymentPeriods(getPaymentPeriods(year.getId(), conn));
                year.setHolidays(getHolidays(year.getId(), conn));
                years.add(year);
            }
        }
        return years;
    }

    /**
     * Définit l'année académique courante en mettant à jour le flag is_current
     * et en retirant ce flag des autres années.
     */
    public void setCurrentYear(int yearId) throws SQLException {
        String clearSql = "UPDATE academic_years SET is_current = 0";
        String setSql = "UPDATE academic_years SET is_current = 1 WHERE id = ?";
        Connection conn = dbManager.getConnection();
        try (Statement stmt = conn.createStatement();
             PreparedStatement pstmt = conn.prepareStatement(setSql)) {
            stmt.executeUpdate(clearSql);
            pstmt.setInt(1, yearId);
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /**
     * Récupère les années académiques actives
     */
    public List<AcademicYear> findActive() throws SQLException {
        List<AcademicYear> years = new ArrayList<>();
        String sql = "SELECT * FROM academic_years WHERE status = 'ACTIVE' ORDER BY start_date DESC";
        Connection conn = dbManager.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                years.add(mapResultSetToAcademicYear(rs));
            }
        }
        return years;
    }

    /**
     * Clôt une année académique (définit le statut à CLOSED)
     */
    public void closeYear(int yearId) throws SQLException {
        String sql = """
            UPDATE academic_years 
            SET status = 'CLOSED', closure_date = ?, is_current = 0, updated_at = ?
            WHERE id = ?
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, LocalDate.now().toString());
            pstmt.setString(2, LocalDate.now().toString());
            pstmt.setInt(3, yearId);
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /**
     * Initialise une nouvelle année académique basée sur l'année précédente
     */
    public AcademicYear initializeNextYear(int previousYearId, String newYearName, LocalDate newStartDate, LocalDate newEndDate) throws SQLException {
        Connection conn = dbManager.getConnection();
        try {
            // Récupère l'année précédente
            AcademicYear previousYear = findById(previousYearId);
            if (previousYear == null) {
                throw new SQLException("Année académique précédente non trouvée");
            }

            // Crée la nouvelle année
            AcademicYear newYear = new AcademicYear(newYearName, newStartDate, newEndDate);
            newYear.setStatus("ACTIVE");
            newYear.setTotalFeeAmount(previousYear.getTotalFeeAmount());

            // Insère la nouvelle année
            String insertYearSql = """
                INSERT INTO academic_years (name, start_date, end_date, is_current, total_fee_amount, status, created_at, updated_at)
                VALUES (?, ?, ?, 1, ?, 'ACTIVE', ?, ?)
            """;
            try (PreparedStatement pstmt = conn.prepareStatement(insertYearSql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, newYear.getName());
                pstmt.setString(2, newYear.getStartDate().toString());
                pstmt.setString(3, newYear.getEndDate().toString());
                pstmt.setDouble(4, newYear.getTotalFeeAmount());
                pstmt.setString(5, LocalDate.now().toString());
                pstmt.setString(6, LocalDate.now().toString());
                pstmt.executeUpdate();
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        newYear.setId(rs.getInt(1));
                    }
                }
            }

            // Copie les périodes de paiement
            List<PaymentPeriod> previousPeriods = getPaymentPeriods(previousYearId, conn);
            for (PaymentPeriod period : previousPeriods) {
                PaymentPeriod newPeriod = new PaymentPeriod(
                    newYear.getId(), 
                    period.getName(),
                    period.getStartDate().plusYears(1),
                    period.getEndDate().plusYears(1),
                    period.getFeeAmount()
                );
                addPaymentPeriod(newPeriod);
            }

            // Copie les congés
            List<Holiday> previousHolidays = getHolidays(previousYearId, conn);
            for (Holiday holiday : previousHolidays) {
                Holiday newHoliday = new Holiday(
                    newYear.getId(),
                    holiday.getName(),
                    holiday.getStartDate().plusYears(1),
                    holiday.getEndDate().plusYears(1)
                );
                newHoliday.setDescription(holiday.getDescription());
                newHoliday.setMandatory(holiday.isMandatory());
                addHoliday(newHoliday);
            }

            // Met à jour l'ancienne année pour qu'elle ne soit plus courante
            if (previousYear.isCurrent()) {
                String updatePreviousSql = "UPDATE academic_years SET is_current = 0 WHERE id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(updatePreviousSql)) {
                    pstmt.setInt(1, previousYearId);
                    pstmt.executeUpdate();
                }
            }

            conn.commit();
            return newYear;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    /**
     * Récupère les périodes de paiement pour une année
     */
    public List<PaymentPeriod> getPaymentPeriods(int academicYearId, Connection conn) throws SQLException {
        List<PaymentPeriod> periods = new ArrayList<>();
        String sql = "SELECT * FROM payment_periods WHERE academic_year_id = ? ORDER BY start_date ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, academicYearId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    periods.add(mapResultSetToPaymentPeriod(rs));
                }
            }
        }
        return periods;
    }

    /**
     * Surcharge pratique : récupère les périodes de paiement en interne
     */
    public List<PaymentPeriod> getPaymentPeriods(int academicYearId) throws SQLException {
        Connection conn = dbManager.getConnection();
        return getPaymentPeriods(academicYearId, conn);
    }

    /**
     * Ajoute une période de paiement pour une année académémique
     */
    public void addPaymentPeriod(PaymentPeriod period) throws SQLException {
        String sql = """
            INSERT INTO payment_periods (academic_year_id, name, start_date, end_date, fee_amount, due_date, is_paid)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, period.getAcademicYearId());
            pstmt.setString(2, period.getName());
            pstmt.setString(3, period.getStartDate().toString());
            pstmt.setString(4, period.getEndDate().toString());
            pstmt.setDouble(5, period.getFeeAmount());
            pstmt.setString(6, period.getDueDate().toString());
            pstmt.setInt(7, period.isPaid() ? 1 : 0);

            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    period.setId(rs.getInt(1));
                }
            }
            conn.commit();
        }
    }

    /**
     * Récupère les congés pour une année académique (avec connexion existante)
     */
    public List<Holiday> getHolidays(int academicYearId, Connection conn) throws SQLException {
        List<Holiday> holidays = new ArrayList<>();
        String sql = "SELECT * FROM holidays WHERE academic_year_id = ? ORDER BY start_date ASC";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, academicYearId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    holidays.add(mapResultSetToHoliday(rs));
                }
            }
        }
        return holidays;
    }

    /**
     * Surcharge pratique : récupère les congés en interne
     */
    public List<Holiday> getHolidays(int academicYearId) throws SQLException {
        Connection conn = dbManager.getConnection();
        return getHolidays(academicYearId, conn);
    }

    /**
     * Ajoute un congé (méthode autonome)
     */
    public void addHoliday(Holiday holiday) throws SQLException {
        String sql = """
            INSERT INTO holidays (academic_year_id, name, start_date, end_date, description, is_mandatory)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, holiday.getAcademicYearId());
            pstmt.setString(2, holiday.getName());
            pstmt.setString(3, holiday.getStartDate().toString());
            pstmt.setString(4, holiday.getEndDate().toString());
            pstmt.setString(5, holiday.getDescription());
            pstmt.setInt(6, holiday.isMandatory() ? 1 : 0);

            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    holiday.setId(rs.getInt(1));
                }
            }
            conn.commit();
        }
    }

    /**
     * Met à jour un congé
     */
    public void updateHoliday(Holiday holiday) throws SQLException {
        String sql = """
            UPDATE holidays 
            SET name = ?, start_date = ?, end_date = ?, description = ?, is_mandatory = ?
            WHERE id = ?
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, holiday.getName());
            pstmt.setString(2, holiday.getStartDate().toString());
            pstmt.setString(3, holiday.getEndDate().toString());
            pstmt.setString(4, holiday.getDescription());
            pstmt.setInt(5, holiday.isMandatory() ? 1 : 0);
            pstmt.setInt(6, holiday.getId());
            
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /**
     * Supprime un congé
     */
    public void deleteHoliday(int holidayId) throws SQLException {
        String sql = "DELETE FROM holidays WHERE id = ?";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, holidayId);
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /**
     * Mappe un ResultSet vers AcademicYear
     */
    private AcademicYear mapResultSetToAcademicYear(ResultSet rs) throws SQLException {
        AcademicYear year = new AcademicYear();
        year.setId(rs.getInt("id"));
        year.setName(rs.getString("name"));
        year.setStartDate(LocalDate.parse(rs.getString("start_date")));
        year.setEndDate(LocalDate.parse(rs.getString("end_date")));
        year.setCurrent(rs.getInt("is_current") == 1);
        
        String closureDate = rs.getString("closure_date");
        if (closureDate != null) {
            year.setClosureDate(LocalDate.parse(closureDate));
        }
        
        year.setTotalFeeAmount(rs.getDouble("total_fee_amount"));
        year.setStatus(rs.getString("status"));
        year.setCreatedAt(LocalDate.parse(rs.getString("created_at")));
        year.setUpdatedAt(LocalDate.parse(rs.getString("updated_at")));
        return year;
    }

    /**
     * Mappe un ResultSet vers PaymentPeriod
     */
    private PaymentPeriod mapResultSetToPaymentPeriod(ResultSet rs) throws SQLException {
        PaymentPeriod period = new PaymentPeriod();
        period.setId(rs.getInt("id"));
        period.setAcademicYearId(rs.getInt("academic_year_id"));
        period.setName(rs.getString("name"));
        period.setStartDate(LocalDate.parse(rs.getString("start_date")));
        period.setEndDate(LocalDate.parse(rs.getString("end_date")));
        period.setFeeAmount(rs.getDouble("fee_amount"));
        period.setDueDate(LocalDate.parse(rs.getString("due_date")));
        period.setPaid(rs.getInt("is_paid") == 1);
        return period;
    }

    /**
     * Mappe un ResultSet vers Holiday
     */
    private Holiday mapResultSetToHoliday(ResultSet rs) throws SQLException {
        Holiday holiday = new Holiday();
        holiday.setId(rs.getInt("id"));
        holiday.setAcademicYearId(rs.getInt("academic_year_id"));
        holiday.setName(rs.getString("name"));
        holiday.setStartDate(LocalDate.parse(rs.getString("start_date")));
        holiday.setEndDate(LocalDate.parse(rs.getString("end_date")));
        holiday.setDescription(rs.getString("description"));
        holiday.setMandatory(rs.getInt("is_mandatory") == 1);
        return holiday;
    }
}
