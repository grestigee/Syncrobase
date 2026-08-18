package com.pos.inventory.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "products")
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nama_produk", nullable = false)
    private String namaProduk;

    @Column(name = "tipe_produk")
    private String tipeProduk;

    @Column(name = "harga_produk", nullable = false)
    private BigDecimal hargaProduk;

    @Column(columnDefinition = "TEXT")
    private String keterangan;

    @Column(name = "jumlah_stok", nullable = false)
    private Integer jumlahStok = 0;

    @Column(name = "foto_produk")
    private String fotoProduk;

    // Optimistic Locking to prevent Race Conditions
    @Version
    @Column(nullable = false)
    private Integer version;
}
