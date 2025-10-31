package com.inventory.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.inventory.entities.InventoryRecord;
import com.inventory.repository.InventoryRecordRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRecordRepository repo;

    public void saveOrUpdateRecord(InventoryRecord record) {
        int sale = record.getOpeningStock() + record.getReceivedStock() - record.getClosingStock();
        record.setSale(sale);
        repo.save(record);
    }

    public Optional<Integer> getLastClosingStock(Long userId, Long brandSizeId) {
        return repo.findTopByUserIdAndBrandSizeIdOrderByDateDesc(userId, brandSizeId)
                   .map(InventoryRecord::getClosingStock);
    }
    
    public long countByUserAndDate(Long userId, LocalDate date) {
        return repo.countByUserIdAndDate(userId, date);
    }
    
    public List<InventoryRecord> getTodayRecords(Long userId) {
        return repo.findByUserIdAndDate(userId, LocalDate.now());
    }

    public List<InventoryRecord> getRecordsForUserAndDate(Long userId, LocalDate date) {
        return repo.findByUserIdAndDate(userId, date);
    }


}
