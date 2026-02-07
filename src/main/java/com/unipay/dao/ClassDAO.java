package com.unipay.dao;

import com.unipay.model.Class;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClassDAO {
    private final DatabaseManager dbManager;

    public ClassDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public void create(Class clazz) throws SQLException {
        String sql = """
            INSERT INTO classes (name, code, level, department, annual_fee, academic_year_id, active)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, clazz.getName());
            pstmt.setString(2, clazz.getCode());
            pstmt.setString(3, clazz.getLevel());
            pstmt.setString(4, clazz.getDepartment());
            pstmt.setDouble(5, clazz.getAnnualFee());
            pstmt.setInt(6, clazz.getAcademicYearId() > 0 ? clazz.getAcademicYearId() : 1);
            pstmt.setInt(7, clazz.isActive() ? 1 : 0);
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    clazz.setId(rs.getInt(1));
                }
            }
            conn.commit();
        }
    }

    public void update(Class clazz) throws SQLException {
        String sql = """
            UPDATE classes SET name = ?, code = ?, level = ?, department = ?, 
                             annual_fee = ?, academic_year_id = ?, active = ?
            WHERE id = ?
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, clazz.getName());
            pstmt.setString(2, clazz.getCode());
            pstmt.setString(3, clazz.getLevel());
            pstmt.setString(4, clazz.getDepartment());
            pstmt.setDouble(5, clazz.getAnnualFee());
            pstmt.setInt(6, clazz.getAcademicYearId());
            pstmt.setInt(7, clazz.isActive() ? 1 : 0);
            pstmt.setInt(8, clazz.getId());
            
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    public Class findById(int id) throws SQLException {
        String sql = "SELECT * FROM classes WHERE id = ? AND active = 1";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToClass(rs);
                }
            }
        }
        return null;
    }

    public List<Class> findAll() throws SQLException {
        List<Class> classes = new ArrayList<>();
        String sql = "SELECT * FROM classes WHERE active = 1 ORDER BY level, name";
        Connection conn = dbManager.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                classes.add(mapResultSetToClass(rs));
            }
        }
        return classes;
    }

    public List<Class> findByDepartment(String department) throws SQLException {
        List<Class> classes = new ArrayList<>();
        String sql = "SELECT * FROM classes WHERE department = ? AND active = 1 ORDER BY level, name";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, department);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    classes.add(mapResultSetToClass(rs));
                }
            }
        }
        return classes;
    }

    public List<Class> findByLevel(String level) throws SQLException {
        List<Class> classes = new ArrayList<>();
        String sql = "SELECT * FROM classes WHERE level = ? AND active = 1 ORDER BY name";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, level);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    classes.add(mapResultSetToClass(rs));
                }
            }
        }
        return classes;
    }

    public int getStudentCount(int classId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM students WHERE class_id = ? AND active = 1";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, classId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        }
        return 0;
    }

    public void archive(int classId) throws SQLException {
        String sql = "UPDATE classes SET active = 0 WHERE id = ?";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, classId);
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    public Class findArchivedById(int id) throws SQLException {
        String sql = "SELECT * FROM classes WHERE id = ? AND active = 0";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToClass(rs);
                }
            }
        }
        return null;
    }

    public List<Class> findAllArchived() throws SQLException {
        List<Class> classes = new ArrayList<>();
        String sql = "SELECT * FROM classes WHERE active = 0 ORDER BY name";
        Connection conn = dbManager.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                classes.add(mapResultSetToClass(rs));
            }
        }
        return classes;
    }

    public void updateFee(int classId, double newFee) throws SQLException {
        String sql = "UPDATE classes SET annual_fee = ? WHERE id = ?";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newFee);
            pstmt.setInt(2, classId);
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    public List<Class> findByAcademicYear(int academicYearId) throws SQLException {
        List<Class> classes = new ArrayList<>();
        String sql = "SELECT * FROM classes WHERE academic_year_id = ? AND active = 1 ORDER BY level, name";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, academicYearId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    classes.add(mapResultSetToClass(rs));
                }
            }
        }
        return classes;
    }

    public double getTotalStudentBalance(int classId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(balance), 0) as total FROM students WHERE class_id = ? AND active = 1";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, classId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0.0;
    }

    public double getPaymentRate(int classId) throws SQLException {
        String sql = """
            SELECT 
                COALESCE(SUM(CASE WHEN balance <= 0 THEN 1 ELSE 0 END), 0) as paid_count,
                COALESCE(COUNT(*), 0) as total_count
            FROM students 
            WHERE class_id = ? AND active = 1
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, classId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    long paidCount = rs.getLong("paid_count");
                    long totalCount = rs.getLong("total_count");
                    
                    if (totalCount == 0) {
                        return 0.0;
                    }
                    return (paidCount * 100.0) / totalCount;
                }
            }
        }
        return 0.0;
    }

    public double getTotalExpectedAmount(int classId) throws SQLException {
        String sql = """
            SELECT (c.annual_fee * COUNT(s.id)) as expected
            FROM classes c
            LEFT JOIN students s ON s.class_id = c.id AND s.active = 1
            WHERE c.id = ?
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, classId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("expected");
                }
            }
        }
        return 0.0;
    }
    
    /**
     * ✅ CORRECTION: Calcule le total des paiements VALIDÉS sur une période donnée
     * Utilise les vraies colonnes de la table payments
     */
    public double getTotalPaymentsByPeriod(LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = """
            SELECT COALESCE(SUM(amount), 0.0) as total
            FROM payments
            WHERE payment_date BETWEEN ? AND ?
            AND status = 'VALIDE'
        """;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            // ✅ Utiliser toString() pour SQLite qui stocke les dates en TEXT
            pstmt.setString(1, startDate.toString());
            pstmt.setString(2, endDate.toString());
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
            
            return 0.0;
            
        } catch (SQLException e) {
            System.err.println("Erreur lors du calcul du total des paiements par période : " + e.getMessage());
            throw e;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException ignore) {}
            if (pstmt != null) try { pstmt.close(); } catch (SQLException ignore) {}
        }
    }

    public double getTotalCollectedAmount(int classId) throws SQLException {
        Class clazz = findById(classId);
        if (clazz == null || clazz.getAnnualFee() <= 0) {
            return 0.0;
        }
        
        String sql = """
            SELECT COALESCE(SUM(c.annual_fee - s.balance), 0) as collected
            FROM classes c
            JOIN students s ON s.class_id = c.id AND s.active = 1
            WHERE c.id = ? AND s.balance <= c.annual_fee
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, classId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("collected");
                }
            }
        }
        return 0.0;
    }

    public ClassStatistics getStatistics(int classId) throws SQLException {
        Class clazz = findById(classId);
        if (clazz == null) {
            return null;
        }
        
        int studentCount = getStudentCount(classId);
        double totalBalance = getTotalStudentBalance(classId);
        double paymentRate = getPaymentRate(classId);
        double totalExpected = getTotalExpectedAmount(classId);
        double totalCollected = getTotalCollectedAmount(classId);
        
        return new ClassStatistics(
            clazz.getId(),
            clazz.getName(),
            studentCount,
            totalExpected,
            totalCollected,
            totalBalance,
            paymentRate
        );
    }

    private Class mapResultSetToClass(ResultSet rs) throws SQLException {
        Class clazz = new Class();
        clazz.setId(rs.getInt("id"));
        clazz.setName(rs.getString("name"));
        clazz.setCode(rs.getString("code"));
        clazz.setLevel(rs.getString("level"));
        clazz.setDepartment(rs.getString("department"));
        clazz.setAnnualFee(rs.getDouble("annual_fee"));
        clazz.setAcademicYearId(rs.getInt("academic_year_id"));
        clazz.setActive(rs.getInt("active") == 1);
        return clazz;
    }

    public static class ClassStatistics {
        public int classId;
        public String className;
        public int studentCount;
        public double totalExpected;
        public double totalCollected;
        public double totalBalance;
        public double paymentRate;

        public ClassStatistics(int classId, String className, int studentCount,
                              double totalExpected, double totalCollected,
                              double totalBalance, double paymentRate) {
            this.classId = classId;
            this.className = className;
            this.studentCount = studentCount;
            this.totalExpected = totalExpected;
            this.totalCollected = totalCollected;
            this.totalBalance = totalBalance;
            this.paymentRate = paymentRate;
        }

        public int getClassId() {
            return classId;
        }

        public String getClassName() {
            return className;
        }

        public int getStudentCount() {
            return studentCount;
        }

        public double getTotalExpected() {
            return totalExpected;
        }

        public double getTotalCollected() {
            return totalCollected;
        }

        public double getTotalBalance() {
            return totalBalance;
        }

        public double getPaymentRate() {
            return paymentRate;
        }
    }
}