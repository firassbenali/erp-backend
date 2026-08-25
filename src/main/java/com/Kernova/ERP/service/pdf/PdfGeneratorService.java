package com.Kernova.ERP.service.pdf;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.awt.Color;

@Service
public class PdfGeneratorService {

    public ByteArrayInputStream generatePdfDocument(String docType, String reference, String title, String clientName, BigDecimal amount, String status, String description, LocalDate date) {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Fonts
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.BLUE);
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.BLACK);
            Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 12, Color.DARK_GRAY);

            // Title
            Paragraph head = new Paragraph("Kernova ERP - " + docType.toUpperCase(), headerFont);
            head.setAlignment(Element.ALIGN_CENTER);
            document.add(head);
            document.add(Chunk.NEWLINE);

            // Details Table
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);

            addTableCell(table, "Document Reference:", reference, titleFont, regularFont);
            addTableCell(table, "Title:", title != null ? title : "-", titleFont, regularFont);
            addTableCell(table, "Client Name / ID:", clientName != null ? clientName : "-", titleFont, regularFont);
            addTableCell(table, "Amount:", (amount != null ? amount.toString() : "0.00") + " TND", titleFont, regularFont);
            addTableCell(table, "Status:", status != null ? status : "N/A", titleFont, regularFont);
            addTableCell(table, "Date:", date != null ? date.toString() : LocalDate.now().toString(), titleFont, regularFont);

            document.add(table);
            document.add(Chunk.NEWLINE);

            if (description != null && !description.isBlank()) {
                Paragraph descHeader = new Paragraph("Description / Terms:", titleFont);
                document.add(descHeader);
                Paragraph descBody = new Paragraph(description, regularFont);
                document.add(descBody);
            }

            document.close();
        } catch (DocumentException ex) {
            throw new RuntimeException("Error generating PDF", ex);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private void addTableCell(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell cell1 = new PdfPCell(new Phrase(label, labelFont));
        cell1.setBorder(Rectangle.NO_BORDER);
        cell1.setPadding(5);

        PdfPCell cell2 = new PdfPCell(new Phrase(value, valueFont));
        cell2.setBorder(Rectangle.NO_BORDER);
        cell2.setPadding(5);

        table.addCell(cell1);
        table.addCell(cell2);
    }
}
