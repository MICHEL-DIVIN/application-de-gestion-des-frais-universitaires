package com.unipay.service;

import com.unipay.dao.ClassDAO;
import com.unipay.dao.StudentDAO;
import com.unipay.dao.PaymentDAO;
import com.unipay.model.Class;
import com.unipay.model.Student;
import com.unipay.model.Payment;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des classes
 */
public class ClassService {
    private final ClassDAO classDAO;
    private final StudentDAO studentDAO;
    private final PaymentDAO paymentDAO;

    public ClassService() {
        this.classDAO = new ClassDAO();
        this.studentDAO = new StudentDAO();
        this.paymentDAO = new PaymentDAO();
    }

    // ========== CRUD COMPLET ==========

    /**
     * Crée une nouvelle classe
     */
    public void createClass(Class clazz) throws SQLException, ValidationException {
        validateClass(clazz);
        classDAO.create(clazz);
    }

    /**
     * Modifie une classe existante
     */
    public void updateClass(Class clazz) throws SQLException, ValidationException {
        validateClass(clazz);
        classDAO.update(clazz);
    }

    /**
     * Récupère une classe par ID
     */
    public Class getClassById(int id) throws SQLException {
        return classDAO.findById(id);
    }

    /**
     * Récupère toutes les classes actives
     */
    public List<Class> getAllClasses() throws SQLException {
        return classDAO.findAll();
    }

    /**
     * Archive une classe (soft delete)
     */
    public void archiveClass(int classId) throws SQLException {
        Class clazz = classDAO.findById(classId);
        if (clazz != null) {
            clazz.setActive(false);
            classDAO.update(clazz);
        }
    }

    /**
     * Restaure une classe archivée
     */
    public void restoreClass(int classId) throws SQLException {
        Class clazz = classDAO.findArchivedById(classId);
        if (clazz != null) {
            clazz.setActive(true);
            classDAO.update(clazz);
        }
    }

    /**
     * Récupère les classes archivées
     */
    public List<Class> getArchivedClasses() throws SQLException {
        return classDAO.findAllArchived();
    }

    // ========== ASSOCIATION ÉTUDIANTS-CLASSES ==========

    /**
     * Associe un étudiant à une classe
     */
    public void assignStudentToClass(int studentId, int classId) throws SQLException, ValidationException {
        Student student = studentDAO.findById(studentId);
        if (student == null) {
            throw new ValidationException("Étudiant non trouvé");
        }
        
        Class clazz = classDAO.findById(classId);
        if (clazz == null) {
            throw new ValidationException("Classe non trouvée");
        }
        
        student.setClassId(classId);
        studentDAO.update(student);
    }

    /**
     * Dissocie un étudiant de sa classe
     */
    public void removeStudentFromClass(int studentId) throws SQLException {
        Student student = studentDAO.findById(studentId);
        if (student != null) {
            student.setClassId(0);
            studentDAO.update(student);
        }
    }

    /**
     * Obtient tous les étudiants d'une classe
     */
    public List<Student> getStudentsInClass(int classId) throws SQLException {
        return studentDAO.findByClassId(classId);
    }

    /**
     * Compte le nombre d'étudiants dans une classe
     */
    public int getStudentCount(int classId) throws SQLException {
        return classDAO.getStudentCount(classId);
    }

    // ========== GESTION DES FRAIS ==========

    /**
     * Configure les frais annuels pour une classe
     */
    public void setAnnualFee(int classId, double amount) throws SQLException, ValidationException {
        if (amount < 0) {
            throw new ValidationException("Le montant des frais doit être positif");
        }
        
        Class clazz = classDAO.findById(classId);
        if (clazz == null) {
            throw new ValidationException("Classe non trouvée");
        }
        
        clazz.setAnnualFee(amount);
        classDAO.update(clazz);
    }

