package com.order.app.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.order.app.enums.OrderStatus;
import com.order.app.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
	//List<Order> findByUserId(Long userId); // Get orders of a user
    List<Order> findByStatus(OrderStatus status); // Filter by status
    @Query("SELECT o.status AS status, COUNT(o) AS count " +
            "FROM Order o GROUP BY o.status")
     List<Object[]> getOrderStatusCounts();
     
     long countByStatus(String status);
	Page<Order> findByUserId(Long userId, Pageable pageable);
	Page<Order> findByStatus(OrderStatus status, Pageable pageable);
	Page<Order> findByUserIdAndStatus(Long userId, OrderStatus status, Pageable pageable);
	
	@Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = 'DELIVERED'")
	Double getTotalRevenue();
	
	@Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.createdAt BETWEEN :start AND :end")
	Double getTotalRevenueBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
	
	
	@Query("SELECT o.status, COUNT(o) FROM Order o WHERE o.createdAt BETWEEN :start AND :end GROUP BY o.status")
	List<Object[]> getOrderStatusCountsBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

	
	 int countByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

	    @Query("SELECT SUM(oi.quantity) FROM OrderItem oi JOIN oi.order o " +
	           "WHERE o.createdAt BETWEEN :startDate AND :endDate")
	    int countProductsOrderedBetween(@Param("startDate") LocalDateTime startDate,
	                                    @Param("endDate") LocalDateTime endDate);

	
}
