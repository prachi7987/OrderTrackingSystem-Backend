package com.order.app.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequest {
	@NotNull(message = "User ID is required")
	private Long userId;

	@NotEmpty(message = "At least one order item is required")
	private List<OrderItemRequest> items;
}