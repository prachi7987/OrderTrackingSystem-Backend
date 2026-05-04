package com.order.app.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import com.order.app.enums.OrderStatus;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderDto{

    @NotNull(message = "Order ID cannot be null")
    private Long id;

    @NotNull(message = "User ID cannot be null")
    private Long userId;

    @NotNull(message = "CreatedAt cannot be null")
    private LocalDateTime createdAt;

    @NotNull(message = "Total amount cannot be null")
    @Min(value = 1, message = "Total amount must be greater than 0")
    private Double totalAmount;

    @NotNull(message = "Order status is required")
    private OrderStatus status;

    @NotEmpty(message = "Order must contain at least one item")
    private List<OrderItemDto> items;
    
    @NotNull
    private String userName;
}
