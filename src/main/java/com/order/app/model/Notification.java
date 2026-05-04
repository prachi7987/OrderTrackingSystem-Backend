
package com.order.app.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message;

    private String type; // INFO, WARN, ERROR, etc.

    private Long userId; // optional, null for admin-wide notifications

    @Column(name = "`read`")
    private boolean read = false;

    private LocalDateTime createdAt = LocalDateTime.now();
    
    private Long productId;
    @Column(name = "order_id")  
    private Long orderId;
}
