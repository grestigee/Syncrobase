package com.pos.inventory.repository;

import com.pos.inventory.model.SalesInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SalesInvoiceRepository extends JpaRepository<SalesInvoice, Long> {
    
    @Query("SELECT DISTINCT s FROM SalesInvoice s LEFT JOIN FETCH s.lineItems WHERE s.createdAt >= :startDate AND s.createdAt < :endDate")
    List<SalesInvoice> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
