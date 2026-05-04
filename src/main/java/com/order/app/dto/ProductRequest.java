package com.order.app.dto;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ProductRequest {
	@NotBlank(message = "Product name is required")
	private String name;

	@NotBlank(message = "Description is required")
	private String description;

	@NotNull(message = "Price cannot be null")
	@Positive(message = "Price must be greater than zero")
	@Min(value = 1, message = "Price must be at least 1")
	private Double price;

	@Min(value = 0, message = "Stock cannot be negative")
	private int stock;

	private MultipartFile imageFile;
	
	private String imageUrl;
	
	private String category;
	
}
