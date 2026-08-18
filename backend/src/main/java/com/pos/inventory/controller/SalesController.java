package com.pos.inventory.controller;

import com.pos.inventory.model.SalesInvoice;
import com.pos.inventory.service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
@Tag(name = "Sales Operations", description = "Endpoints for processing POS transactions")
public class SalesController {

    @Autowired
    private SalesService salesService;

    @GetMapping
    @Operation(summary = "Get all Sales", description = "Retrieves a list of all sales invoices")
    public ResponseEntity<List<SalesInvoice>> getAllSales() {
        return ResponseEntity.ok(salesService.getAllSales());
    }

    @PostMapping
    @Operation(summary = "Process a new Sale", description = "Deducts stock and records the sale along with proof of payment.")
    public ResponseEntity<?> processSale(
            @RequestParam("productId") Long productId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "foto_bukti_penjualan", required = false) MultipartFile fotoBukti,
            @RequestParam(value = "transactionDate", required = false) String transactionDate) {
            
        SalesInvoice invoice = salesService.processSale(productId, quantity, fotoBukti, transactionDate);
        return ResponseEntity.ok(invoice);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a Sale", description = "Deletes a sale and restores the product stock.")
    public ResponseEntity<?> deleteSale(@PathVariable Long id) {
        try {
            salesService.deleteSale(id);
            return ResponseEntity.ok().body("Sale deleted and stock restored");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
