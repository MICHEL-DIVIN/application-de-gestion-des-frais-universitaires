package com.unipay.service;

import com.unipay.model.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service pour exporter les rapports en PDF
 */
public class PDFExporter {
    private static final float MARGIN = 50;
    private static final float PAGE_WIDTH = PDRectangle.A4.getWidth();
    private static final float PAGE_HEIGHT = PDRectangle.A4.getHeight();
    private static final float CONTENT_WIDTH = PAGE_WIDTH - (2 * MARGIN);
    private float currentY = PAGE_HEIGHT - MARGIN;

    private PDDocument document;
    private PDPage page;
    private PDPageContentStream contentStream;

    public PDFExporter() {
        this.document = new PDDocument();
    }

    /**
     * Exporte un rapport en PDF
     */
    public void exportReport(ReportData report, String filePath) throws IOException {
        addNewPage();

        // En-tête
        drawHeader(report);

        // Contenu
        drawReportContent(report);

        // Pied de page
        drawFooter();

        // Sauvegarder
        document.save(filePath);
        document.close();
    }

    private void addNewPage() throws IOException {
        if (contentStream != null) {
            contentStream.close();
        }
        page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        contentStream = new PDPageContentStream(document, page);
        currentY = PAGE_HEIGHT - MARGIN;
    }

    private void drawHeader(ReportData report) throws IOException {
        PDFont boldFont = PDType1Font.HELVETICA_BOLD;
        PDFont regularFont = PDType1Font.HELVETICA;

        // Titre
        drawText(report.getTitle(), boldFont, 16, MARGIN, currentY);
        currentY -= 20;

        // Description
        drawText(report.getDescription(), regularFont, 10, MARGIN, currentY);
        currentY -= 15;

        // Dates
        String dateRange = "Du " + report.getStartDate() + " au " + report.getEndDate();
        drawText(dateRange, regularFont, 9, MARGIN, currentY);
        currentY -= 15;

        // Date de génération
        String generated = "Généré le " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        drawText(generated, regularFont, 9, MARGIN, currentY);
        currentY -= 20;

        // Ligne séparatrice
        drawHorizontalLine();
    }

    private void drawReportContent(ReportData report) throws IOException {
        PDFont regularFont = PDType1Font.HELVETICA;
        
        switch(report.getReportType()) {
            case "PAYMENT_BY_DATE":
            case "PAYMENT_BY_STUDENT":
            case "PAYMENT_BY_CLASS":
            case "UNPAID":
                drawPaymentTable(report);
                break;
            case "PAYMENT_BY_METHOD":
            case "PAYMENT_BY_PERIOD":
            case "PAYMENT_RATE":
                drawStatisticTable(report);
                break;
            case "OVERDUE_STUDENTS":
                drawOverdueTable(report);
                break;
            default:
                drawText("Contenu du rapport", regularFont, 10, MARGIN, currentY);
        }
    }

    private void drawPaymentTable(ReportData report) throws IOException {
        PDFont boldFont = PDType1Font.HELVETICA_BOLD;
        PDFont regularFont = PDType1Font.HELVETICA;

        // En-têtes
        float[] columnWidths = {CONTENT_WIDTH * 0.2f, CONTENT_WIDTH * 0.25f, CONTENT_WIDTH * 0.2f, CONTENT_WIDTH * 0.2f, CONTENT_WIDTH * 0.15f};
        drawTableRow(new String[]{"Date", "Étudiant", "Classe", "Montant", "Méthode"}, boldFont, columnWidths);
        currentY -= 15;
        drawHorizontalLine();

        // Données
        int count = 0;
        for (Object obj : report.getData()) {
            if (obj instanceof PaymentReportRecord) {
                PaymentReportRecord record = (PaymentReportRecord) obj;
                String[] rowData = {
                    record.getPaymentDate().toString(),
                    record.getStudentName(),
                    record.getClassName(),
                    String.format("%.2f", record.getAmount()),
                    record.getPaymentMethod()
                };
                drawTableRow(rowData, regularFont, columnWidths);
                currentY -= 12;
                count++;

                if (count % 20 == 0) {
                    addNewPage();
                }
            }
        }

        // Total
        currentY -= 10;
        drawHorizontalLine();
        drawText("Total: " + String.format("%.2f", report.getTotalAmount()) + " DA", boldFont, 11, MARGIN, currentY);
    }

