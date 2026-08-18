package com.pos.inventory.service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.pos.inventory.model.SalesInvoice;
import com.pos.inventory.model.SalesLineItem;
import com.pos.inventory.repository.SalesInvoiceRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SalesReportService {

    @Autowired
    private SalesInvoiceRepository salesInvoiceRepository;

    public byte[] generateExcelReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay(); 
        
        List<SalesInvoice> invoices = salesInvoiceRepository.findByDateRange(start, end);
        
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Sales Report");

            // Header row
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Date", "Invoice ID", "Customer", "Total Items", "Total Price"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                
                CellStyle headerStyle = workbook.createCellStyle();
                org.apache.poi.ss.usermodel.Font font = workbook.createFont();
                font.setBold(true);
                headerStyle.setFont(font);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            BigDecimal grandTotal = BigDecimal.ZERO;
            
            for (SalesInvoice invoice : invoices) {
                Row row = sheet.createRow(rowIdx++);
                
                int totalItems = invoice.getLineItems() != null ? 
                                 invoice.getLineItems().stream().mapToInt(SalesLineItem::getQuantity).sum() : 0;

                row.createCell(0).setCellValue(invoice.getCreatedAt().toString());
                row.createCell(1).setCellValue(invoice.getId() != null ? invoice.getId().toString() : "N/A");
                row.createCell(2).setCellValue(invoice.getCustomerName());
                row.createCell(3).setCellValue(totalItems);
                row.createCell(4).setCellValue(invoice.getTotalAmount() != null ? invoice.getTotalAmount().doubleValue() : 0.0);
                
                if (invoice.getTotalAmount() != null) {
                    grandTotal = grandTotal.add(invoice.getTotalAmount());
                }
            }
            
            // Grand Total Row
            Row grandTotalRow = sheet.createRow(rowIdx);
            grandTotalRow.createCell(3).setCellValue("Grand Total:");
            grandTotalRow.createCell(4).setCellValue(grandTotal.doubleValue());

            workbook.write(out);
            return out.toByteArray();
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Excel file: " + e.getMessage());
        }
    }

    public byte[] generatePdfReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();
        
        List<SalesInvoice> invoices = salesInvoiceRepository.findByDateRange(start, end);
        
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
            titleFont.setSize(18);
            Paragraph title = new Paragraph("Sales Report (" + startDate + " to " + endDate + ")", titleFont);
            title.setAlignment(Paragraph.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.addCell("Date");
            table.addCell("Invoice ID");
            table.addCell("Customer");
            table.addCell("Total Items");
            table.addCell("Total Price");

            BigDecimal grandTotal = BigDecimal.ZERO;

            for (SalesInvoice invoice : invoices) {
                int totalItems = invoice.getLineItems() != null ? 
                                 invoice.getLineItems().stream().mapToInt(SalesLineItem::getQuantity).sum() : 0;

                table.addCell(invoice.getCreatedAt().toString());
                table.addCell(invoice.getId() != null ? invoice.getId().toString() : "N/A");
                table.addCell(invoice.getCustomerName() != null ? invoice.getCustomerName() : "");
                table.addCell(String.valueOf(totalItems));
                table.addCell(invoice.getTotalAmount() != null ? invoice.getTotalAmount().toString() : "0.0");
                
                if (invoice.getTotalAmount() != null) {
                    grandTotal = grandTotal.add(invoice.getTotalAmount());
                }
            }

            // Grand total row
            PdfPCell emptyCell = new PdfPCell(new Paragraph(""));
            emptyCell.setBorder(0);
            table.addCell(emptyCell);
            table.addCell(emptyCell);
            table.addCell(emptyCell);
            table.addCell(new Paragraph("Grand Total:"));
            table.addCell(grandTotal.toString());

            document.add(table);
            document.close();
            
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF file: " + e.getMessage());
        }
    }
}
