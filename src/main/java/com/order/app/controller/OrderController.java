package com.order.app.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.order.app.dto.OrderDto;
import com.order.app.dto.OrderRequest;
import com.order.app.dto.ProductResponse;
import com.order.app.enums.OrderStatus;
import com.order.app.model.Notification;
import com.order.app.model.Order;
import com.order.app.service.NotificationService;
import com.order.app.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:4200")
public class OrderController {

	@Autowired
	private OrderService orderService;
	
	@Autowired
	private NotificationService notificationService;

	@Autowired
	private SimpMessagingTemplate messagingTemplate;

	@PostMapping
	public ResponseEntity<OrderDto> placeOrder(@Valid @RequestBody OrderRequest request) {
		return new ResponseEntity<OrderDto>(orderService.placeOrder(request), HttpStatus.CREATED);
	}

	@GetMapping("/my/{userId}")
	public ResponseEntity<Map<String, Object>> getOrdersForUser(@PathVariable Long userId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size,
			@RequestParam(required = false) String status) {

		OrderStatus orderStatus = (status != null && !status.equalsIgnoreCase("ALL")) ? OrderStatus.valueOf(status)
				: null;

		Page<OrderDto> ordersPage = orderService.getOrdersForUser(userId, page, size, orderStatus);

		Map<String, Object> response = new HashMap<>();
		response.put("content", ordersPage.getContent());
		response.put("currentPage", ordersPage.getNumber());
		response.put("totalItems", ordersPage.getTotalElements());
		response.put("totalPages", ordersPage.getTotalPages());

		return ResponseEntity.ok(response);
	}

	@PutMapping("/{orderId}/status")
	public ResponseEntity<String> updateOrderStatus(@PathVariable Long orderId, @RequestParam OrderStatus status) {
		orderService.updateOrderStatus(orderId, status);
		OrderDto order = orderService.getOrderById(orderId);

		// ✅ Create notification
		Notification notification = new Notification();
		notification.setUserId(order.getUserId());
		notification.setOrderId(order.getId());
		notification.setType("ORDER_STATUS");
		notification.setCreatedAt(java.time.LocalDateTime.now());
		
		System.err.println(order.getId()+"---------------------");

		String message = switch (status) {
	    case PLACED -> "Your order " + order.getId() + " has been placed successfully.";
	    case PACKED -> "Your order " + order.getId() + " has been packed.";
	    case SHIPPED -> "Your order " + order.getId() + " has been shipped.";
	    case DELIVERED -> "Your order " + order.getId() + " has been delivered 🎉.";
	    case CANCELLED -> "Your order " + order.getId() + " has been cancelled.";
	    default -> "Your order #" + order.getId() + " has an updated status.";
		};


		notification.setMessage(message);

		// ✅ Save to DB
		Notification saved = notificationService.saveNotification(notification);

		messagingTemplate.convertAndSend("/topic/user/" + order.getUserId(), saved);
		
		return ResponseEntity.ok("Order status updated successfully to: " + status);
	}

	@PutMapping("/{orderId}/cancel")
	public ResponseEntity<Order> cancelOrder(@Valid @PathVariable Long orderId) {
		return ResponseEntity.ok(orderService.cancelOrder(orderId));
	}

	@GetMapping("/{id}")
	public ResponseEntity<OrderDto> getOrderById(@PathVariable Long id) {
		return new ResponseEntity<OrderDto>(orderService.getOrderById(id), HttpStatus.OK);
	} 

	@GetMapping
	public ResponseEntity<Map<String, Object>> getAllOrders(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "50") int size, @RequestParam(required = false) String status) {

		OrderStatus orderStatus = (status != null && !status.equalsIgnoreCase("ALL")) ? OrderStatus.valueOf(status)
				: null;

		Page<OrderDto> orderPage = orderService.getAllOrders(orderStatus, page, size);

		Map<String, Object> response = new HashMap<>();
		response.put("content", orderPage.getContent());
		response.put("currentPage", orderPage.getNumber());
		response.put("totalItems", orderPage.getTotalElements());
		response.put("totalPages", orderPage.getTotalPages());

		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@GetMapping("/analytics/order-status")
	public ResponseEntity<Map<String, Long>> getOrderStatusAnalytics() {
		Map<String, Long> analytics = orderService.getOrderStatusAnalytics();
		return ResponseEntity.ok(analytics);
	}

	@GetMapping("/counts")
	public Map<String, Integer> getCounts() {
		return orderService.getCounts();
	}
	
	@GetMapping("/total-revenue")
    public Double getTotalRevenue() {
		return orderService.getTotalRevenue();
	}
}
