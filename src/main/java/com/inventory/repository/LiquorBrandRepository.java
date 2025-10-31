package com.inventory.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.inventory.entities.LiquorBrand;

public interface LiquorBrandRepository extends JpaRepository<LiquorBrand,Long> {
	
	Page<LiquorBrand> findByNameContainingIgnoreCase(String name, Pageable pageable);
	@Query("SELECT b FROM LiquorBrand b LEFT JOIN FETCH b.sizes WHERE b.id = :id")
	Optional<LiquorBrand> findByIdWithSizes(@Param("id") Long id);
	@Query("SELECT b FROM LiquorBrand b LEFT JOIN FETCH b.sizes")
	List<LiquorBrand> findAllWithSizes();


}
