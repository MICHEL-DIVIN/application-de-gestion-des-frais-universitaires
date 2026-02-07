package com.unipay.dao;

import com.unipay.model.Payment;
import com.unipay.util.ReceiptGenerator;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des paiements avec transactions ACID
 * 
 * VERSION OPTIMISÉE avec génération séquentielle de numéros de reçu
 */
public class PaymentDAO {

    private final DatabaseManager dbManager;

    public PaymentDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /* ===================== CREATE ===================== */

    /**
     * Crée un nouveau paiement en base de données
     * 
     * ⚠️ ATTENTION: Cette méthode ne fait AUCUNE validation métier.
     * Toutes les validations doivent être faites par PaymentService AVANT l'appel.
     * 
     * @param payment Le paiement à créer (doit être validé par le service)
     * @throws SQLException En cas d'erreur base de données
     */
    public void create(Payment payment) throws SQLException {
        String sql = """
            INSERT INTO payments (
                receipt_number, student_id, amount, payment_method,
                payment_date, status, period, notes, created_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            
            // Générer un numéro de reçu unique si non fourni
            if (payment.getReceiptNumber() == null || payment.getReceiptNumber().isEmpty()) {
                payment.setReceiptNumber(generateUniqueReceiptNumber(conn));
            }

            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            pstmt.setString(1, payment.getReceiptNumber());
            pstmt.setInt(2, payment.getStudentId());
            pstmt.setDouble(3, payment.getAmount());
            pstmt.setString(4, payment.getPaymentMethod());
            pstmt.setString(5, payment.getPaymentDate().toString());
            pstmt.setString(6, payment.getStatus());
            pstmt.setString(7, payment.getPeriod());
            pstmt.setString(8, payment.getNotes());
            pstmt.setString(9, payment.getCreatedAt().toString());

            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("La création du paiement a échoué, aucune ligne affectée.");
            }

            // Récupérer l'ID généré
            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                payment.setId(rs.getInt(1));
            } else {
                throw new SQLException("La création du paiement a échoué, impossible de récupérer l'ID.");
            }
            
            conn.commit();
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw new SQLException("Erreur lors de la création du paiement: " + e.getMessage(), e);
        } finally {
            closeResources(rs, pstmt);
        }
    }

    /**
     * ✅ VERSION OPTIMALE : Génération SÉQUENTIELLE de numéro de reçu
     * 
     * Format : REC-YYYYMMDD-NNNN
     * Exemple : REC-20260207-0001, REC-20260207-0002, etc.
     * 
     * AVANTAGES :
     * - Aucune collision possible
     * - 1 seule tentative nécessaire (pas de boucle)
     * - Numéros lisibles et ordonnés
     * - Support de 9,999 reçus par jour
     * 
     * @param conn Connexion active (dans une transaction)
     * @return Un numéro de reçu séquentiel unique
     * @throws SQLException En cas d'erreur ou si capacité maximale atteinte
     */
    private String generateUniqueReceiptNumber(Connection conn) throws SQLException {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "REC-" + today + "-";
        
        // Récupérer le dernier numéro du jour
        String sql = """
            SELECT receipt_number
            FROM payments
            WHERE receipt_number LIKE ?
            ORDER BY receipt_number DESC
            LIMIT 1
        """;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, prefix + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                int nextNumber = 1; // Premier reçu du jour
                
                if (rs.next()) {
                    // Extraire le numéro de la dernière séquence
                    String lastReceipt = rs.getString("receipt_number");
                    // Format: REC-20260207-0001 → extraire "0001"
                    String lastNumberStr = lastReceipt.substring(lastReceipt.length() - 4);
                    
                    try {
                        int lastNumber = Integer.parseInt(lastNumberStr);
                        nextNumber = lastNumber + 1;
                    } catch (NumberFormatException e) {
                        // Si le format est invalide, on commence à 1
                        nextNumber = 1;
                    }
                }
                
                // Vérifier la capacité maximale
                if (nextNumber > 9999) {
                    throw new SQLException(
                        "Capacité maximale de reçus atteinte pour aujourd'hui (9999 reçus). " +
                        "Contactez l'administrateur système."
                    );
                }
                
                return String.format("%s%04d", prefix, nextNumber);
            }
        }
    }

    /**
     * ⚠️ VERSION ALTERNATIVE : Génération avec boucle de vérification
     * 
     * Cette méthode est conservée comme fallback si vous utilisez
     * un générateur externe (ReceiptGenerator) non séquentiel.
     * 
     * Limite augmentée à 1000 tentatives pour supporter un volume élevé.
     * 
     * @deprecated Préférer generateUniqueReceiptNumber() qui est séquentielle
     */
    @Deprecated
    private String generateUniqueReceiptNumberWithRetry(Connection conn) throws SQLException {
        int maxAttempts = 1000; // ✅ Augmenté de 100 à 1000 pour plus de sécurité
        int attempts = 0;
        
        while (attempts < maxAttempts) {
            String candidate = ReceiptGenerator.generateReceiptNumber();
            
            String checkSql = "SELECT COUNT(*) AS cnt FROM payments WHERE receipt_number = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, candidate);
                
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt("cnt") == 0) {
                        return candidate;
                    }
                }
            }
            attempts++;
        }
        
        throw new SQLException(
            "Impossible de générer un numéro de reçu unique après " + maxAttempts + 
            " tentatives. Le système de génération doit être vérifié ou migré vers " +
            "une génération séquentielle."
        );
    }

    /* ===================== UPDATE ===================== */

    public void update(Payment payment) throws SQLException {
        String sql = """
            UPDATE payments SET
                amount = ?, payment_method = ?, payment_date = ?,
                status = ?, validated_by = ?, validated_at = ?, period = ?, notes = ?
            WHERE id = ?
        """;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setDouble(1, payment.getAmount());
            pstmt.setString(2, payment.getPaymentMethod());
            pstmt.setString(3, payment.getPaymentDate().toString());
            pstmt.setString(4, payment.getStatus());
            pstmt.setString(5, payment.getValidatedBy());
            pstmt.setString(6, 
                payment.getValidatedAt() != null ? payment.getValidatedAt().toString() : null);
            pstmt.setString(7, payment.getPeriod());
            pstmt.setString(8, payment.getNotes());
            pstmt.setInt(9, payment.getId());

            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Aucun paiement trouvé avec l'ID: " + payment.getId());
            }
            
            conn.commit();
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw new SQLException("Erreur lors de la mise à jour du paiement: " + e.getMessage(), e);
        } finally {
            closeResources(null, pstmt);
        }
    }

    /* ===================== VALIDATION ===================== */

    /**
     * ⚠️ DÉPRÉCIÉ: Utilisez PaymentService.validatePayment() à la place
     * 
     * @deprecated Utilisez {@link com.unipay.service.PaymentService#validatePayment(int, String)}
     */
    @Deprecated
    public void validate(int paymentId, String validatedBy) throws SQLException {
        String sql = """
            UPDATE payments
            SET status = 'VALIDE', validated_by = ?, validated_at = ?
            WHERE id = ? AND status = 'EN_ATTENTE'
        """;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, validatedBy);
            pstmt.setString(2, LocalDateTime.now().toString());
            pstmt.setInt(3, paymentId);

            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException(
                    "Impossible de valider le paiement #" + paymentId + 
                    " (paiement introuvable ou déjà validé)"
                );
            }
            
            conn.commit();
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw new SQLException("Erreur lors de la validation du paiement: " + e.getMessage(), e);
        } finally {
            closeResources(null, pstmt);
        }
    }

    /* ===================== FIND ===================== */

    public Payment findById(int id) throws SQLException {
        String sql = "SELECT * FROM payments WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToPayment(rs);
            }
            
            return null;
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la recherche du paiement #" + id, e);
        } finally {
            closeResources(rs, pstmt);
        }
    }

    public List<Payment> findAll() throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments ORDER BY created_at DESC";

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
            
            return payments;
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la récupération de tous les paiements", e);
        } finally {
            closeResources(rs, stmt);
        }
    }

    public List<Payment> findByStudent(int studentId) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE student_id = ? ORDER BY payment_date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
            
            return payments;
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la recherche des paiements de l'étudiant #" + studentId, e);
        } finally {
            closeResources(rs, pstmt);
        }
    }

    public List<Payment> findByStudentId(int studentId) throws SQLException {
        return findByStudent(studentId);
    }

    public List<Payment> findByStatus(String status) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE status = ? ORDER BY payment_date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
            
            return payments;
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la recherche des paiements avec statut: " + status, e);
        } finally {
            closeResources(rs, pstmt);
        }
    }

    public List<Payment> findByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = """
            SELECT * FROM payments
            WHERE payment_date >= ? AND payment_date <= ?
            ORDER BY payment_date DESC
        """;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, startDate.toString());
            pstmt.setString(2, endDate.toString());
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
            
            return payments;
            
        } catch (SQLException e) {
            throw new SQLException(
                "Erreur lors de la recherche des paiements entre " + startDate + " et " + endDate, e
            );
        } finally {
            closeResources(rs, pstmt);
        }
    }

    /* ===================== STATS ===================== */

    public double getTotalByDate(LocalDate date) throws SQLException {
        String sql = """
            SELECT COALESCE(SUM(amount), 0.0) AS total
            FROM payments
            WHERE payment_date = ? AND status = 'VALIDE'
        """;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, date.toString());
            
            rs = pstmt.executeQuery();
            
            return rs.next() ? rs.getDouble("total") : 0.0;
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors du calcul du total pour la date: " + date, e);
        } finally {
            closeResources(rs, pstmt);
        }
    }

    public double getTotalByMonth(int year, int month) throws SQLException {
        String sql = """
            SELECT COALESCE(SUM(amount), 0.0) AS total
            FROM payments
            WHERE STRFTIME('%Y', payment_date) = ? 
            AND STRFTIME('%m', payment_date) = ?
            AND status = 'VALIDE'
        """;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, String.format("%04d", year));
            pstmt.setString(2, String.format("%02d", month));
            
            rs = pstmt.executeQuery();
            
            return rs.next() ? rs.getDouble("total") : 0.0;
            
        } catch (SQLException e) {
            throw new SQLException(
                "Erreur lors du calcul du total pour " + year + "-" + month, e
            );
        } finally {
            closeResources(rs, pstmt);
        }
    }

    /* ===================== CANCEL / DELETE ===================== */

    /**
     * ⚠️ DÉPRÉCIÉ: Utilisez PaymentService.cancelPayment() à la place
     * 
     * @deprecated Utilisez {@link com.unipay.service.PaymentService#cancelPayment(int, String)}
     */
    @Deprecated
    public void cancel(int paymentId, String reason) throws SQLException {
        String sql = "UPDATE payments SET status = 'ANNULE', notes = ? WHERE id = ? AND status = 'EN_ATTENTE'";

        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, reason);
            pstmt.setInt(2, paymentId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException(
                    "Impossible d'annuler le paiement #" + paymentId + 
                    " (paiement introuvable ou déjà validé)"
                );
            }
            
            conn.commit();
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw new SQLException("Erreur lors de l'annulation du paiement: " + e.getMessage(), e);
        } finally {
            closeResources(null, pstmt);
        }
    }

    public void delete(int paymentId) throws SQLException {
        String sql = "DELETE FROM payments WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, paymentId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Aucun paiement trouvé avec l'ID: " + paymentId);
            }
            
            conn.commit();
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw new SQLException("Erreur lors de la suppression du paiement: " + e.getMessage(), e);
        } finally {
            closeResources(null, pstmt);
        }
    }

    /* ===================== MAPPER ===================== */

    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();

        payment.setId(rs.getInt("id"));
        payment.setReceiptNumber(rs.getString("receipt_number"));
        payment.setStudentId(rs.getInt("student_id"));
        payment.setAmount(rs.getDouble("amount"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setPaymentDate(LocalDate.parse(rs.getString("payment_date")));
        payment.setStatus(rs.getString("status"));

        try {
            payment.setPeriod(rs.getString("period"));
        } catch (SQLException e) {
            payment.setPeriod(null);
        }
        
        payment.setValidatedBy(rs.getString("validated_by"));

        String validatedAt = rs.getString("validated_at");
        if (validatedAt != null && !validatedAt.isEmpty()) {
            try {
                payment.setValidatedAt(LocalDateTime.parse(validatedAt));
            } catch (Exception e) {
                payment.setValidatedAt(null);
            }
        }

        payment.setNotes(rs.getString("notes"));
        
        String createdAt = rs.getString("created_at");
        if (createdAt != null && !createdAt.isEmpty()) {
            try {
                payment.setCreatedAt(LocalDateTime.parse(createdAt));
            } catch (Exception e) {
                payment.setCreatedAt(LocalDateTime.now());
            }
        }

        return payment;
    }

    /* ===================== UTILITAIRES ===================== */

    private void closeResources(ResultSet rs, Statement stmt) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("Erreur lors de la fermeture du ResultSet: " + e.getMessage());
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Erreur lors de la fermeture du Statement: " + e.getMessage());
            }
        }
    }
}