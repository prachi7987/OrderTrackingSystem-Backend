package com.order.app.kafka;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {

    private String message;
    private String type;
    private Long userId;
    private Long productId;
    private Long orderId;
}
