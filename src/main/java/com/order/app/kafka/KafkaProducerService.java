package com.order.app.kafka;

import lombok.RequiredArgsConstructor;
//import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
//@RequiredArgsConstructor
public class KafkaProducerService {

//    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;
//
//    public void sendOrderStatus(Long orderId, Long userId, String status){
//
//        NotificationEvent event = new NotificationEvent(
//                "Order " + orderId + " is " + status,
//                "ORDER_STATUS",
//                userId,
//                null,
//                orderId
//        );
//
//        kafkaTemplate.send("order-status-changed", event);
//    }
//
//    public void sendStockLow(Long productId){
//
//        NotificationEvent event = new NotificationEvent(
//                "Stock low for product " + productId,
//                "STOCK_LOW",
//                null,
//                productId,
//                null
//        );
//
//        kafkaTemplate.send("stock-low", event);
//    }
}