    /**
     * Récupère les frais annuels pour une classe
     */
    public double getAnnualFee(int classId) throws SQLException {
        Class clazz = classDAO.findById(classId);
        return clazz != null ? clazz.getAnnualFee() : 0.0;
    }

    /**
     * Vue des frais par classe
     */
    public ClassFeeView getClassFeeView(int classId) throws SQLException {
        Class clazz = classDAO.findById(classId);
        if (clazz == null) {
            throw new SQLException("Classe non trouvée");
        }
        
        List<Student> students = studentDAO.findByClassId(classId);
        int totalStudents = students.size();
        
        double totalDue = students.stream()
            .mapToDouble(Student::getBalance)
            .sum();
        
        double totalPaid = students.stream()
            .mapToDouble(s -> clazz.getAnnualFee() - s.getBalance())
            .sum();
        
        double totalExpected = totalStudents * clazz.getAnnualFee();
        double collectionRate = totalExpected > 0 ? (totalPaid / totalExpected) * 100 : 0;
        
        return new ClassFeeView(clazz, totalStudents, totalExpected, totalPaid, totalDue, collectionRate);
    }

    /**
     * Vue des étudiants d'une classe
     */
    public ClassStudentView getClassStudentView(int classId) throws SQLException {
        Class clazz = classDAO.findById(classId);
        if (clazz == null) {
            throw new SQLException("Classe non trouvée");
        }
        
        List<Student> students = studentDAO.findByClassId(classId);
        long activeStudents = students.stream().filter(s -> s.isActive()).count();
        long unpaidStudents = students.stream().filter(s -> s.getBalance() > 0).count();
        
        return new ClassStudentView(clazz, students, activeStudents, unpaidStudents);
    }

    // ========== STATISTIQUES ==========

    /**
     * Calcule le taux de paiement d'une classe
     */
    public double getPaymentRate(int classId) throws SQLException {
        Class clazz = classDAO.findById(classId);
        if (clazz == null || clazz.getAnnualFee() <= 0) {
            return 0;
        }
        
        List<Student> students = studentDAO.findByClassId(classId);
        int totalStudents = students.size();
        
        if (totalStudents == 0) {
            return 0;
        }
        
        long paidStudents = students.stream()
            .filter(s -> s.getBalance() <= 0)
            .count();
        
        return (paidStudents * 100.0) / totalStudents;
    }

    /**
     * Obtient les statistiques de paiement pour une classe
     */
    public ClassPaymentStatistics getPaymentStatistics(int classId) throws SQLException {
        Class clazz = classDAO.findById(classId);
        if (clazz == null) {
            throw new SQLException("Classe non trouvée");
        }
        
        List<Student> students = studentDAO.findByClassId(classId);
        
        double totalExpected = students.size() * clazz.getAnnualFee();
        double totalCollected = students.stream()
            .mapToDouble(s -> clazz.getAnnualFee() - s.getBalance())
            .sum();
        double totalOverdue = students.stream()
            .filter(s -> s.getBalance() > 0)
            .mapToDouble(Student::getBalance)
            .sum();
        
        long paidCount = students.stream().filter(s -> s.getBalance() <= 0).count();
        long pendingCount = students.stream().filter(s -> s.getBalance() > 0).count();
        
        double paymentRate = totalExpected > 0 ? (totalCollected / totalExpected) * 100 : 0;
        
        return new ClassPaymentStatistics(
            clazz.getName(), 
            students.size(),
            (int) paidCount,
            (int) pendingCount,
            totalExpected,
            totalCollected,
            totalOverdue,
            paymentRate
        );
    }