    private void drawStatisticTable(ReportData report) throws IOException {
        PDFont boldFont = PDType1Font.HELVETICA_BOLD;
        PDFont regularFont = PDType1Font.HELVETICA;

        // En-têtes
        float[] columnWidths = {CONTENT_WIDTH * 0.5f, CONTENT_WIDTH * 0.25f, CONTENT_WIDTH * 0.25f};
        drawTableRow(new String[]{"Libellé", "Montant", "Pourcentage"}, boldFont, columnWidths);
        currentY -= 15;
        drawHorizontalLine();

        // Données
        double grandTotal = 0;
        for (Object obj : report.getData()) {
            if (obj instanceof PaymentStatistic) {
                PaymentStatistic stat = (PaymentStatistic) obj;
                String[] rowData = {
                    stat.getLabel(),
                    String.format("%.2f", stat.getTotalPaid()),
                    String.format("%.1f%%", stat.getPaymentRate())
                };
                drawTableRow(rowData, regularFont, columnWidths);
                currentY -= 12;
                grandTotal += stat.getTotalPaid();
            }
        }

        // Total
        currentY -= 10;
        drawHorizontalLine();
        drawText("Total: " + String.format("%.2f", grandTotal) + " DA", boldFont, 11, MARGIN, currentY);
    }

    private void drawOverdueTable(ReportData report) throws IOException {
        PDFont boldFont = PDType1Font.HELVETICA_BOLD;
        PDFont regularFont = PDType1Font.HELVETICA;

        // En-têtes
        float[] columnWidths = {CONTENT_WIDTH * 0.25f, CONTENT_WIDTH * 0.25f, CONTENT_WIDTH * 0.2f, CONTENT_WIDTH * 0.15f, CONTENT_WIDTH * 0.15f};
        drawTableRow(new String[]{"Étudiant", "Classe", "Dû", "Payé", "Retard (j)"}, boldFont, columnWidths);
        currentY -= 15;
        drawHorizontalLine();

        // Données
        for (Object obj : report.getData()) {
            if (obj instanceof StudentOverdueRecord) {
                StudentOverdueRecord record = (StudentOverdueRecord) obj;
                String[] rowData = {
                    record.getStudentName(),
                    record.getClassName(),
                    String.format("%.2f", record.getDueAmount()),
                    String.format("%.2f", record.getPaidAmount()),
                    String.valueOf(record.getDaysOverdue())
                };
                drawTableRow(rowData, regularFont, columnWidths);
                currentY -= 12;
            }
        }
    }

    private void drawTableRow(String[] columns, PDFont font, float[] columnWidths) throws IOException {
        float x = MARGIN;
        for (int i = 0; i < columns.length; i++) {
            drawText(columns[i], font, 9, x, currentY);
            x += columnWidths[i];
        }
    }

    private void drawText(String text, PDFont font, float fontSize, float x, float y) throws IOException {
        contentStream.setFont(font, fontSize);
        contentStream.newLineAtOffset(x, y);
        contentStream.showText(text);
        contentStream.newLineAtOffset(-x, -y);
    }

    private void drawHorizontalLine() throws IOException {
        contentStream.setLineWidth(0.5f);
        contentStream.moveTo(MARGIN, currentY);
        contentStream.lineTo(PAGE_WIDTH - MARGIN, currentY);
        contentStream.stroke();
    }

    private void drawFooter() throws IOException {
        PDFont regularFont = PDType1Font.HELVETICA;
        String footer = "UniPay - Système de Gestion des Paiements";
        drawText(footer, regularFont, 8, MARGIN, MARGIN / 2);
    }
}
