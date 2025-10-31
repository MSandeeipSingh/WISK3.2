package com.inventory.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.inventory.entities.BrandSize;
import com.inventory.entities.User;
import com.inventory.entities.UserPrice;
import com.inventory.repository.BrandSizeRepository;
import com.inventory.repository.UserPriceRepository;
import com.inventory.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserPriceService {

    private final UserPriceRepository userpricerepo;
    private final UserRepository userrepo;
    private final BrandSizeRepository brandsizerepo;
     
    

    public void saveUserPrice(UserPrice price) {
    	userpricerepo.save(price);
    }
    public void saveUserPrice2(Long userId, Long brandSizeId, Double sellingPrice) {
        User user = userrepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        BrandSize brandSize = brandsizerepo.findById(brandSizeId)
                .orElseThrow(() -> new RuntimeException("BrandSize not found with ID: " + brandSizeId));

        // Optional: Update if record already exists
        Optional<UserPrice> existing = userpricerepo.findByUserAndBrandSize(user, brandSize);
        UserPrice userPrice;

        if (existing.isPresent()) {
            userPrice = existing.get();
            userPrice.setSellingPrice(sellingPrice);
        } else {
            userPrice = new UserPrice();
            userPrice.setUser(user);
            userPrice.setBrandSize(brandSize);
            userPrice.setSellingPrice(sellingPrice);
        }

        userpricerepo.save(userPrice);
    }

    public List<UserPrice> getPricesByUserId(Long userId) {
        return userpricerepo.findByUserId(userId);
    }
    
    public long countByUser(Long userId) {
        return userpricerepo.countByUserId(userId);
    }

}

