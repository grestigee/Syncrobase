package com.pos.inventory.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_ledgers")
@Data
public class StockLedger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_sku", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity; // positive for inbound, negative for outbound

    @Column(name = "movement_type", nullable = false)
    private String movementType; // INBOUND, OUTBOUND

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
}
