package com.unipay.dao;

import com.unipay.model.Student;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    private final DatabaseManager dbManager;

    public StudentDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /* ===================== CREATE ===================== */

    public void create(Student student) throws SQLException {
        Connection conn = dbManager.getConnection();

        // 🔐 Génération du matricule JUSTE AVANT insertion
        student.setMatricule(generateNextMatricule());

        String sql = """
            INSERT INTO students (
                matricule, first_name, last_name, phone, email, date_of_birth,
                address, class_id, academic_year_id, total_amount, paid_amount,
                balance, status, enrollment_date, active
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setStudentParameters(pstmt, student);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    student.setId(rs.getInt(1));
                }
            }
        }

        conn.commit();
    }




    public String generateNextMatricule() throws SQLException {
        String sql = """
        SELECT 
            ? || '-' || printf('%03d',
                IFNULL(MAX(CAST(substr(matricule, 6) AS INTEGER)), 0) + 1
            ) AS next_matricule
        FROM students
        WHERE matricule LIKE ? || '-%'
    """;

        int year = LocalDate.now().getYear();

        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, String.valueOf(year));
            pstmt.setString(2, String.valueOf(year));

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("next_matricule");
                }
            }
        }

        return year + "-001"; // fallback sécurisé
    }

    /* ===================== UPDATE ===================== */

    public void update(Student student) throws SQLException {
        String sql = """
            UPDATE students SET
                matricule = ?, first_name = ?, last_name = ?, phone = ?,
                email = ?, date_of_birth = ?, address = ?, class_id = ?,
                academic_year_id = ?, total_amount = ?, paid_amount = ?,
                balance = ?, status = ?, active = ?
            WHERE id = ?
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setStudentParameters(pstmt, student);
            pstmt.setInt(15, student.getId());
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /* ===================== DELETE (SOFT) ===================== */

    public void delete(int id) throws SQLException {
        String sql = "UPDATE students SET active = 0 WHERE id = ?";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /* ===================== FIND ===================== */

    public Student findById(int id) throws SQLException {
        String sql = "SELECT * FROM students WHERE id = ? AND active = 1";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStudent(rs);
                }
            }
        }
        return null;
    }

    public Student findByMatricule(String matricule) throws SQLException {
        String sql = "SELECT * FROM students WHERE matricule = ? AND active = 1";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, matricule);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStudent(rs);
                }
            }
        }
        return null;
    }

    public List<Student> findAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE active = 1 ORDER BY last_name, first_name";
        Connection conn = dbManager.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        }
        return students;
    }

    public List<Student> findByAcademicYear(int academicYearId) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE academic_year_id = ? AND active = 1 ORDER BY last_name, first_name";
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, academicYearId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }

    public List<Student> findByClass(int classId) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = """
            SELECT * FROM students
            WHERE class_id = ? AND active = 1
            ORDER BY last_name, first_name
        """;

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, classId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }

    public List<Student> search(String term) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = """
            SELECT * FROM students
            WHERE active = 1
            AND (matricule LIKE ? OR first_name LIKE ? OR last_name LIKE ? OR phone LIKE ?)
            ORDER BY last_name, first_name
        """;

        String pattern = "%" + term + "%";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 1; i <= 4; i++) {
                pstmt.setString(i, pattern);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }

    /**
     * Trouve les étudiants d'une classe
     * @param classId ID de la classe
     * @return Liste des étudiants
     * @throws SQLException si erreur BD
     */
    public List<Student> findByClassId(int classId) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = """
            SELECT * FROM students
            WHERE class_id = ? AND active = 1
            ORDER BY last_name, first_name
        """;

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, classId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }

    /**
     * Trouve les étudiants en retard (solde > 0) avant une date spécifiée
     * @param beforeDate Date limite
     * @return Liste des étudiants en retard
     * @throws SQLException si erreur BD
     */
    public List<Student> findOverdueStudents(LocalDate beforeDate) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = """
            SELECT * FROM students
            WHERE active = 1
            AND balance > 0
            AND enrollment_date <= ?
            ORDER BY balance DESC, last_name, first_name
        """;

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, beforeDate.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }

    /* ===================== PAYMENT ===================== */

    public void updatePaymentAmount(int studentId, double amount) throws SQLException {
        Student student = findById(studentId);
        if (student == null) return;

        double newPaid = student.getPaidAmount() + amount;
        double newBalance = student.getTotalAmount() - newPaid;

        String status;
        if (newBalance <= 0) {
            status = "A_JOUR";
        } else if (newPaid > 0) {
            status = "EN_RETARD";
        } else {
            status = "IMPAYE";
        }

        String sql = """
            UPDATE students
            SET paid_amount = ?, balance = ?, status = ?
            WHERE id = ?
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, newPaid);
            pstmt.setDouble(2, newBalance);
            pstmt.setString(3, status);
            pstmt.setInt(4, studentId);
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /**
     * Met à jour le solde d'un étudiant
     * @param studentId ID de l'étudiant
     * @param newBalance Nouveau solde
     * @throws SQLException si erreur BD
     */
    public void updateBalance(int studentId, double newBalance) throws SQLException {
        Student student = findById(studentId);
        if (student == null) return;

        double paidAmount = student.getTotalAmount() - newBalance;
        String status;
        
        if (newBalance <= 0) {
            status = "A_JOUR";
        } else if (paidAmount > 0) {
            status = "EN_RETARD";
        } else {
            status = "IMPAYE";
        }

        String sql = """
            UPDATE students
            SET balance = ?, paid_amount = ?, status = ?
            WHERE id = ?
        """;
        Connection conn = dbManager.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, newBalance);
            pstmt.setDouble(2, paidAmount);
            pstmt.setString(3, status);
            pstmt.setInt(4, studentId);
            pstmt.executeUpdate();
            conn.commit();
        }
    }

    /* ===================== HELPERS ===================== */

    private void setStudentParameters(PreparedStatement pstmt, Student student) throws SQLException {
        pstmt.setString(1, student.getMatricule());
        pstmt.setString(2, student.getFirstName());
        pstmt.setString(3, student.getLastName());
        pstmt.setString(4, student.getPhone());
        pstmt.setString(5, student.getEmail());
        pstmt.setString(6, student.getDateOfBirth() != null ? student.getDateOfBirth().toString() : null);
        pstmt.setString(7, student.getAddress());
        pstmt.setInt(8, student.getClassId());
        pstmt.setInt(9, student.getAcademicYearId() > 0 ? student.getAcademicYearId() : 1);
        pstmt.setDouble(10, student.getTotalAmount());
        pstmt.setDouble(11, student.getPaidAmount());
        pstmt.setDouble(12, student.getBalance());
        pstmt.setString(13, student.getStatus());
        pstmt.setString(14, student.getEnrollmentDate().toString());
        pstmt.setInt(15, student.isActive() ? 1 : 0);
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        Student student = new Student();

        student.setId(rs.getInt("id"));
        student.setMatricule(rs.getString("matricule"));
        student.setFirstName(rs.getString("first_name"));
        student.setLastName(rs.getString("last_name"));
        student.setPhone(rs.getString("phone"));
        student.setEmail(rs.getString("email"));

        String dob = rs.getString("date_of_birth");
        if (dob != null) {
            student.setDateOfBirth(LocalDate.parse(dob));
        }

        student.setAddress(rs.getString("address"));
        student.setClassId(rs.getInt("class_id"));
        student.setAcademicYearId(rs.getInt("academic_year_id"));
        student.setTotalAmount(rs.getDouble("total_amount"));
        student.setPaidAmount(rs.getDouble("paid_amount"));
        student.setBalance(rs.getDouble("balance"));
        student.setStatus(rs.getString("status"));
        student.setEnrollmentDate(LocalDate.parse(rs.getString("enrollment_date")));
        student.setActive(rs.getInt("active") == 1);

        return student;
    }
}
