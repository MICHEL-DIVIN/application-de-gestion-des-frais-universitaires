package com.unipay.dao;

import com.unipay.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO pour générer et récupérer les données de rapports
 */
public class ReportDAO {
    private final DatabaseManager dbManager;

    public ReportDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /**
     * Récupère tous les paiements entre deux dates
     */
    public List<PaymentReportRecord> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<PaymentReportRecord> records = new ArrayList<>();
        String sql = """
            SELECT p.id, p.student_id,
                   (s.first_name || ' ' || s.last_name) AS student_name,
                   c.name AS class_name,
                   p.payment_date, p.amount, p.payment_method, p.receipt_number
            FROM payments p
            JOIN students s ON p.student_id = s.id
            JOIN classes c ON s.class_id = c.id
            WHERE p.payment_date >= ? AND p.payment_date <= ?
            ORDER BY p.payment_date DESC
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, startDate.toString());
            pstmt.setString(2, endDate.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    PaymentReportRecord record = new PaymentReportRecord();
                    record.setPaymentId(rs.getInt("id"));
                    record.setStudentId(rs.getInt("student_id"));
                    record.setStudentName(rs.getString("student_name"));
                    record.setClassName(rs.getString("class_name"));
                    record.setPaymentDate(LocalDate.parse(rs.getString("payment_date")));
                    record.setAmount(rs.getDouble("amount"));
                    record.setPaymentMethod(rs.getString("payment_method"));
                    record.setReceiptNumber(rs.getString("receipt_number"));
                    records.add(record);
                }
            }
        }
        return records;
    }

    /**
     * Récupère les paiements d'un étudiant
     */
    public List<PaymentReportRecord> getPaymentsByStudent(int studentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        List<PaymentReportRecord> records = new ArrayList<>();
        String sql = """
            SELECT p.id, p.student_id,
                   (s.first_name || ' ' || s.last_name) AS student_name,
                   c.name AS class_name,
                   p.payment_date, p.amount, p.payment_method, p.receipt_number
            FROM payments p
            JOIN students s ON p.student_id = s.id
            JOIN classes c ON s.class_id = c.id
            WHERE p.student_id = ? AND p.payment_date >= ? AND p.payment_date <= ?
            ORDER BY p.payment_date DESC
        """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setString(2, startDate.toString());
            pstmt.setString(3, endDate.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    PaymentReportRecord record = new PaymentReportRecord();
                    record.setPaymentId(rs.getInt("id"));
                    record.setStudentId(rs.getInt("student_id"));
                    record.setStudentName(rs.getString("student_name"));
                    record.setClassName(rs.getString("class_name"));
                    record.setPaymentDate(LocalDate.parse(rs.getString("payment_date")));
                    record.setAmount(rs.getDouble("amount"));
                    record.setPaymentMethod(rs.getString("payment_method"));
                    record.setReceiptNumber(rs.getString("receipt_number"));
                    records.add(record);
                }
            }
        }
        return records;
    }

    /**
     * Récupère les paiements par classe
     */
    public List<PaymentReportRecord> getPaymentsByClass(int classId, LocalDate startDate, LocalDate endDate) throws SQLException {
        List<PaymentReportRecord> records = new ArrayList<>();
        String sql = """
            SELECT p.id, p.student_id,
                   (s.first_name || ' ' || s.last_name) AS student_name,
                   c.name AS class_name,
                   p.payment_date, p.amount, p.payment_method, p.receipt_number
            FROM payments p
            JOIN students s ON p.student_id = s.id
            JOIN classes c ON s.class_id = c.id
            WHERE s.class_id = ? AND p.payment_date >= ? AND p.payment_date <= ?
            ORDER BY p.payment_date DESC
        """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, classId);
            pstmt.setString(2, startDate.toString());
            pstmt.setString(3, endDate.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    PaymentReportRecord record = new PaymentReportRecord();
                    record.setPaymentId(rs.getInt("id"));
                    record.setStudentId(rs.getInt("student_id"));
                    record.setStudentName(rs.getString("student_name"));
                    record.setClassName(rs.getString("class_name"));
                    record.setPaymentDate(LocalDate.parse(rs.getString("payment_date")));
                    record.setAmount(rs.getDouble("amount"));
                    record.setPaymentMethod(rs.getString("payment_method"));
                    record.setReceiptNumber(rs.getString("receipt_number"));
                    records.add(record);
                }
            }
        }
        return records;
    }

    /**
     * Récupère les paiements par méthode de paiement
     */
    public Map<String, Double> getPaymentsByMethod(LocalDate startDate, LocalDate endDate) throws SQLException {
        Map<String, Double> methodTotals = new HashMap<>();
        String sql = """
            SELECT payment_method, SUM(amount) as total
            FROM payments
            WHERE payment_date >= ? AND payment_date <= ?
            GROUP BY payment_method
        """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, startDate.toString());
            pstmt.setString(2, endDate.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    methodTotals.put(rs.getString("payment_method"), rs.getDouble("total"));
                }
            }
        }
        return methodTotals;
    }

    /**
     * Récupère les étudiants en retard
     */
    public List<StudentOverdueRecord> getStudentsOverdue() throws SQLException {
        List<StudentOverdueRecord> records = new ArrayList<>();
        String sql = """
            SELECT s.id,
                   (s.first_name || ' ' || s.last_name) AS student_name,
                   c.name AS class_name,
                   SUM(CASE WHEN p.id IS NOT NULL THEN p.amount ELSE 0 END) AS paid_amount,
                   COALESCE(c.annual_fee, 0) AS due_amount
            FROM students s
            JOIN classes c ON s.class_id = c.id
            LEFT JOIN payments p ON s.id = p.student_id
            GROUP BY s.id, s.first_name, s.last_name, c.name, c.annual_fee
            HAVING paid_amount < due_amount OR paid_amount IS NULL
        """;
        Connection conn = dbManager.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                StudentOverdueRecord record = new StudentOverdueRecord();
                record.setStudentId(rs.getInt("id"));
                record.setStudentName(rs.getString("student_name"));
                record.setClassName(rs.getString("class_name"));
                record.setDueAmount(rs.getDouble("due_amount"));
                record.setPaidAmount(rs.getDouble("paid_amount"));
                record.setPendingAmount(rs.getDouble("due_amount") - rs.getDouble("paid_amount"));
                record.setPaymentRate((rs.getDouble("paid_amount") / rs.getDouble("due_amount")) * 100);
                records.add(record);
            }
        }
        return records;
    }

    /**
     * Récupère les statistiques de paiement par classe
     */
    public List<PaymentStatistic> getPaymentStatisticsByClass() throws SQLException {
        List<PaymentStatistic> stats = new ArrayList<>();
        String sql = """
            SELECT c.name,
                   COUNT(DISTINCT s.id) AS total_students,
                   COUNT(DISTINCT CASE WHEN p.id IS NOT NULL THEN s.id END) AS paid_students,
                   SUM(CASE WHEN p.id IS NOT NULL THEN p.amount ELSE 0 END) AS total_paid,
                   COALESCE(c.annual_fee * COUNT(DISTINCT s.id), 0) AS total_due
            FROM classes c
            LEFT JOIN students s ON c.id = s.class_id
            LEFT JOIN payments p ON s.id = p.student_id
            GROUP BY c.id, c.name, c.annual_fee
        """;
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                PaymentStatistic stat = new PaymentStatistic(rs.getString("name"));
                int totalStudents = rs.getInt("total_students");
                int paidStudents = rs.getInt("paid_students");
                double totalDue = rs.getDouble("total_due");
                double totalPaid = rs.getDouble("total_paid");

                stat.setTotalStudents(totalStudents);
                stat.setPaidStudents(paidStudents);
                stat.setUnpaidStudents(totalStudents - paidStudents);
                stat.setTotalDue(totalDue);
                stat.setTotalPaid(totalPaid);
                stat.setTotalPending(totalDue - totalPaid);
                stat.calculatePaymentRate();
                stat.calculateAveragePayment();
                stats.add(stat);
            }
        }
        return stats;
    }

    /**
     * Récupère les impayés
     */
    public List<PaymentReportRecord> getUnpaidPayments() throws SQLException {
        List<PaymentReportRecord> records = new ArrayList<>();
        String sql = """
            SELECT s.id AS student_id,
                   (s.first_name || ' ' || s.last_name) AS student_name,
                   c.name AS class_name,
                   COALESCE(c.annual_fee, 0) AS due_amount,
                   'UNPAID' AS status
            FROM students s
            JOIN classes c ON s.class_id = c.id
            LEFT JOIN payments p ON s.id = p.student_id
            WHERE p.id IS NULL OR p.amount < c.annual_fee
            GROUP BY s.id, s.first_name, s.last_name, c.name, c.annual_fee
        """;
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                PaymentReportRecord record = new PaymentReportRecord();
                record.setStudentId(rs.getInt("student_id"));
                record.setStudentName(rs.getString("student_name"));
                record.setClassName(rs.getString("class_name"));
                record.setAmount(rs.getDouble("due_amount"));
                record.setStatus(rs.getString("status"));
                records.add(record);
            }
        }
        return records;
    }

    /**
     * Récupère les paiements par jour/semaine/mois
     */
    public Map<String, Double> getPaymentsByPeriod(String period, LocalDate startDate, LocalDate endDate) throws SQLException {
        Map<String, Double> periodTotals = new HashMap<>();
        String groupBy;
        
        switch(period.toUpperCase()) {
            case "DAY":
                groupBy = "DATE(payment_date)";
                break;
            case "WEEK":
                groupBy = "strftime('%Y-W%W', payment_date)";
                break;
            case "MONTH":
                groupBy = "strftime('%Y-%m', payment_date)";
                break;
            default:
                groupBy = "DATE(payment_date)";
        }

        String sql = "SELECT " + groupBy + " as period, SUM(amount) as total FROM payments " +
                    "WHERE payment_date >= ? AND payment_date <= ? GROUP BY " + groupBy + " ORDER BY period";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, startDate.toString());
            pstmt.setString(2, endDate.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    periodTotals.put(rs.getString("period"), rs.getDouble("total"));
                }
            }
        }
        return periodTotals;
    }

    /**
     * Récupère les statistiques globales
     */
    public Map<String, Object> getGlobalStatistics() throws SQLException {
        Map<String, Object> stats = new HashMap<>();
        String sql = """
            SELECT 
                COUNT(DISTINCT s.id) as total_students,
                COUNT(DISTINCT c.id) as total_classes,
                COUNT(DISTINCT p.id) as total_payments,
                SUM(CASE WHEN p.id IS NOT NULL THEN p.amount ELSE 0 END) as total_paid,
                SUM(COALESCE(c.fee_amount, 0)) as total_due,
                AVG(CASE WHEN p.id IS NOT NULL THEN p.amount ELSE 0 END) as avg_payment
            FROM students s
            LEFT JOIN classes c ON s.class_id = c.id
            LEFT JOIN payments p ON s.id = p.student_id
        """;
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                stats.put("totalStudents", rs.getInt("total_students"));
                stats.put("totalClasses", rs.getInt("total_classes"));
                stats.put("totalPayments", rs.getInt("total_payments"));
                stats.put("totalPaid", rs.getDouble("total_paid"));
                stats.put("totalDue", rs.getDouble("total_due"));
                stats.put("avgPayment", rs.getDouble("avg_payment"));
            }
        }
        return stats;
    }

    /**
     * Récupère les tendances de paiement sur N derniers mois
     */
    public Map<String, Double> getPaymentTrends(int months) throws SQLException {
        Map<String, Double> trends = new LinkedHashMap<>();
        String sql = """
            SELECT strftime('%Y-%m', payment_date) as month, SUM(amount) as total
            FROM payments
            WHERE payment_date >= date('now', '-' || ? || ' months')
            GROUP BY strftime('%Y-%m', payment_date)
            ORDER BY month ASC
        """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, months);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    trends.put(rs.getString("month"), rs.getDouble("total"));
                }
            }
        }
        return trends;
    }

    /**
     * Récupère les tendances du taux de paiement
     */
    public Map<String, Double> getPaymentRateTrends(int months) throws SQLException {
        Map<String, Double> trends = new LinkedHashMap<>();
        String sql = """
            SELECT 
                strftime('%Y-%m', payment_date) as month,
                SUM(amount) as paid,
                SUM(COALESCE(c.fee_amount * s.count, 0)) as due
            FROM payments p
            JOIN students s ON p.student_id = s.id
            JOIN classes c ON s.class_id = c.id
            WHERE p.payment_date >= date('now', '-' || ? || ' months')
            GROUP BY strftime('%Y-%m', payment_date)
            ORDER BY month ASC
        """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, months);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    double paid = rs.getDouble("paid");
                    double due = rs.getDouble("due");
                    double rate = (due > 0) ? (paid / due) * 100 : 0;
                    trends.put(rs.getString("month"), rate);
                }
            }
        }
        return trends;
    }



     public Map<String, Object> comparePeriods(
     LocalDate period1Start, LocalDate period1End,
     LocalDate period2Start, LocalDate period2End) throws SQLException {

     Map<String, Object> comparison = new HashMap<>();

     String sql = """
     SELECT COUNT(*) as count, SUM(amount) as total
     FROM payments
     WHERE payment_date >= ? AND payment_date <= ?
     """;

     Connection conn = dbManager.getConnection();

     // ===== PÉRIODE 1 =====
     try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
     pstmt.setString(1, period1Start.toString());
     pstmt.setString(2, period1End.toString());

     try (ResultSet rs = pstmt.executeQuery()) {
     if (rs.next()) {
     comparison.put("period1Count", rs.getInt("count"));
     comparison.put("period1Total", rs.getDouble("total"));
     }
     }
     }

     // ===== PÉRIODE 2 =====
     try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
     pstmt.setString(1, period2Start.toString());
     pstmt.setString(2, period2End.toString());

     try (ResultSet rs = pstmt.executeQuery()) {
     if (rs.next()) {
     comparison.put("period2Count", rs.getInt("count"));
     comparison.put("period2Total", rs.getDouble("total"));
     }
     }
     }

     // ===== CALCULS =====
     int count1 = (int) comparison.getOrDefault("period1Count", 0);
     int count2 = (int) comparison.getOrDefault("period2Count", 0);
     double total1 = (double) comparison.getOrDefault("period1Total", 0.0);
     double total2 = (double) comparison.getOrDefault("period2Total", 0.0);

     comparison.put(
     "countGrowth",
     count1 > 0 ? ((count2 - count1) / (double) count1) * 100 : 0
     );

     comparison.put(
     "amountGrowth",
     total1 > 0 ? ((total2 - total1) / total1) * 100 : 0
     );

     return comparison;
     }


     /**
     * Prévisions basées sur moyennes mobiles
     */
    public Map<String, Double> getForecast(int months, int forecastMonths) throws SQLException {
        Map<String, Double> forecast = new LinkedHashMap<>();
        
        // Récupérer les données historiques
        String sql = """
            SELECT strftime('%Y-%m', payment_date) as month, SUM(amount) as total
            FROM payments
            WHERE payment_date >= date('now', '-' || ? || ' months')
            GROUP BY strftime('%Y-%m', payment_date)
            ORDER BY month ASC
        """;
        
        List<Double> historicalData = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, months);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    historicalData.add(rs.getDouble("total"));
                }
            }
        }

        if (historicalData.isEmpty()) {
            return forecast;
        }

        // Calculer la moyenne
        double sum = 0;
        for (Double value : historicalData) {
            sum += value;
        }
        double average = sum / historicalData.size();

        // Prévisions basées sur la moyenne
        LocalDate now = LocalDate.now();
        for (int i = 1; i <= forecastMonths; i++) {
            LocalDate futureDate = now.plusMonths(i);
            String monthKey = futureDate.getYear() + "-" + String.format("%02d", futureDate.getMonthValue());
            
            // Ajouter une variation aléatoire (+/- 10%)
            double variance = average * (0.9 + Math.random() * 0.2);
            forecast.put(monthKey, variance);
        }

        return forecast;
    }

    /**
     * Récupère les statistiques de retard de paiement
     * Note: la structure actuelle de la BD ne dispose pas d'une vraie date d'échéance par classe,
     * on se base donc sur la dernière date de paiement comme approximation.
     */
    public Map<String, Integer> getOverdueStatistics() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        String sql = """
            SELECT 
                SUM(CASE WHEN julianday('now') - julianday(due_date) > 30 THEN 1 ELSE 0 END) AS very_overdue,
                SUM(CASE WHEN julianday('now') - julianday(due_date) > 7 AND julianday('now') - julianday(due_date) <= 30 THEN 1 ELSE 0 END) AS overdue,
                SUM(CASE WHEN julianday('now') - julianday(due_date) > 0 AND julianday('now') - julianday(due_date) <= 7 THEN 1 ELSE 0 END) AS slightly_overdue
            FROM (
                SELECT s.id,
                       COALESCE(MAX(p.payment_date), s.enrollment_date) AS due_date
                FROM students s
                LEFT JOIN payments p ON s.id = p.student_id
                GROUP BY s.id
            )
            WHERE due_date < date('now')
        """;
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                stats.put("veryOverdue", rs.getInt("very_overdue"));
                stats.put("overdue", rs.getInt("overdue"));
                stats.put("slightlyOverdue", rs.getInt("slightly_overdue"));
            }
        }
        return stats;
    }
}
