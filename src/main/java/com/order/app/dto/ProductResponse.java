package com.order.app.dto;

import org.springframework.web.multipart.MultipartFile;

import jakarta.mail.Multipart;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ProductResponse {
	private Long id;
	@NotBlank(message = "Product name is required")
    private String name;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Price cannot be null")
    @Positive(message = "Price must be greater than 0")
    @Min(value = 1, message = "Price must be at least 1")
    private Double price;

    @Min(value = 0, message = "Stock cannot be negative")
    private int stock;
    
    private MultipartFile fileUrl;
    
    private String imageUrl;
    
    private Boolean isActive;
    
    @NotBlank(message = "Category is required")
    private String category;
}
