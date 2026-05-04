package com.order.app.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.order.app.model.Notification;
import com.order.app.repo.NotificationRepository;
import com.order.app.service.NotificationService;

@Service
public class NotificationServiceImpl implements NotificationService {
	@Autowired
	private NotificationRepository repo;

	// Save notification
	public Notification saveNotification(Notification notification) {
		return repo.save(notification);
	}

	// Get notifications for user
	public List<Notification> getUserNotifications(Long userId) {
		return repo.findByUserIdOrderByCreatedAtDesc(userId);
	}

	// Get global notifications
	public List<Notification> getGlobalNotifications() {
		return repo.findByUserIdIsNullOrderByCreatedAtDesc();
	}

	public void markAllRead(Long userId) {
		repo.markAllAsRead(userId);
	}
}
