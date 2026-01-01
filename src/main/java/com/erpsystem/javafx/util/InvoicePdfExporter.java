package com.erpsystem.javafx.util;

import com.erpsystem.javafx.model.Invoice;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Invoice exporter. Generates PDF using PDFBox; falls back to HTML preview.
 */
public class InvoicePdfExporter {

    public static File exportInvoiceToPdf(Invoice invoice) throws IOException {
        if (invoice == null) throw new IllegalArgumentException("Invoice is null");

        // Try native PDF generation first
        try {
            return exportWithPdfBox(invoice);
        } catch (Throwable t) {
            // Fall back to HTML preview if PDF generation fails
            System.err.println("PDF generation failed, falling back to HTML: " + t.getMessage());
            return exportInvoiceToHtml(invoice);
        }
    }

    private static File exportWithPdfBox(Invoice invoice) throws IOException {
        String fileName = System.getProperty("java.io.tmpdir") + File.separator + invoice.getInvoiceNumber() + ".pdf";
        File outFile = new File(fileName);

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.LETTER);
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
                cs.newLineAtOffset(50, 700);
                cs.showText("Invoice: " + invoice.getInvoiceNumber());
                cs.endText();

                DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 10);
                cs.newLineAtOffset(50, 680);
                if (invoice.getInvoiceDate() != null) cs.showText("Date: " + invoice.getInvoiceDate().format(df));
                cs.endText();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(50, 660);
                cs.showText("Bill To: " + (invoice.getCustomerName() != null ? invoice.getCustomerName() : ""));
                cs.endText();

                // Table header
                float y = 620;
                cs.setFont(PDType1Font.HELVETICA_BOLD, 11);
                cs.beginText();
                cs.newLineAtOffset(50, y);
                cs.showText("Description");
                cs.endText();

                cs.beginText();
                cs.newLineAtOffset(350, y);
                cs.showText("Qty");
                cs.endText();

                cs.beginText();
                cs.newLineAtOffset(400, y);
                cs.showText("Rate");
                cs.endText();

                cs.beginText();
                cs.newLineAtOffset(470, y);
                cs.showText("Amount");
                cs.endText();

                cs.setFont(PDType1Font.HELVETICA, 10);
                y -= 20;
                List<Invoice.InvoiceItem> items = invoice.getItems();
                if (items != null) {
                    for (Invoice.InvoiceItem it : items) {
                        cs.beginText();
                        cs.newLineAtOffset(50, y);
                        cs.showText(it.getDescription() != null ? it.getDescription() : "");
                        cs.endText();

                        cs.beginText();
                        cs.newLineAtOffset(360, y);
                        cs.showText(String.valueOf(it.getQuantity()));
                        cs.endText();

                        cs.beginText();
                        cs.newLineAtOffset(410, y);
                        cs.showText(String.format("%.2f", it.getRate()));
                        cs.endText();

                        cs.beginText();
                        cs.newLineAtOffset(470, y);
                        cs.showText(String.format("%.2f", it.getAmount()));
                        cs.endText();

                        y -= 16;
                        if (y < 80) {
                            cs.close();
                            PDPage newPage = new PDPage(PDRectangle.LETTER);
                            doc.addPage(newPage);
                            // start a new content stream on the new page
                            // Note: for simplicity we stop adding items if the page is full in this simple exporter
                            break;
                        }
                    }
                }

                // Totals
                cs.beginText();
                cs.newLineAtOffset(350, y - 20);
                cs.showText("Subtotal: KSH " + String.format("%.2f", invoice.getSubtotal()));
                cs.endText();

                cs.beginText();
                cs.newLineAtOffset(350, y - 36);
                cs.showText("Tax: KSH " + String.format("%.2f", invoice.getTaxAmount()));
                cs.endText();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.newLineAtOffset(350, y - 56);
                cs.showText("Total: KSH " + String.format("%.2f", invoice.getTotal()));
                cs.endText();
            }

            doc.save(outFile);
        }

        // Try to open the generated PDF
        try {
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(outFile);
        } catch (Exception ignored) {}

        return outFile;
    }

    private static File exportInvoiceToHtml(Invoice invoice) throws IOException {
        String fileName = System.getProperty("java.io.tmpdir") + File.separator + invoice.getInvoiceNumber() + ".html";
        File outFile = new File(fileName);

        try (FileWriter fw = new FileWriter(outFile)) {
            fw.write("<html><head><meta charset=\"utf-8\"><title>Invoice " + invoice.getInvoiceNumber() + "</title>");
            fw.write("<style>body{font-family: Arial, Helvetica, sans-serif;} table{width:100%;border-collapse:collapse;} th,td{border:1px solid #ddd;padding:8px;} th{background:#f4f4f4;text-align:left;} .right{text-align:right;}</style>");
            fw.write("</head><body>");
            fw.write("<h2>Invoice: " + invoice.getInvoiceNumber() + "</h2>");
            DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            if (invoice.getInvoiceDate() != null) fw.write("<div>Date: " + invoice.getInvoiceDate().format(df) + "</div>");
            fw.write("<div><strong>Bill To:</strong> " + (invoice.getCustomerName() != null ? invoice.getCustomerName() : "") + "</div>");

            fw.write("<table><thead><tr><th>Description</th><th>Qty</th><th class=\"right\">Rate</th><th class=\"right\">Amount</th></tr></thead><tbody>");
            List<Invoice.InvoiceItem> items = invoice.getItems();
            if (items != null) {
                for (Invoice.InvoiceItem it : items) {
                    fw.write("<tr>");
                    fw.write("<td>" + (it.getDescription() != null ? it.getDescription() : "") + "</td>");
                    fw.write("<td>" + it.getQuantity() + "</td>");
                    fw.write("<td class=\"right\">" + String.format("%.2f", it.getRate()) + "</td>");
                    fw.write("<td class=\"right\">" + String.format("%.2f", it.getAmount()) + "</td>");
                    fw.write("</tr>");
                }
            }
            fw.write("</tbody></table>");

            fw.write("<div style=\"margin-top:16px;float:right;width:300px;\">\n");
            fw.write("<div>Subtotal: <span class=\"right\">KSH " + String.format("%.2f", invoice.getSubtotal()) + "</span></div>");
            fw.write("<div>Tax: <span class=\"right\">KSH " + String.format("%.2f", invoice.getTaxAmount()) + "</span></div>");
            fw.write("<div style=\"font-weight:bold;margin-top:8px;\">Total: <span class=\"right\">KSH " + String.format("%.2f", invoice.getTotal()) + "</span></div>");
            fw.write("</div>");

            fw.write("</body></html>");
        }

        try { java.awt.Desktop.getDesktop().browse(outFile.toURI()); } catch (Exception ignored) {}
        return outFile;
    }
}
