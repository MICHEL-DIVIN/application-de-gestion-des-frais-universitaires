package com.unipay.service;

import com.unipay.dao.PaymentDAO;
import com.unipay.dao.StudentDAO;
import com.unipay.model.Payment;
import com.unipay.model.Student;
import com.unipay.util.ReceiptGenerator;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier pour les paiements
 * Encapsule la logique complexe et les validations
 */
public class PaymentService {
    private final PaymentDAO paymentDAO;
    private final StudentDAO studentDAO;

    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
        this.studentDAO = new StudentDAO();
    }

    // ========== CRÉATION ==========

    /**
     * Enregistre un nouveau paiement avec génération automatique du numéro de reçu
     */
    public void createPayment(Payment payment) throws SQLException, ValidationException {
        validatePayment(payment);

        // Générer le numéro de reçu
        if (payment.getReceiptNumber() == null || payment.getReceiptNumber().isEmpty()) {
            payment.setReceiptNumber(ReceiptGenerator.generateReceiptNumber());
        }

        paymentDAO.create(payment);
    }

    // ========== ÉDITION & MODIFICATION ==========

    /**
     * Modifie un paiement existant (avant validation uniquement)
     */
    public void editPayment(Payment payment) throws SQLException, ValidationException {
        Payment existing = paymentDAO.findById(payment.getId());
        if (existing == null) {
            throw new ValidationException("Paiement non trouvé");
        }

        if ("VALIDE".equals(existing.getStatus())) {
            throw new ValidationException("Impossible de modifier un paiement validé. Utilisez l'annulation.");
        }

        validatePayment(payment);
        paymentDAO.update(payment);
    }

    /**
     * Valide un paiement en attente
     */
    public void validatePayment(int paymentId, String validatedBy) throws SQLException, ValidationException {
        Payment payment = paymentDAO.findById(paymentId);
        if (payment == null) {
            throw new ValidationException("Paiement non trouvé");
        }

        if (!"EN_ATTENTE".equals(payment.getStatus())) {
            throw new ValidationException("Seuls les paiements en attente peuvent être validés");
        }

        paymentDAO.validate(paymentId, validatedBy);

        // Mettre à jour le montant payé de l'étudiant
        Student student = studentDAO.findById(payment.getStudentId());
        if (student != null) {
            double newBalance = student.getBalance() - payment.getAmount();
            studentDAO.updateBalance(student.getId(), newBalance);
        }
    }

    /**
     * Gère les paiements partiels (montant < montant attendu)
     */
    public void createPartialPayment(int studentId, double partialAmount, String method, String notes)
            throws SQLException, ValidationException {
        Student student = studentDAO.findById(studentId);
        if (student == null) {
            throw new ValidationException("Étudiant non trouvé");
        }

        if (partialAmount <= 0) {
            throw new ValidationException("Le montant doit être positif");
        }

        if (partialAmount > student.getBalance()) {
            throw new ValidationException("Le montant partiel dépasse le solde dû");
        }

        Payment payment = new Payment();
        payment.setStudentId(studentId);
        payment.setAmount(partialAmount);
        payment.setPaymentMethod(method);
        payment.setStatus("EN_ATTENTE");
        payment.setNotes("Paiement partiel - " + notes);

        createPayment(payment);
    }

    // ========== ANNULATION & REVERSAL ==========

    /**
     * Annule un paiement en attente
     */
    public void cancelPayment(int paymentId, String reason) throws SQLException, ValidationException {
        Payment payment = paymentDAO.findById(paymentId);
        if (payment == null) {
            throw new ValidationException("Paiement non trouvé");
        }

        if (!"EN_ATTENTE".equals(payment.getStatus())) {
            throw new ValidationException("Seuls les paiements en attente peuvent être annulés");
        }

        payment.setStatus("ANNULE");
        payment.setNotes(reason);
        paymentDAO.update(payment);
    }

    /**
     * Inverse un paiement validé (reversal/remboursement)
     */
    public void reversalPayment(int paymentId, String reason, String authorizedBy)
            throws SQLException, ValidationException {
        Payment payment = paymentDAO.findById(paymentId);
        if (payment == null) {
            throw new ValidationException("Paiement non trouvé");
        }

        if (!"VALIDE".equals(payment.getStatus())) {
            throw new ValidationException("Seuls les paiements validés peuvent être inversés");
        }

        // Créer un paiement négatif
        Payment reversal = new Payment();
        reversal.setStudentId(payment.getStudentId());
        reversal.setAmount(-payment.getAmount());
        reversal.setPaymentMethod(payment.getPaymentMethod());
        reversal.setStatus("VALIDE");
        reversal.setValidatedBy(authorizedBy);
        reversal.setValidatedAt(LocalDateTime.now());
        reversal.setNotes("REVERSAL: " + reason + " [Original: " + payment.getReceiptNumber() + "]");

        paymentDAO.create(reversal);

        // Mettre à jour le solde de l'étudiant
        Student student = studentDAO.findById(payment.getStudentId());
        if (student != null) {
            double newBalance = student.getBalance() + payment.getAmount();
            studentDAO.updateBalance(student.getId(), newBalance);
        }
    }

    /**
     * Supprime un paiement (suppression logique)
     */
    public void deletePayment(int paymentId) throws SQLException, ValidationException {
        Payment payment = paymentDAO.findById(paymentId);
        if (payment == null) {
            throw new ValidationException("Paiement non trouvé");
        }

        paymentDAO.delete(paymentId);
    }

    // ========== RECHERCHE & FILTRAGE ==========

    /**
     * Recherche les paiements en attente
     */
    public List<Payment> findOverduePayments(LocalDate beforeDate) throws SQLException {
        List<Student> overdueStudents = studentDAO.findOverdueStudents(beforeDate);
        return overdueStudents.stream()
            .map(student -> {
                try {
                    return paymentDAO.findByStudentId(student.getId()).stream()
                        .filter(p -> "EN_ATTENTE".equals(p.getStatus()))
                        .collect(Collectors.toList());
                } catch (SQLException e) {
                    return List.<Payment>of();
                }
            })
            .flatMap(List::stream)
            .collect(Collectors.toList());
    }

    /**
     * Recherche avancée avec plusieurs critères
     */
    public List<Payment> advancedSearch(String searchTerm, String status, String method,
                                        LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Payment> results = paymentDAO.findAll();

        // Filtrer par statut
        if (status != null && !status.isEmpty() && !"Tous".equals(status)) {
            results = results.stream()
                .filter(p -> status.equals(p.getStatus()))
                .collect(Collectors.toList());
        }

        // Filtrer par méthode
        if (method != null && !method.isEmpty() && !"Toutes".equals(method)) {
            results = results.stream()
                .filter(p -> method.equals(p.getPaymentMethod()))
                .collect(Collectors.toList());
        }

        // Filtrer par dates
        if (startDate != null && endDate != null) {
            results = results.stream()
                .filter(p -> !p.getPaymentDate().isBefore(startDate) &&
                           !p.getPaymentDate().isAfter(endDate))
                .collect(Collectors.toList());
        }

        // Recherche par texte (numéro reçu ou ID étudiant)
        if (searchTerm != null && !searchTerm.isEmpty()) {
            final String search = searchTerm.toLowerCase();
            results = results.stream()
                .filter(p -> p.getReceiptNumber().toLowerCase().contains(search) ||
                           String.valueOf(p.getStudentId()).contains(search))
                .collect(Collectors.toList());
        }

        return results;
    }

    /**
     * Retourne l'historique des paiements d'un étudiant
     */
    public List<Payment> getStudentPaymentHistory(int studentId) throws SQLException {
        return paymentDAO.findByStudentId(studentId);
    }

    // ========== STATISTIQUES & RAPPORTS ==========

    /**
     * Récupère le total des paiements par méthode
     */
    public PaymentStatistics getPaymentStatistics(LocalDate startDate, LocalDate endDate)
            throws SQLException {
        List<Payment> payments = paymentDAO.findByDateRange(startDate, endDate).stream()
            .filter(p -> "VALIDE".equals(p.getStatus()))
            .collect(Collectors.toList());

        double total = payments.stream()
            .mapToDouble(Payment::getAmount)
            .sum();

        double cash = payments.stream()
            .filter(p -> "ESPECES".equals(p.getPaymentMethod()))
            .mapToDouble(Payment::getAmount)
            .sum();

        double transfer = payments.stream()
            .filter(p -> "VIREMENT".equals(p.getPaymentMethod()))
            .mapToDouble(Payment::getAmount)
            .sum();

        double mobile = payments.stream()
            .filter(p -> "MOBILE_MONEY".equals(p.getPaymentMethod()))
            .mapToDouble(Payment::getAmount)
            .sum();

        double card = payments.stream()
            .filter(p -> "CARTE".equals(p.getPaymentMethod()))
            .mapToDouble(Payment::getAmount)
            .sum();

        return new PaymentStatistics(total, cash, transfer, mobile, card, payments.size());
    }

    /**
     * Réconciliation bancaire
     */
    public ReconciliationReport generateReconciliation(LocalDate date, String bankTotal)
            throws SQLException, NumberFormatException {
        List<Payment> dailyPayments = paymentDAO.findByDateRange(date, date).stream()
            .filter(p -> "VALIDE".equals(p.getStatus()))
            .collect(Collectors.toList());

        double systemTotal = dailyPayments.stream()
            .mapToDouble(Payment::getAmount)
            .sum();

        double bankAmount = Double.parseDouble(bankTotal);
        double variance = systemTotal - bankAmount;

        return new ReconciliationReport(date, dailyPayments, systemTotal, bankAmount, variance);
    }

    // ========== VALIDATIONS ==========

    private void validatePayment(Payment payment) throws ValidationException {
        if (payment.getStudentId() <= 0) {
            throw new ValidationException("ID étudiant invalide");
        }

        if (payment.getAmount() <= 0) {
            throw new ValidationException("Le montant doit être positif");
        }

        if (payment.getPaymentMethod() == null || payment.getPaymentMethod().isEmpty()) {
            throw new ValidationException("Méthode de paiement requise");
        }

        try {
            Student student = studentDAO.findById(payment.getStudentId());
            if (student == null) {
                throw new ValidationException("Étudiant non trouvé");
            }

            // Règle métier : un étudiant ne peut pas payer au-delà de ses frais annuels
            // totalAmount = frais annuels pour l'année académique, paidAmount = déjà payé
            double totalAnnualFee = student.getTotalAmount();
            double alreadyPaid = student.getPaidAmount();
            double newTotalPaid = alreadyPaid + payment.getAmount();

            // Si les frais annuels sont définis (> 0), on empêche tout dépassement
            if (totalAnnualFee > 0 && newTotalPaid - totalAnnualFee > 0.0001) {
                throw new ValidationException(
                        "Le montant cumulé des paiements (" + String.format("%.2f", newTotalPaid) +
                        " FCFA) dépasse les frais annuels de l'étudiant (" +
                        String.format("%.2f", totalAnnualFee) + " FCFA)."
                );
            }

        } catch (SQLException e) {
            throw new ValidationException("Erreur lors de la vérification de l'étudiant");
        }
    }

    // ========== CLASSES DE SUPPORT ==========

    public static class ValidationException extends Exception {
        public ValidationException(String message) {
            super(message);
        }
    }

    public static class PaymentStatistics {
        public final double total;
        public final double cash;
        public final double transfer;
        public final double mobile;
        public final double card;
        public final int count;

        public PaymentStatistics(double total, double cash, double transfer,
                                double mobile, double card, int count) {
            this.total = total;
            this.cash = cash;
            this.transfer = transfer;
            this.mobile = mobile;
            this.card = card;
            this.count = count;
        }
    }

    public static class ReconciliationReport {
        public final LocalDate date;
        public final List<Payment> payments;
        public final double systemTotal;
        public final double bankTotal;
        public final double variance;
        public final boolean isMatched;

        public ReconciliationReport(LocalDate date, List<Payment> payments,
                                   double systemTotal, double bankTotal, double variance) {
            this.date = date;
            this.payments = payments;
            this.systemTotal = systemTotal;
            this.bankTotal = bankTotal;
            this.variance = variance;
            this.isMatched = Math.abs(variance) < 0.01; // Tolérance de 0.01 FCFA
        }
    }
}
