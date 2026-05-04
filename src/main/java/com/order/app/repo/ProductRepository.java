package com.order.app.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.order.app.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
	List<Product> findByStockLessThan(Integer threshold); // For low stock alerts

	List<Product> findByNameContainingIgnoreCase(String name); // Search product
	
	 long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
	 
	 @Query("SELECT p FROM Product p WHERE p.isActive = true")
	    Page<Product> findAllActiveNotDeleted(Pageable pageable);
	 
	 Page<Product> findByIsActiveTrue(Pageable pageable);

	    Page<Product> findByNameContainingIgnoreCaseAndIsActiveTrue(String name, Pageable pageable);

	    Page<Product> findByNameContainingIgnoreCaseAndPriceBetweenAndIsActiveTrue(
	         String name, Double minPrice, Double maxPrice, Pageable pageable);

	    Page<Product> findByPriceBetweenAndIsActiveTrue(Double minPrice, Double maxPrice, Pageable pageable);
	    
	    List<Product> findByIsActiveTrueAndCategory(String category);

	    // Optional: Search by name + category
	    List<Product> findByIsActiveTrueAndCategoryAndNameContainingIgnoreCase(String category, String name);


	 
}
