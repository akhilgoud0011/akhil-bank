
package com.akhil.banking.pdf;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Component;

import com.akhil.banking.entity.Account;
import com.akhil.banking.entity.Customer;
import com.akhil.banking.entity.Transaction;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

@Component
public class StatementPdfGenerator {

    private static final java.awt.Color NAVY =
            new java.awt.Color(15, 29, 55);

    private static final java.awt.Color GOLD =
            new java.awt.Color(207, 166, 72);

    private static final java.awt.Color LIGHT =
            new java.awt.Color(241, 245, 250);

    public byte[] generateStatement(
            Customer customer,
            Account account,
            List<Transaction> transactions) throws Exception {

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Document document = new Document(
                PageSize.A4, 40, 40, 35, 35);

        PdfWriter.getInstance(document, outputStream);
        document.open();

        Font brandFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 25,
                new java.awt.Color(255, 255, 255));

        Font subtitleFont = FontFactory.getFont(
                FontFactory.HELVETICA, 10,
                new java.awt.Color(220, 225, 235));

        Font sectionFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 12, NAVY);

        Font normalFont = FontFactory.getFont(
                FontFactory.HELVETICA, 10,
                new java.awt.Color(65, 75, 90));

        Font headerFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 9,
                new java.awt.Color(255, 255, 255));

     // PREMIUM TWO-COLUMN BANK HEADER
        PdfPTable banner = new PdfPTable(2);
        banner.setWidthPercentage(100);
        banner.setWidths(new float[]{1.5f, 1f});

        PdfPCell leftCell = new PdfPCell();
        leftCell.setBackgroundColor(NAVY);
        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.setPadding(22);

        Paragraph brand = new Paragraph("AKHIL BANK", brandFont);
        brand.setAlignment(Element.ALIGN_LEFT);
        leftCell.addElement(brand);

        Paragraph tagline = new Paragraph(
                "TRUST  |  SECURITY  |  EXCELLENCE",
                subtitleFont);
        tagline.setAlignment(Element.ALIGN_LEFT);
        leftCell.addElement(tagline);

        PdfPCell rightCell = new PdfPCell();
        rightCell.setBackgroundColor(NAVY);
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setPadding(22);
        rightCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        Font rightTitleFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 12, GOLD);

        Font rightTextFont = FontFactory.getFont(
                FontFactory.HELVETICA, 9,
                new java.awt.Color(220, 225, 235));

        Paragraph statementTitle = new Paragraph(
                "ACCOUNT STATEMENT", rightTitleFont);
        statementTitle.setAlignment(Element.ALIGN_RIGHT);
        rightCell.addElement(statementTitle);
        Paragraph statementDate = new Paragraph(
                "OFFICIAL TRANSACTION SUMMARY\n" +
                "Generated: " +
                new SimpleDateFormat("dd MMM yyyy, hh:mm:ss a").format(new Date()),
                rightTextFont);
        statementDate.setAlignment(Element.ALIGN_RIGHT);
        rightCell.addElement(statementDate);

        banner.addCell(leftCell);
        banner.addCell(rightCell);

        document.add(banner);
        // CUSTOMER INFORMATION
        PdfPTable customerTable = new PdfPTable(2);
        customerTable.setWidthPercentage(100);
        customerTable.setWidths(new float[]{1, 1});

        addInfoCell(customerTable,
                "CUSTOMER NAME",
                customer.getFullName());

        addInfoCell(customerTable,
                "ACCOUNT NUMBER",
                account.getAccountNumber());

        addInfoCell(customerTable,
                "ACCOUNT TYPE",
                account.getAccountType());

        addInfoCell(customerTable,
                "ACCOUNT STATUS",
                "ACTIVE");

        document.add(customerTable);

        document.add(new Paragraph(" "));

        // TOTAL CALCULATIONS
        BigDecimal deposits = BigDecimal.ZERO;
        BigDecimal withdrawals = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            if ("DEPOSIT".equalsIgnoreCase(
                    transaction.getTransactionType())) {

                deposits = deposits.add(transaction.getAmount());

            } else if ("WITHDRAWAL".equalsIgnoreCase(
                    transaction.getTransactionType())) {

                withdrawals = withdrawals.add(transaction.getAmount());
            }
        }

        // SUMMARY CARDS
        PdfPTable summary = new PdfPTable(3);
        summary.setWidthPercentage(100);
        summary.setWidths(new float[]{1, 1, 1});

        addSummaryCell(summary, "TOTAL DEPOSITS",
                "INR " + deposits, new java.awt.Color(225, 242, 235));

        addSummaryCell(summary, "TOTAL WITHDRAWALS",
                "INR " + withdrawals, new java.awt.Color(250, 233, 233));

        addSummaryCell(summary, "CURRENT BALANCE",
                "INR " + account.getBalance(), LIGHT);

        document.add(summary);

        document.add(new Paragraph(" "));

        Paragraph transactionTitle = new Paragraph(
                "TRANSACTION HISTORY", sectionFont);
        document.add(transactionTitle);

        document.add(new Paragraph(" "));

        // TRANSACTION TABLE
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{0.6f, 1.2f, 1.0f, 1.2f, 2.0f, 2.0f});
        String[] headers = {
        	    "ID", "DATE", "TYPE", "AMOUNT (INR)",
        	    "REFERENCE NO.", "DESCRIPTION"
        	};

        for (String value : headers) {
            PdfPCell cell = new PdfPCell(
                    new Phrase(value, headerFont));
            cell.setBackgroundColor(NAVY);
            cell.setPadding(11);
            cell.setBorderColor(NAVY);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            table.addCell(cell);
        }

        Font rowFont = FontFactory.getFont(
                FontFactory.HELVETICA, 8, NAVY);

        for (Transaction transaction : transactions) {

            java.awt.Color rowColor =
                    transaction.getId() % 2 == 0
                    ? LIGHT
                    : java.awt.Color.WHITE;

            String transactionDate =
                    transaction.getTransactionDate() == null
                    ? "-"
                    :  new SimpleDateFormat("dd-MM-yyyy hh:mm:ss a")
                    .format(transaction.getTransactionDate());

            String[] values = {
            	    String.valueOf(transaction.getId()),
            	    transactionDate,
            	    transaction.getTransactionType(),
            	    transaction.getAmount().toString(),
            	    transaction.getReferenceNumber() == null
            	        ? "-"
            	        : transaction.getReferenceNumber(),
            	    transaction.getDescription()
            	};

            for (String value : values) {
                PdfPCell cell = new PdfPCell(
                        new Phrase(value == null ? "-" : value, rowFont));
                cell.setBackgroundColor(rowColor);
                cell.setPadding(10);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorderColor(
                        new java.awt.Color(225, 230, 238));
                table.addCell(cell);
            }
        }

        document.add(table);

        document.add(new Paragraph(" "));

     // PREMIUM BANK FOOTER

        document.add(new Paragraph(" "));

        PdfPTable footerTable = new PdfPTable(1);
        footerTable.setWidthPercentage(100);

        PdfPCell footerCell = new PdfPCell();
        footerCell.setBackgroundColor(NAVY);
        footerCell.setBorder(Rectangle.NO_BORDER);
        footerCell.setPadding(15);

        Font footerTitleFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 10, GOLD);

        Font footerTextFont = FontFactory.getFont(
                FontFactory.HELVETICA, 8,
                new java.awt.Color(220, 225, 235));

        Paragraph footerTitle = new Paragraph(
                "THANK YOU FOR BANKING WITH AKHIL BANK",
                footerTitleFont);
        footerTitle.setAlignment(Element.ALIGN_CENTER);

        Paragraph footerText = new Paragraph(
                "Your trust is our greatest asset.\n" +
                "This is a computer-generated account statement.",
                footerTextFont);
        footerText.setAlignment(Element.ALIGN_CENTER);

        footerCell.addElement(footerTitle);
        footerCell.addElement(footerText);

        footerTable.addCell(footerCell);
        document.add(footerTable);

        document.close();

        System.out.println("GENERATOR PDF SIZE: " + outputStream.size());

        return outputStream.toByteArray();
    }

    private void addInfoCell(
            PdfPTable table, String label, String value) {

        Font labelFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 8, GOLD);

        Font valueFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 11, NAVY);

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(LIGHT);
        cell.setBorderColor(java.awt.Color.WHITE);
        cell.setPadding(12);

        cell.addElement(new Paragraph(label, labelFont));
        cell.addElement(new Paragraph(
                value == null ? "-" : value, valueFont));

        table.addCell(cell);
    }

    private void addSummaryCell(
            PdfPTable table,
            String label,
            String value,
            java.awt.Color background) {

        Font labelFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 8, NAVY);

        Font valueFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 11, GOLD);

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(background);
        cell.setBorderColor(java.awt.Color.WHITE);
        cell.setPadding(12);

        cell.addElement(new Paragraph(label, labelFont));
        cell.addElement(new Paragraph(value, valueFont));

        table.addCell(cell);
    }
}
