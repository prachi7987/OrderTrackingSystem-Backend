package com.order.app.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.order.app.model.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
	List<OrderItem> findByOrderId(Long orderId);
	
	 @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.product.id = :productId")
	    long countByProductId(Long productId);
}
