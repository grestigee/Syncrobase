package com.pos.inventory.controller;

import com.pos.inventory.model.Product;
import com.pos.inventory.repository.ProductRepository;
import com.pos.inventory.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private FileUploadService fileUploadService;
    
    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productRepository.findAll());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Product> addProduct(
            @RequestParam("nama_produk") String namaProduk,
            @RequestParam("tipe_produk") String tipeProduk,
            @RequestParam("harga_produk") BigDecimal hargaProduk,
            @RequestParam("keterangan") String keterangan,
            @RequestParam("jumlah_stok") Integer jumlahStok,
            @RequestParam(value = "foto_produk", required = false) MultipartFile fotoProduk) {
            
        String fileUrl = null;
        if (fotoProduk != null && !fotoProduk.isEmpty()) {
            fileUrl = fileUploadService.storeFile(fotoProduk);
        }
        
        Product product = new Product();
        product.setNamaProduk(namaProduk);
        product.setTipeProduk(tipeProduk);
        product.setHargaProduk(hargaProduk);
        product.setKeterangan(keterangan);
        product.setJumlahStok(jumlahStok);
        product.setFotoProduk(fileUrl);

        return ResponseEntity.ok(productRepository.save(product));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        Optional<Product> optionalProduct = productRepository.findById(id);
        if (!optionalProduct.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Product product = optionalProduct.get();
        product.setNamaProduk(productDetails.getNamaProduk());
        product.setTipeProduk(productDetails.getTipeProduk());
        product.setHargaProduk(productDetails.getHargaProduk());
        product.setKeterangan(productDetails.getKeterangan());
        product.setJumlahStok(productDetails.getJumlahStok());
        
        return ResponseEntity.ok(productRepository.save(product));
    }

    @PutMapping(value = "/{id}/image", consumes = {"multipart/form-data"})
    @Transactional
    public ResponseEntity<Product> updateProductWithImage(
            @PathVariable Long id,
            @RequestParam("nama_produk") String namaProduk,
            @RequestParam("tipe_produk") String tipeProduk,
            @RequestParam("harga_produk") BigDecimal hargaProduk,
            @RequestParam("keterangan") String keterangan,
            @RequestParam("jumlah_stok") Integer jumlahStok,
            @RequestParam(value = "foto_produk", required = false) MultipartFile fotoProduk) {
            
        Optional<Product> optionalProduct = productRepository.findById(id);
        if (!optionalProduct.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Product product = optionalProduct.get();
        product.setNamaProduk(namaProduk);
        product.setTipeProduk(tipeProduk);
        product.setHargaProduk(hargaProduk);
        product.setKeterangan(keterangan);
        product.setJumlahStok(jumlahStok);

        if (fotoProduk != null && !fotoProduk.isEmpty()) {
            // Delete old photo if exists
            if (product.getFotoProduk() != null) {
                fileUploadService.deleteFile(product.getFotoProduk());
            }
            // Store new photo
            String fileUrl = fileUploadService.storeFile(fotoProduk);
            product.setFotoProduk(fileUrl);
        }

        return ResponseEntity.ok(productRepository.save(product));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        
        // Delete associated photo file if exists
        if (product.getFotoProduk() != null) {
            fileUploadService.deleteFile(product.getFotoProduk());
        }
        
        productRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
