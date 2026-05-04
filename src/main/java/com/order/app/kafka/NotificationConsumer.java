package com.order.app.kafka;

import com.order.app.model.Notification;
import com.order.app.repo.NotificationRepository;
import lombok.RequiredArgsConstructor;
//import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationConsumer {

//    private final NotificationRepository notificationRepository;
//
//    @KafkaListener(
//            topics = {"order-status-changed", "stock-low"},
//            groupId = "notification-group"
//    )
//    public void consume(NotificationEvent event) {
//
//        Notification notification = new Notification();
//
//        notification.setMessage(event.getMessage());
//        notification.setType(event.getType());
//        notification.setUserId(event.getUserId());
//        notification.setProductId(event.getProductId());
//        notification.setOrderId(event.getOrderId());
//        notification.setRead(false);
//        
//        notificationRepository.save(notification);
//
//        System.out.println("Notification saved: " + event.getMessage());
//    }
}
