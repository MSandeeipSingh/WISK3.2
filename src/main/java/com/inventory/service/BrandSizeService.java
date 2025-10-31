package com.inventory.service;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.inventory.entities.BrandSize;
import com.inventory.repository.BrandSizeRepository;

@Service
public class BrandSizeService {

    @Autowired
    private BrandSizeRepository brandSizeRepository;

  /*  public Page<BrandSize> search(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return brandSizeRepository.findAll(pageable);
        }
        return brandSizeRepository.searchByBrandNameOrCode(keyword.toLowerCase(), pageable);
    }*/
}
