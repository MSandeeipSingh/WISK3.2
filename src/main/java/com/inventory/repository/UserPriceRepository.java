package com.inventory.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.inventory.entities.BrandSize;
import com.inventory.entities.User;
import com.inventory.entities.UserPrice;

public interface UserPriceRepository extends JpaRepository<UserPrice, Long> {
	List<UserPrice> findByUserId(Long userid);
	long countByUserId(Long userId);
	Optional<UserPrice> findByUserAndBrandSize(User user, BrandSize brandSize);

}
