package com.inventory.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.inventory.entities.InventoryRecord;

public interface InventoryRecordRepository extends JpaRepository<InventoryRecord, Long> {

	Optional<InventoryRecord> findByUserIdAndBrandSizeIdAndDate(Long userId, Long brandSizeId, LocalDate date);

    Optional<InventoryRecord> findTopByUserIdAndBrandSizeIdOrderByDateDesc(Long userId, Long brandSizeId);

    long countByUserIdAndDate(Long userId, LocalDate date);
    
    List<InventoryRecord> findByUserIdAndDate(Long userId, LocalDate date);


}
