package com.order.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.order.app.model.Notification;
import com.order.app.model.Product;
import com.order.app.repo.ProductRepository;
import com.order.app.service.NotificationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:4200", allowedHeaders = "*", allowCredentials = "true")
public class NotificationController {

	@Autowired
	private NotificationService notificationService;

	@Autowired
	private SimpMessagingTemplate messagingTemplate;
	@Autowired
	private ProductRepository productRepo;

	@PostMapping("/send")
	public Notification sendNotification(@Valid @RequestBody Notification notification) {
		Notification saved = notificationService.saveNotification(notification);

		messagingTemplate.convertAndSend("/topic/notifications", saved);

		return saved;
	}

	@GetMapping("/user/{userId}")
	public List<Notification> getUserNotifications(@PathVariable Long userId) {
		return notificationService.getUserNotifications(userId);
	}

	@GetMapping("/global")
	public List<Notification> getGlobalNotifications() {
		return notificationService.getGlobalNotifications();
	}

	@PostMapping("/low-stock")
	public Notification sendLowStockNotification(@Valid @RequestBody Notification notification) {
		Product product = new Product();
		notification.setUserId(null);
		notification.setType("WARN");
		notification.setProductId(product.getId());
		System.err.println(product.getId());

		if (notification.getProductId() == null) {
			throw new RuntimeException("productId is required for clickable notification");
		}
		Notification saved = notificationService.saveNotification(notification);

		messagingTemplate.convertAndSend("/topic/admin", saved);

		return saved;
	}

	@GetMapping("/admin")
	public List<Notification> getAdminNotifications() {
		return notificationService.getGlobalNotifications();
	}

	@PostMapping("/mark-all-read")
	public ResponseEntity<?> markAllRead(@RequestParam Long userId) {
		notificationService.markAllRead(userId);
		return ResponseEntity.ok().body("All notifications marked as read");
	}
}
