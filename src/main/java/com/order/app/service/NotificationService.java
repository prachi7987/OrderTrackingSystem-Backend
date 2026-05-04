package com.order.app.service;

import java.util.List;

import com.order.app.model.Notification;

public interface NotificationService {
	
	public Notification saveNotification(Notification notification);
	
	public List<Notification> getUserNotifications(Long userId);
	
	public List<Notification> getGlobalNotifications();
	
	 public void markAllRead(Long userId);
}
