package com.inventory.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.inventory.entities.BrandSize;

public interface BrandSizeRepository extends JpaRepository<BrandSize,Long> {

	@Query("SELECT bs FROM BrandSize bs JOIN FETCH bs.brand")
	List<BrandSize> findAll();
	

	Page<BrandSize> findByBrand_NameContainingIgnoreCaseOrBrand_BrandCodeContainingIgnoreCase(String name, String code, Pageable pageable);

}
	
