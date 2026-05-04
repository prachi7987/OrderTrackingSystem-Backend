package com.order.app.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;

import com.order.app.dto.OrderDto;
import com.order.app.dto.OrderRequest;
import com.order.app.enums.OrderStatus;
import com.order.app.model.Order;

public interface OrderService {
	OrderDto placeOrder(OrderRequest request);

	public Page<OrderDto> getOrdersForUser(Long userId, int page, int size, OrderStatus status);

	public void updateOrderStatus(Long orderId, OrderStatus status);
	
	public OrderDto getOrderById(Long id);
	
	public Page<OrderDto> getAllOrders(OrderStatus status,int page, int size);

	 public Map<String, Long> getOrderStatusAnalytics();
	 
	 public Map<String, Integer> getCounts();
	 
	 public Order cancelOrder(Long orderId) ;
	 
	 public Double getTotalRevenue();
}
