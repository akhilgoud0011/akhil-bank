package com.akhil.banking.pdf;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.stereotype.Component;

import com.akhil.banking.entity.Account;
import com.akhil.banking.entity.Customer;
import com.akhil.banking.entity.Transaction;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

@Component
public class TransferReceiptPdfGenerator {

    private static final java.awt.Color NAVY =
            new java.awt.Color(15, 29, 55);

    private static final java.awt.Color GOLD =
            new java.awt.Color(207, 166, 72);

    private static final java.awt.Color LIGHT =
            new java.awt.Color(241, 245, 250);
    public byte[] generateTransferReceipt(
            Customer sender,
            Account senderAccount,
            Account receiverAccount,
            Transaction transaction) throws Exception {

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        Document document = new Document(
                PageSize.A4, 45, 45, 40, 40);

        PdfWriter.getInstance(document, outputStream);

        document.open();

     // PREMIUM BANK HEADER

        Font brandFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 25,
                java.awt.Color.WHITE);

        Font subtitleFont = FontFactory.getFont(
                FontFactory.HELVETICA, 10,
                new java.awt.Color(220, 225, 235));

        Font titleFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 13, GOLD);

        PdfPTable banner = new PdfPTable(2);
        banner.setWidthPercentage(100);
        banner.setWidths(new float[]{1.5f, 1f});

        PdfPCell leftCell = new PdfPCell();
        leftCell.setBackgroundColor(NAVY);
        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.setPadding(22);

        leftCell.addElement(new Paragraph("AKHIL BANK", brandFont));
        leftCell.addElement(new Paragraph(
                "TRUST  |  SECURITY  |  EXCELLENCE",
                subtitleFont));

        PdfPCell rightCell = new PdfPCell();
        rightCell.setBackgroundColor(NAVY);
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setPadding(22);
        rightCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        Paragraph receiptTitle =
                new Paragraph("TRANSFER RECEIPT", titleFont);
        receiptTitle.setAlignment(Element.ALIGN_RIGHT);

        rightCell.addElement(receiptTitle);

        Paragraph receiptDate = new Paragraph(
                "PAYMENT CONFIRMATION\nGenerated: " +
                new SimpleDateFormat("dd MMM yyyy, hh:mm a")
                        .format(new Date()),
                subtitleFont);

        receiptDate.setAlignment(Element.ALIGN_RIGHT);
        rightCell.addElement(receiptDate);

        banner.addCell(leftCell);
        banner.addCell(rightCell);

        document.add(banner);
        document.add(new Paragraph(" "));
        Font sectionFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 14, NAVY);

        Font labelFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 10,
                new java.awt.Color(100, 110, 125));

        Font valueFont = FontFactory.getFont(
                FontFactory.HELVETICA, 11, NAVY);

        Paragraph sectionTitle =
                new Paragraph("TRANSACTION DETAILS", sectionFont);

        sectionTitle.setSpacingBefore(15);
        sectionTitle.setSpacingAfter(12);

        document.add(sectionTitle);

        PdfPTable details = new PdfPTable(2);
        details.setWidthPercentage(100);
        details.setWidths(new float[]{1f, 1.5f});

        addReceiptRow(details, "Transaction Type", "ACCOUNT TRANSFER",
                labelFont, valueFont);

        addReceiptRow(details, "Transaction Reference",
                transaction.getReferenceNumber(), labelFont, valueFont);

        addReceiptRow(details, "Transaction Date",
                new SimpleDateFormat("dd MMM yyyy, hh:mm a")
                        .format(transaction.getTransactionDate()),
                labelFont, valueFont);

        addReceiptRow(details, "Transaction Status", "SUCCESSFUL",
                labelFont, valueFont);

        document.add(details);
        document.add(new Paragraph(" "));

        Paragraph accountTitle =
                new Paragraph("ACCOUNT INFORMATION", sectionFont);

        accountTitle.setSpacingBefore(15);
        accountTitle.setSpacingAfter(12);

        document.add(accountTitle);

        PdfPTable accountDetails = new PdfPTable(2);
        accountDetails.setWidthPercentage(100);

        addReceiptRow(accountDetails, "Sender Name",
                sender.getFullName(), labelFont, valueFont);

        addReceiptRow(accountDetails, "Sender Account",
                maskAccountNumber(senderAccount.getAccountNumber()),
                labelFont, valueFont);

        addReceiptRow(accountDetails, "Receiver Account",
                maskAccountNumber(receiverAccount.getAccountNumber()),
                labelFont, valueFont);

        document.add(accountDetails);
        document.add(new Paragraph(" "));

        PdfPTable amountTable = new PdfPTable(1);
        amountTable.setWidthPercentage(100);

        PdfPCell amountCell = new PdfPCell();
        amountCell.setBackgroundColor(NAVY);
        amountCell.setBorder(Rectangle.NO_BORDER);
        amountCell.setPadding(22);

        Font amountLabelFont = FontFactory.getFont(
                FontFactory.HELVETICA, 11,
                new java.awt.Color(220, 225, 235));

        Font amountFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 25,
                GOLD);

        amountCell.addElement(
                new Paragraph("TOTAL TRANSFER AMOUNT", amountLabelFont));

        amountCell.addElement(
                new Paragraph("₹ " +
                        transaction.getAmount().toPlainString(),
                        amountFont));

        amountTable.addCell(amountCell);
        document.add(amountTable);
        document.add(new Paragraph(" "));

        Font footerFont = FontFactory.getFont(
                FontFactory.HELVETICA, 9,
                new java.awt.Color(110, 120, 135));

        Paragraph footer = new Paragraph(
                "Thank you for banking with AKHIL BANK.\n" +
                "This is a computer-generated transfer receipt.\n" +
                "Please keep this receipt for your records.",
                footerFont);

        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(25);

        document.add(footer);
        
        
        document.close();

        return outputStream.toByteArray();
    }
    private void addReceiptRow(
            PdfPTable table,
            String label,
            String value,
            Font labelFont,
            Font valueFont) {

        PdfPCell labelCell = new PdfPCell(
                new Phrase(label, labelFont));

        labelCell.setBackgroundColor(LIGHT);
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(12);

        PdfPCell valueCell = new PdfPCell(
                new Phrase(value != null ? value : "-", valueFont));

        valueCell.setBorder(Rectangle.BOTTOM);
        valueCell.setBorderColor(
                new java.awt.Color(225, 230, 238));
        valueCell.setPadding(12);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }
    private String maskAccountNumber(String accountNumber) {

        if (accountNumber == null || accountNumber.isEmpty()) {
            return "-";
        }

        if (accountNumber.length() <= 4) {
            return accountNumber;
        }

        return "•••• •••• " +
                accountNumber.substring(accountNumber.length() - 4);
    }

}