    /**
     * Recherche avancée de classes
     */
    public List<Class> searchClasses(String name, String department, String level, 
                                     int academicYearId) throws SQLException {
        List<Class> results = classDAO.findAll();
        
        if (name != null && !name.isEmpty()) {
            final String search = name.toLowerCase();
            results = results.stream()
                .filter(c -> c.getName().toLowerCase().contains(search))
                .collect(Collectors.toList());
        }
        
        if (department != null && !department.isEmpty()) {
            results = results.stream()
                .filter(c -> department.equals(c.getDepartment()))
                .collect(Collectors.toList());
        }
        
        if (level != null && !level.isEmpty()) {
            results = results.stream()
                .filter(c -> level.equals(c.getLevel()))
                .collect(Collectors.toList());
        }
        
        if (academicYearId > 0) {
            results = results.stream()
                .filter(c -> c.getAcademicYearId() == academicYearId)
                .collect(Collectors.toList());
        }
        
        return results;
    }

    // ========== ANNÉES ACADÉMIQUES ==========

    /**
     * Définit l'année académique pour une classe
     */
    public void setAcademicYear(int classId, int academicYearId) throws SQLException, ValidationException {
        Class clazz = classDAO.findById(classId);
        if (clazz == null) {
            throw new ValidationException("Classe non trouvée");
        }
        
        clazz.setAcademicYearId(academicYearId);
        classDAO.update(clazz);
    }

    /**
     * Récupère les classes d'une année académique
     */
    public List<Class> getClassesByAcademicYear(int academicYearId) throws SQLException {
        return classDAO.findByAcademicYear(academicYearId);
    }

    // ========== VALIDATIONS ==========

    private void validateClass(Class clazz) throws ValidationException {
        if (clazz.getName() == null || clazz.getName().isEmpty()) {
            throw new ValidationException("Le nom de la classe est requis");
        }
        
        if (clazz.getCode() == null || clazz.getCode().isEmpty()) {
            throw new ValidationException("Le code de la classe est requis");
        }
        
        if (clazz.getAnnualFee() < 0) {
            throw new ValidationException("Le montant des frais ne peut pas être négatif");
        }
        
        if (clazz.getDepartment() == null || clazz.getDepartment().isEmpty()) {
            throw new ValidationException("Le département est requis");
        }
    }

    // ========== CLASSES DE SUPPORT ==========

    public static class ValidationException extends Exception {
        public ValidationException(String message) {
            super(message);
        }
    }

    public static class ClassFeeView {
        public final Class clazz;
        public final int totalStudents;
        public final double totalExpected;
        public final double totalPaid;
        public final double totalDue;
        public final double collectionRate;

        public ClassFeeView(Class clazz, int totalStudents, double totalExpected, 
                           double totalPaid, double totalDue, double collectionRate) {
            this.clazz = clazz;
            this.totalStudents = totalStudents;
            this.totalExpected = totalExpected;
            this.totalPaid = totalPaid;
            this.totalDue = totalDue;
            this.collectionRate = collectionRate;
        }
    }

    public static class ClassStudentView {
        public final Class clazz;
        public final List<Student> students;
        public final long activeStudents;
        public final long unpaidStudents;

        public ClassStudentView(Class clazz, List<Student> students, 
                               long activeStudents, long unpaidStudents) {
            this.clazz = clazz;
            this.students = students;
            this.activeStudents = activeStudents;
            this.unpaidStudents = unpaidStudents;
        }
    }

    public static class ClassPaymentStatistics {
        public final String className;
        public final int totalStudents;
        public final int paidStudents;
        public final int unpaidStudents;
        public final double totalExpected;
        public final double totalCollected;
        public final double totalOverdue;
        public final double paymentRate;

        public ClassPaymentStatistics(String className, int totalStudents, int paidStudents,
                                     int unpaidStudents, double totalExpected, 
                                     double totalCollected, double totalOverdue, 
                                     double paymentRate) {
            this.className = className;
            this.totalStudents = totalStudents;
            this.paidStudents = paidStudents;
            this.unpaidStudents = unpaidStudents;
            this.totalExpected = totalExpected;
            this.totalCollected = totalCollected;
            this.totalOverdue = totalOverdue;
            this.paymentRate = paymentRate;
        }
    }
}
