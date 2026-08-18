package com.pos.inventory.service;

import com.pos.inventory.exception.InsufficientStockException;
import com.pos.inventory.model.Product;
import com.pos.inventory.model.SalesInvoice;
import com.pos.inventory.model.SalesLineItem;
import com.pos.inventory.repository.ProductRepository;
import com.pos.inventory.repository.SalesInvoiceRepository;
import com.pos.inventory.repository.SalesLineItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Collections;

@Service
public class SalesService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SalesInvoiceRepository salesInvoiceRepository;

    @Autowired
    private SalesLineItemRepository salesLineItemRepository;

    @Autowired
    private FileUploadService fileUploadService;

    @Transactional
    public SalesInvoice processSale(Long productId, Integer quantity, MultipartFile fotoBukti, String transactionDate) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        // Check stock
        if (quantity > product.getJumlahStok()) {
            throw new InsufficientStockException("Insufficient stock for product: " + product.getNamaProduk());
        }

        // Deduct stock
        product.setJumlahStok(product.getJumlahStok() - quantity);
        productRepository.save(product);

        // Upload proof of sale
        String photoUrl = null;
        if (fotoBukti != null && !fotoBukti.isEmpty()) {
            photoUrl = fileUploadService.storeFile(fotoBukti);
        }
        
        // Create Sales Invoice
        SalesInvoice invoice = new SalesInvoice();
        invoice.setTotalAmount(product.getHargaProduk().multiply(BigDecimal.valueOf(quantity)));
        invoice.setFotoBukti(photoUrl);
        
        if (transactionDate != null && !transactionDate.isEmpty()) {
            try {
                // frontend sends ISO string, e.g. 2026-07-29T13:28:25.000Z or YYYY-MM-DD
                if (transactionDate.length() == 10) {
                    invoice.setTransactionDate(LocalDateTime.parse(transactionDate + "T00:00:00"));
                } else {
                    invoice.setTransactionDate(LocalDateTime.parse(transactionDate, DateTimeFormatter.ISO_DATE_TIME));
                }
            } catch (Exception e) {
                invoice.setTransactionDate(LocalDateTime.now());
            }
        } else {
            invoice.setTransactionDate(LocalDateTime.now());
        }
        
        SalesInvoice savedInvoice = salesInvoiceRepository.save(invoice);

        // Create Line Item
        SalesLineItem lineItem = new SalesLineItem();
        lineItem.setInvoice(savedInvoice);
        lineItem.setProduct(product);
        lineItem.setQuantity(quantity);
        lineItem.setUnitPrice(product.getHargaProduk());
        lineItem.setSubtotal(invoice.getTotalAmount());
        salesLineItemRepository.save(lineItem);
        
        return savedInvoice;
    }

    public List<SalesInvoice> getAllSales() {
        return salesInvoiceRepository.findAll();
    }

    @Transactional
    public void deleteSale(Long invoiceId) {
        SalesInvoice invoice = salesInvoiceRepository.findById(invoiceId)
            .orElseThrow(() -> new IllegalArgumentException("Sale not found"));

        // Restore stock
        for (SalesLineItem item : invoice.getLineItems()) {
            Product product = item.getProduct();
            if (product != null) {
                product.setJumlahStok(product.getJumlahStok() + item.getQuantity());
                productRepository.save(product);
            }
        }

        // Delete associated photo file if exists
        if (invoice.getFotoBukti() != null) {
            fileUploadService.deleteFile(invoice.getFotoBukti());
        }

        salesInvoiceRepository.delete(invoice);
    }
}
