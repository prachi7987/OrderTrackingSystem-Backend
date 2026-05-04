package com.order.app.service.impl;

import com.order.app.dto.OrderDto;
import com.order.app.dto.OrderItemDto;
import com.order.app.dto.OrderRequest;
import com.order.app.model.Notification;
import com.order.app.model.Order;
import com.order.app.model.OrderItem;
import com.order.app.model.Product;
import com.order.app.enums.OrderStatus;
import com.order.app.exception.ResourceNotFoundException;
import com.order.app.kafka.NotificationEvent;
import com.order.app.model.User;
import com.order.app.repo.OrderRepository;
import com.order.app.repo.ProductRepository;
import com.order.app.repo.UserRepository;
import com.order.app.service.OrderService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
//import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
	@Autowired
	private final OrderRepository orderRepository;
	@Autowired
	private final UserRepository userRepository;
	@Autowired
	private final ProductRepository productRepository;
	@Autowired
	private final SimpMessagingTemplate messagingTemplate;
	@Autowired
	private NotificationServiceImpl impl;
	
//	@Autowired
//	private KafkaTemplate<String, NotificationEvent> kafkaTemplate;


	@Override
	public OrderDto placeOrder(OrderRequest request) {
		User user = userRepository.findById(request.getUserId())
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		Order order = new Order();
		order.setUser(user);
		order.setStatus(OrderStatus.PLACED);

		List<OrderItem> items = request.getItems().stream().map(itemReq -> {
			OrderItem item = new OrderItem();
			Product product = productRepository.findById(itemReq.getProductId())
					.orElseThrow(() -> new ResourceNotFoundException("Product not found"));

			if (product.getStock() < itemReq.getQuantity()) {
				throw new RuntimeException("Only " + product.getStock() + " quantity left for " + product.getName());
			}

			// Decrease stock
			product.setStock(product.getStock() - itemReq.getQuantity());

			productRepository.save(product);

			if (product.getStock() < 5) {
				Map<String, String> payload = new HashMap<>();
				payload.put("message", "Only " + product.getStock() + " quantity left !");
				messagingTemplate.convertAndSend("/topic/admin", payload);

				Notification notification = new Notification();

				notification.setMessage("Only " + product.getStock() + " quantity left !");
				notification.setType("WARN");
				notification.setUserId(null);
				notification.setProductId(product.getId());
				impl.saveNotification(notification);
				messagingTemplate.convertAndSend("/topic/admin", notification);
			}

			item.setProduct(product);
			item.setQuantity(itemReq.getQuantity());
			item.setUnitPrice(item.getProduct().getPrice());
			item.setOrder(order);
			return item;
		}).collect(Collectors.toList());

		order.setItems(items);

		double total = items.stream().mapToDouble(i -> i.getUnitPrice() * i.getQuantity()).sum();
		order.setTotalAmount(total);
		order.setCreatedAt(LocalDateTime.now());

		Order saved = orderRepository.save(order);
		
		Map<String, Object> newOrderMsg = new HashMap<>();
		newOrderMsg.put("type", "NEW_ORDER");
		newOrderMsg.put("orderId", saved.getId());
		newOrderMsg.put("userId", saved.getUser().getId());
		newOrderMsg.put("totalAmount", saved.getTotalAmount());
		newOrderMsg.put("createdAt", saved.getCreatedAt());

		messagingTemplate.convertAndSend("/topic/orders", newOrderMsg);

		Notification orderNotification = new Notification();
		orderNotification.setUserId(saved.getUser().getId());
		orderNotification.setOrderId(saved.getId());
		orderNotification.setType("ORDER_STATUS");
		orderNotification.setMessage("Your order #" + saved.getId() + " has been placed successfully.");
		orderNotification.setCreatedAt(LocalDateTime.now());
		impl.saveNotification(orderNotification);
		messagingTemplate.convertAndSend("/topic/user/" + saved.getUser().getId(), orderNotification);

		OrderDto dto = new OrderDto();
		BeanUtils.copyProperties(saved, dto);
		dto.setUserId(saved.getUser().getId());
		dto.setStatus(OrderStatus.PLACED);

		List<OrderItemDto> itemDTOs = saved.getItems().stream().map(item -> {
			OrderItemDto itemDTO = new OrderItemDto();
			itemDTO.setProductId(item.getProduct().getId());
			itemDTO.setProductName(item.getProduct().getName());
			itemDTO.setQuantity(item.getQuantity());
			itemDTO.setUnitPrice(item.getUnitPrice());
			itemDTO.setCategory(item.getProduct().getCategory() != null ? item.getProduct().getCategory() : "N/A");
			return itemDTO;
		}).collect(Collectors.toList());

		dto.setItems(itemDTOs);
		return dto;
	}

	@Override
	public Page<OrderDto> getOrdersForUser(Long userId, int page, int size, OrderStatus status) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

		Page<Order> ordersPage;

		if (status != null) {
			ordersPage = orderRepository.findByUserIdAndStatus(userId, status, pageable);
		} else {
			ordersPage = orderRepository.findByUserId(userId, pageable);
		}

		return ordersPage.map(order -> {
			OrderDto dto = new OrderDto();
			BeanUtils.copyProperties(order, dto);
			dto.setUserId(order.getUser().getId());

			List<OrderItemDto> items = order.getItems().stream().map(item -> {
				OrderItemDto itemDTO = new OrderItemDto();
				itemDTO.setProductId(item.getProduct().getId());
				itemDTO.setProductName(item.getProduct().getName());
				itemDTO.setQuantity(item.getQuantity());
				itemDTO.setUnitPrice(item.getUnitPrice());
				itemDTO.setCategory(item.getProduct().getCategory() != null ? item.getProduct().getCategory() : "N/A");
				return itemDTO;
			}).collect(Collectors.toList());

			dto.setItems(items);
			return dto;
		});
	}

	@Override
	@CacheEvict(value = "orders", key = "#orderId") 
	public void updateOrderStatus(Long orderId, OrderStatus status) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found"));
		order.setStatus(status);

		Map<String, Object> payload = new HashMap<>();
	    payload.put("type", "ORDER_STATUS_UPDATE");
	    payload.put("orderId", order.getId());
	    payload.put("newStatus", order.getStatus().name());
	    payload.put("userId", order.getUser().getId());

		messagingTemplate.convertAndSend("/topic/orders", payload);
		orderRepository.save(order);
	}

	@Override
	@Cacheable(value = "orders", key = "#id") 
	public OrderDto getOrderById(Long id) {
		
		 System.err.println("Fetching from DB...");
		 
		Order order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found"));

		OrderDto dto = new OrderDto();
		BeanUtils.copyProperties(order, dto);
		dto.setUserId(order.getUser().getId());
		dto.setUserName(order.getUser().getUsername());

		List<OrderItemDto> itemDTOs = order.getItems().stream().map(item -> {
			OrderItemDto itemDTO = new OrderItemDto();
			itemDTO.setProductId(item.getProduct().getId());
			itemDTO.setProductName(item.getProduct().getName());
			itemDTO.setQuantity(item.getQuantity());
			itemDTO.setUnitPrice(item.getUnitPrice());
			itemDTO.setCategory(item.getProduct().getCategory() != null ? item.getProduct().getCategory() : "N/A");
			return itemDTO;
		}).collect(Collectors.toList());

		dto.setItems(itemDTOs);

		return dto;
	}

	@Override
	public Page<OrderDto> getAllOrders(OrderStatus status, int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

		Page<Order> ordersPage;

		// ✅ If status is provided → filter
		if (status != null) {
			ordersPage = orderRepository.findByStatus(status, pageable);
		} else {
			ordersPage = orderRepository.findAll(pageable);
		}

		return ordersPage.map(order -> {
			OrderDto dto = new OrderDto();
			BeanUtils.copyProperties(order, dto);

			dto.setUserId(order.getUser().getId());
			dto.setCreatedAt(order.getCreatedAt());
			dto.setTotalAmount(order.getTotalAmount());
			dto.setStatus(order.getStatus());

			List<OrderItemDto> itemDTOs = order.getItems().stream().map(item -> {
				OrderItemDto itemDTO = new OrderItemDto();
				BeanUtils.copyProperties(item, itemDTO);
				itemDTO.setProductId(item.getProduct().getId());
				itemDTO.setProductName(item.getProduct().getName());
				return itemDTO;
			}).collect(Collectors.toList());

			dto.setItems(itemDTOs);
			return dto;
		});
	}

	public Map<String, Long> getOrderStatusAnalytics() {
		List<Object[]> results = orderRepository.getOrderStatusCounts();
		return results.stream().collect(Collectors.toMap(r -> r[0].toString(), // status name
				r -> (Long) r[1] // count
		));
	}

	public Map<String, Integer> getCounts() {
		Map<String, Integer> map = new HashMap<>();
		map.put("customers", (int) userRepository.count() - 1);
		map.put("orders", (int) orderRepository.count());
		map.put("products", (int) productRepository.count());
		return map;
	}
	
	@CacheEvict(value = "orders", key = "#orderId")
	public Order cancelOrder(Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found"));

		if (order.getStatus() == OrderStatus.DELIVERED) {
			throw new RuntimeException("Delivered order cannot be cancelled");
		}

		if (order.getStatus() == OrderStatus.CANCELLED) {
			throw new RuntimeException("Order already cancelled");
		}

		for (OrderItem item : order.getItems()) {
			Product product = item.getProduct();
			product.setStock(product.getStock() + item.getQuantity());
			productRepository.save(product);
		}

		order.setStatus(OrderStatus.CANCELLED);
		Order cancelledOrder = orderRepository.save(order);

		// ✅ Send WebSocket notification after order cancelled
		Notification notification = new Notification();
		notification.setUserId(cancelledOrder.getUser().getId());
		notification.setOrderId(cancelledOrder.getId());
		notification.setType("ORDER_STATUS");
		notification.setCreatedAt(LocalDateTime.now());
		notification.setMessage("Your order " + cancelledOrder.getId() + " has been cancelled.");

		// Save to DB and send via WebSocket
		impl.saveNotification(notification);
		messagingTemplate.convertAndSend("/topic/user/" + cancelledOrder.getUser().getId(), notification);

		return cancelledOrder;
	}
	
	public Double getTotalRevenue() {
	    return orderRepository.getTotalRevenue();
	}
	
}
