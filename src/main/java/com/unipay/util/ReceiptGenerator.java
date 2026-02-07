package com.unipay.util;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Utilitaire pour générer des numéros de reçus uniques
 * Format: REC-YYYYMM-0001 (par mois)
 */
public class ReceiptGenerator {
    private static final String PREFIX = "REC";
    private static YearMonth lastMonth = YearMonth.now();
    private static AtomicInteger counter = new AtomicInteger(0);

    /**
     * Génère un numéro de reçu unique
     * Format: REC-202601-0001
     */
    public static synchronized String generateReceiptNumber() {
        YearMonth currentMonth = YearMonth.now();
        
        // Réinitialiser le compteur si changement de mois
        if (!currentMonth.equals(lastMonth)) {
            lastMonth = currentMonth;
            counter.set(0);
        }
        
        int nextNumber = counter.incrementAndGet();
        return String.format("%s-%s-%04d", PREFIX, currentMonth, nextNumber);
    }

    /**
     * Génère un numéro de reçu pour une date spécifique
     */
    public static String generateReceiptNumber(LocalDate date) {
        YearMonth month = YearMonth.from(date);
        int nextNumber = counter.incrementAndGet();
        return String.format("%s-%s-%04d", PREFIX, month, nextNumber);
    }

    /**
     * Réinitialise le compteur (utile pour les tests)
     */
    public static synchronized void reset() {
        counter.set(0);
        lastMonth = YearMonth.now();
    }

    /**
     * Extrait le mois du numéro de reçu
     */
    public static YearMonth extractMonth(String receiptNumber) {
        // Format: REC-202601-0001
        String[] parts = receiptNumber.split("-");
        if (parts.length >= 2) {
            return YearMonth.parse(parts[1]);
        }
        return null;
    }

    /**
     * Extrait le numéro d'ordre du reçu
     */
    public static int extractSequence(String receiptNumber) {
        String[] parts = receiptNumber.split("-");
        if (parts.length >= 3) {
            return Integer.parseInt(parts[2]);
        }
        return 0;
    }

    /**
     * Valide le format du numéro de reçu
     */
    public static boolean isValid(String receiptNumber) {
        if (receiptNumber == null || !receiptNumber.startsWith(PREFIX)) {
            return false;
        }
        String[] parts = receiptNumber.split("-");
        if (parts.length != 3) {
            return false;
        }
        try {
            YearMonth.parse(parts[1]);
            Integer.parseInt(parts[2]);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
