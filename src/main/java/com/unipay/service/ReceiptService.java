package com.unipay.service;

import com.unipay.model.Payment;
import com.unipay.model.Student;
import com.unipay.model.Class;
import com.unipay.dao.StudentDAO;
import com.unipay.dao.ClassDAO;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Service pour générer les reçus et rapports en format texte/HTML
 * Utilise un format HTML que l'utilisateur peut imprimer en PDF via navigateur
 */
public class ReceiptService {
    private final StudentDAO studentDAO;
    private final ClassDAO classDAO;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter PERIOD_FORMAT =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH);

    public ReceiptService() {
        this.studentDAO = new StudentDAO();
        this.classDAO = new ClassDAO();
    }

    /**
     * Génère un reçu de paiement au format HTML
     */
    public String generateReceiptHTML(Payment payment) throws Exception {
        if (payment == null) {
            throw new IllegalArgumentException("Le paiement ne peut pas être null");
        }

        Student student = null;
        try {
            student = studentDAO.findById(payment.getStudentId());
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération de l'étudiant: " + e.getMessage());
        }

        if (student == null) {
            throw new IllegalArgumentException("Étudiant non trouvé pour l'ID: " + payment.getStudentId());
        }

        Class clazz = null;
        try {
            clazz = classDAO.findById(student.getClassId());
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération de la classe: " + e.getMessage());
            // on continue sans classe
        }

        String classLabel;
        if (clazz != null) {
            StringBuilder sb = new StringBuilder();
            if (clazz.getName() != null && !clazz.getName().isBlank()) {
                sb.append(clazz.getName());
            }
            if (clazz.getDepartment() != null && !clazz.getDepartment().isBlank()) {
                if (sb.length() > 0) {
                    sb.append(" - ");
                }
                sb.append(clazz.getDepartment());
            }
            classLabel = sb.length() > 0 ? sb.toString() : "Classe " + student.getClassId();
        } else {
            classLabel = "Classe " + student.getClassId();
        }

        String periodLabel;
        if (payment.getPeriod() != null && !payment.getPeriod().isBlank()) {
            periodLabel = payment.getPeriod();
        } else if (payment.getPaymentDate() != null) {
            try {
                periodLabel = payment.getPaymentDate().format(PERIOD_FORMAT);
            } catch (Exception e) {
                periodLabel = payment.getPaymentDate().format(DATE_FORMAT);
            }
        } else {
            periodLabel = "N/A";
        }

        String receiptNumber = payment.getReceiptNumber() != null ? payment.getReceiptNumber() : "N/A";
        String paymentDateStr = payment.getPaymentDate() != null ?
                payment.getPaymentDate().format(DATE_FORMAT) : LocalDate.now().format(DATE_FORMAT);
        String timeStr = payment.getCreatedAt() != null ?
                payment.getCreatedAt().format(DateTimeFormatter.ofPattern("HH:mm:ss")) : "N/A";
        String studentName = student.getFirstName() + " " + student.getLastName();
        String matricule = student.getMatricule() != null ? student.getMatricule() : "N/A";
        String paymentMethod = formatPaymentMethod(payment.getPaymentMethod());
        String notes = payment.getNotes() != null && !payment.getNotes().isEmpty() ?
                "<p><strong>Notes:</strong> " + escapeHtml(payment.getNotes()) + "</p>" : "";

        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Reçu %s</title>
                <style>
                    body { font-family: Arial, sans-serif; margin: 20px; }
                    .receipt { max-width: 400px; border: 1px solid #ccc; padding: 20px; }
                    .header { text-align: center; border-bottom: 2px solid #333; padding-bottom: 10px; }
                    .title { font-size: 20px; font-weight: bold; margin-bottom: 5px; }
                    .subtitle { font-size: 12px; color: #666; }
                    .receipt-number { text-align: center; font-size: 16px; font-weight: bold; margin: 10px 0; }
                    .receipt-number .label { font-size: 11px; color: #666; }
                    table { width: 100%%; margin: 15px 0; font-size: 13px; }
                    td { padding: 5px 0; }
                    td.label { font-weight: bold; width: 40%%; }
                    td.value { text-align: right; }
                    .total-line { border-top: 2px solid #333; border-bottom: 2px solid #333; padding: 10px 0; font-weight: bold; font-size: 16px; }
                    .footer { text-align: center; margin-top: 20px; font-size: 11px; color: #666; }
                    .status { text-align: center; padding: 10px; margin: 10px 0; border-radius: 5px; }
                    .status.validated { background-color: #d4edda; color: #155724; }
                    .status.pending { background-color: #fff3cd; color: #856404; }
                    @media print { body { margin: 0; } }
                </style>
            </head>
            <body>
                <div class="receipt">
                    <div class="header">
                        <div class="title">UniPay Gestion</div>
                        <div class="subtitle">Système de Gestion des Paiements</div>
                    </div>
                    
                    <div class="receipt-number">
                        <div class="label">N° Reçu</div>
                        <div>%s</div>
                    </div>
                    
                    <table>
                        <tr>
                            <td class="label">Date:</td>
                            <td class="value">%s</td>
                        </tr>
                        <tr>
                            <td class="label">Heure:</td>
                            <td class="value">%s</td>
                        </tr>
                    </table>
                    
                    <hr style="border: none; border-top: 1px solid #ddd;">
                    
                    <table>
                        <tr>
                            <td class="label">Étudiant:</td>
                            <td class="value">%s</td>
                        </tr>
                        <tr>
                            <td class="label">Matricule:</td>
                            <td class="value">%s</td>
                        </tr>
                        <tr>
                            <td class="label">Classe:</td>
                            <td class="value">%s</td>
                        </tr>
                    </table>
                    
                    <hr style="border: none; border-top: 1px solid #ddd;">
                    
                    <table>
                        <tr>
                            <td class="label">Montant:</td>
                            <td class="value">%.2f FCFA</td>
                        </tr>
                        <tr>
                            <td class="label">Méthode:</td>
                            <td class="value">%s</td>
                        </tr>
                        <tr>
                            <td class="label">Période payée:</td>
                            <td class="value">%s</td>
                        </tr>
                    </table>
                    
                    <table>
                        <tr class="total-line">
                            <td class="label">TOTAL:</td>
                            <td class="value">%.2f FCFA</td>
                        </tr>
                    </table>
                    
                    %s
                    
                    %s
                    
                    <div class="footer">
                        <p>Merci pour votre paiement</p>
                        <p>Conservez ce reçu comme justificatif</p>
                        <p style="margin-top: 20px;">Imprimé le %s</p>
                    </div>
                </div>
            </body>
            </html>
            """,
                receiptNumber,
                receiptNumber,
                paymentDateStr,
                timeStr,
                studentName,
                matricule,
                classLabel,
                payment.getAmount(),
                paymentMethod,
                periodLabel,
                payment.getAmount(),
                generateStatusSection(payment),
                notes,
                LocalDate.now().format(DATE_FORMAT)
        );
    }

    /**
     * Génère un rapport journalier des paiements
     */
    public String generateDailyReportHTML(List<Payment> payments, LocalDate date) {
        if (payments == null || date == null) {
            return "";
        }

        double total = payments.stream()
                .filter(p -> p != null && "VALIDE".equals(p.getStatus()))
                .mapToDouble(Payment::getAmount)
                .sum();

        long count = payments.stream()
                .filter(p -> p != null && "VALIDE".equals(p.getStatus()))
                .count();

        StringBuilder tableRows = new StringBuilder();
        for (Payment p : payments) {
            if (p != null && "VALIDE".equals(p.getStatus())) {
                try {
                    Student student = studentDAO.findById(p.getStudentId());
                    String studentName = student != null ?
                            student.getFirstName() + " " + student.getLastName() : "Inconnu";

                    tableRows.append(String.format("""
                        <tr>
                            <td>%s</td>
                            <td>%s</td>
                            <td>%s</td>
                            <td style="text-align: right;">%.2f FCFA</td>
                            <td>%s</td>
                        </tr>
                        """,
                            p.getReceiptNumber() != null ? p.getReceiptNumber() : "N/A",
                            studentName,
                            formatPaymentMethod(p.getPaymentMethod()),
                            p.getAmount(),
                            p.getPaymentDate() != null ? p.getPaymentDate().format(DATE_FORMAT) : "N/A"
                    ));
                } catch (Exception e) {
                    System.err.println("Erreur lors du traitement du paiement: " + e.getMessage());
                }
            }
        }

        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Rapport Journalier</title>
                <style>
                    body { font-family: Arial, sans-serif; margin: 20px; }
                    h1 { color: #333; }
                    .summary { background-color: #f5f5f5; padding: 15px; border-radius: 5px; margin: 15px 0; }
                    table { width: 100%%; border-collapse: collapse; margin-top: 20px; }
                    th, td { padding: 10px; text-align: left; border-bottom: 1px solid #ddd; }
                    th { background-color: #4CAF50; color: white; }
                    tr:hover { background-color: #f5f5f5; }
                    .total-row { font-weight: bold; background-color: #e8f5e9; }
                    @media print { body { margin: 0; } }
                </style>
            </head>
            <body>
                <h1>Rapport Journalier des Paiements</h1>
                <p><strong>Date:</strong> %s</p>
                
                <div class="summary">
                    <p><strong>Paiements validés:</strong> %d</p>
                    <p><strong>Montant total:</strong> %.2f FCFA</p>
                </div>
                
                <table>
                    <thead>
                        <tr>
                            <th>N° Reçu</th>
                            <th>Étudiant</th>
                            <th>Méthode</th>
                            <th>Montant</th>
                            <th>Date</th>
                        </tr>
                    </thead>
                    <tbody>
                        %s
                        <tr class="total-row">
                            <td colspan="3">TOTAL</td>
                            <td style="text-align: right;">%.2f FCFA</td>
                            <td></td>
                        </tr>
                    </tbody>
                </table>
                
                <p style="margin-top: 30px; font-size: 12px; color: #666;">
                    Rapport généré le %s
                </p>
            </body>
            </html>
            """,
                date.format(DATE_FORMAT),
                count,
                total,
                tableRows.toString(),
                total,
                LocalDate.now().format(DATE_FORMAT)
        );
    }

    /**
     * Exporte un rapport au format HTML et le sauvegarde
     */
    public String exportReceiptToHTML(Payment payment, String outputPath) throws Exception {
        if (payment == null) {
            throw new IllegalArgumentException("Le paiement ne peut pas être null");
        }
        if (outputPath == null || outputPath.isBlank()) {
            throw new IllegalArgumentException("Le chemin de sortie ne peut pas être vide");
        }

        // Créer le répertoire si nécessaire
        File directory = new File(outputPath);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (!created) {
                throw new IOException("Impossible de créer le répertoire: " + outputPath);
            }
        }

        String html = generateReceiptHTML(payment);
        String receiptNumber = payment.getReceiptNumber() != null ?
                payment.getReceiptNumber().replaceAll("[^a-zA-Z0-9-_]", "_") : "RECU";
        String filePath = outputPath + File.separator + receiptNumber + ".html";

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(html);
        } catch (IOException e) {
            throw new IOException("Erreur lors de l'écriture du fichier: " + e.getMessage(), e);
        }

        return filePath;
    }

    /**
     * Exporte un reçu de paiement au format HTML vers un chemin complet choisi
     * (fichier précis). Si l'extension n'est pas .html, elle est ajoutée.
     */
    public String exportReceiptToHTMLAtPath(Payment payment, String filePath) throws Exception {
        if (payment == null) {
            throw new IllegalArgumentException("Le paiement ne peut pas être null");
        }
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Le chemin du fichier ne peut pas être vide");
        }

        String html = generateReceiptHTML(payment);

        if (!filePath.toLowerCase().endsWith(".html")) {
            filePath = filePath + ".html";
        }

        // Créer le répertoire parent si nécessaire
        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            boolean created = parentDir.mkdirs();
            if (!created) {
                throw new IOException("Impossible de créer le répertoire parent: " + parentDir.getAbsolutePath());
            }
        }

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(html);
        } catch (IOException e) {
            throw new IOException("Erreur lors de l'écriture du fichier: " + e.getMessage(), e);
        }

        return filePath;
    }

    /**
     * Exporte un rapport journalier au format HTML
     */
    public String exportDailyReportToHTML(List<Payment> payments, LocalDate date, String outputPath)
            throws IOException {
        if (payments == null || date == null) {
            throw new IllegalArgumentException("Les paiements et la date ne peuvent pas être null");
        }
        if (outputPath == null || outputPath.isBlank()) {
            throw new IllegalArgumentException("Le chemin de sortie ne peut pas être vide");
        }

        // Créer le répertoire si nécessaire
        File directory = new File(outputPath);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (!created) {
                throw new IOException("Impossible de créer le répertoire: " + outputPath);
            }
        }

        String html = generateDailyReportHTML(payments, date);
        String filename = "Rapport_" + date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".html";
        String filePath = outputPath + File.separator + filename;

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(html);
        } catch (IOException e) {
            throw new IOException("Erreur lors de l'écriture du fichier: " + e.getMessage(), e);
        }

        return filePath;
    }

    // ========== MÉTHODES PRIVÉES ==========

    private String generateStatusSection(Payment payment) {
        if (payment == null) {
            return "";
        }

        if ("VALIDE".equals(payment.getStatus())) {
            String validatedDate = payment.getValidatedAt() != null ?
                    "le " + payment.getValidatedAt().format(
                            DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")) : "";

            return String.format("""
                <div class="status validated">
                    ✓ Paiement validé
                    %s
                </div>
                """, validatedDate);
        } else if ("EN_ATTENTE".equals(payment.getStatus())) {
            return "<div class=\"status pending\">⏳ En attente de validation</div>";
        } else if ("ANNULE".equals(payment.getStatus())) {
            return "<div class=\"status pending\">❌ Paiement annulé</div>";
        }
        return "";
    }

    private String formatPaymentMethod(String method) {
        if (method == null) {
            return "Non spécifié";
        }

        return switch (method) {
            case "ESPECES" -> "Espèces";
            case "VIREMENT" -> "Virement bancaire";
            case "MOBILE_MONEY" -> "Paiement mobile";
            case "CARTE" -> "Carte bancaire";
            default -> method;
        };
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}