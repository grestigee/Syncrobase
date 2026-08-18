package com.pos.inventory.repository;

import com.pos.inventory.model.SalesLineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesLineItemRepository extends JpaRepository<SalesLineItem, Long> {
}
