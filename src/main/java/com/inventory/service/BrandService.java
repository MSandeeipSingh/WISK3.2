package com.inventory.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.inventory.entities.BrandSize;
import com.inventory.entities.LiquorBrand;
import com.inventory.repository.BrandSizeRepository;
import com.inventory.repository.LiquorBrandRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BrandService {

    private final LiquorBrandRepository brandRepo;
    private final BrandSizeRepository sizeRepo;

    public void saveBrandWithSizes(LiquorBrand brand) {
        for (BrandSize size : brand.getSizes()) {
            size.setBrand(brand);
        }
        brandRepo.save(brand);
    }

    public List<LiquorBrand> getAllBrands() {
        return brandRepo.findAll();
    }
    
    public long count() {
        return brandRepo.count();
    }

}

