package com.unipay.service;

import com.unipay.model.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Service pour exporter les rapports en Excel
 */
public class ExcelExporter {

    public ExcelExporter() {
    }

    /**
     * Exporte un rapport en Excel
     */
    public void exportReport(ReportData report, String filePath) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(report.getReportType());

        // Styles
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dateStyle = createDateStyle(workbook);
        CellStyle numberStyle = createNumberStyle(workbook);
        CellStyle titleStyle = createTitleStyle(workbook);

        int rowNum = 0;

        // Titre
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(report.getTitle());
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 5));

        // Informations
        rowNum++; // Ligne vide
        Row infoRow = sheet.createRow(rowNum++);
        infoRow.createCell(0).setCellValue("Description: " + report.getDescription());
        
        Row dateRow = sheet.createRow(rowNum++);
        dateRow.createCell(0).setCellValue("Du " + report.getStartDate() + " au " + report.getEndDate());

        Row genRow = sheet.createRow(rowNum++);
        genRow.createCell(0).setCellValue("Généré le " + LocalDate.now());

        rowNum++; // Ligne vide

        // Contenu basé sur le type de rapport
        switch(report.getReportType()) {
            case "PAYMENT_BY_DATE":
            case "PAYMENT_BY_STUDENT":
            case "PAYMENT_BY_CLASS":
            case "UNPAID":
                rowNum = writePaymentData(sheet, report, rowNum, headerStyle, dateStyle, numberStyle);
                break;
            case "PAYMENT_BY_METHOD":
            case "PAYMENT_BY_PERIOD":
            case "PAYMENT_RATE":
                rowNum = writeStatisticData(sheet, report, rowNum, headerStyle, numberStyle);
                break;
            case "OVERDUE_STUDENTS":
                rowNum = writeOverdueData(sheet, report, rowNum, headerStyle, numberStyle);
                break;
        }

        // Ajuster la largeur des colonnes
        for (int i = 0; i < 5; i++) {
            sheet.autoSizeColumn(i);
        }

        // Sauvegarder
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            workbook.write(fos);
        }
        workbook.close();
    }

    private int writePaymentData(Sheet sheet, ReportData report, int rowNum, 
                                 CellStyle headerStyle, CellStyle dateStyle, CellStyle numberStyle) {
        // En-têtes
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"Date", "Étudiant", "Classe", "Montant", "Méthode", "N° Reçu"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Données
        double totalAmount = 0;
        for (Object obj : report.getData()) {
            if (obj instanceof PaymentReportRecord) {
                PaymentReportRecord record = (PaymentReportRecord) obj;
                Row row = sheet.createRow(rowNum++);

                Cell dateCell = row.createCell(0);
                dateCell.setCellValue(record.getPaymentDate().toString());
                dateCell.setCellStyle(dateStyle);

                row.createCell(1).setCellValue(record.getStudentName());
                row.createCell(2).setCellValue(record.getClassName());

                Cell amountCell = row.createCell(3);
                amountCell.setCellValue(record.getAmount());
                amountCell.setCellStyle(numberStyle);

                row.createCell(4).setCellValue(record.getPaymentMethod());
                row.createCell(5).setCellValue(record.getReceiptNumber() != null ? record.getReceiptNumber() : "");

                totalAmount += record.getAmount();
            }
        }

        // Total
        rowNum++;
        Row totalRow = sheet.createRow(rowNum++);
        totalRow.createCell(2).setCellValue("TOTAL:");
        Cell totalCell = totalRow.createCell(3);
        totalCell.setCellValue(totalAmount);
        totalCell.setCellStyle(numberStyle);

        return rowNum;
    }

    private int writeStatisticData(Sheet sheet, ReportData report, int rowNum,
                                  CellStyle headerStyle, CellStyle numberStyle) {
        // En-têtes
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"Libellé", "Montant", "Taux %", "Étudiants", "Impayés"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Données
        double totalAmount = 0;
        for (Object obj : report.getData()) {
            if (obj instanceof PaymentStatistic) {
                PaymentStatistic stat = (PaymentStatistic) obj;
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(stat.getLabel());

                Cell amountCell = row.createCell(1);
                amountCell.setCellValue(stat.getTotalPaid());
                amountCell.setCellStyle(numberStyle);

                Cell rateCell = row.createCell(2);
                rateCell.setCellValue(stat.getPaymentRate());
                rateCell.setCellStyle(numberStyle);

                row.createCell(3).setCellValue(stat.getTotalStudents());
                row.createCell(4).setCellValue(stat.getUnpaidStudents());

                totalAmount += stat.getTotalPaid();
            }
        }

        // Total
        rowNum++;
        Row totalRow = sheet.createRow(rowNum++);
        totalRow.createCell(0).setCellValue("TOTAL:");
        Cell totalCell = totalRow.createCell(1);
        totalCell.setCellValue(totalAmount);
        totalCell.setCellStyle(numberStyle);

        return rowNum;
    }

    private int writeOverdueData(Sheet sheet, ReportData report, int rowNum,
                                CellStyle headerStyle, CellStyle numberStyle) {
        // En-têtes
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"Étudiant", "Classe", "Dû", "Payé", "Solde", "Retard (j)", "Taux %"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Données
        for (Object obj : report.getData()) {
            if (obj instanceof StudentOverdueRecord) {
                StudentOverdueRecord record = (StudentOverdueRecord) obj;
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(record.getStudentName());
                row.createCell(1).setCellValue(record.getClassName());

                Cell dueCell = row.createCell(2);
                dueCell.setCellValue(record.getDueAmount());
                dueCell.setCellStyle(numberStyle);

                Cell paidCell = row.createCell(3);
                paidCell.setCellValue(record.getPaidAmount());
                paidCell.setCellStyle(numberStyle);

                Cell balanceCell = row.createCell(4);
                balanceCell.setCellValue(record.getPendingAmount());
                balanceCell.setCellStyle(numberStyle);

                row.createCell(5).setCellValue(record.getDaysOverdue());

                Cell rateCell = row.createCell(6);
                rateCell.setCellValue(record.getPaymentRate());
                rateCell.setCellStyle(numberStyle);
            }
        }

        return rowNum;
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createNumberStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));
        style.setAlignment(HorizontalAlignment.RIGHT);
        return style;
    }

    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }
}
