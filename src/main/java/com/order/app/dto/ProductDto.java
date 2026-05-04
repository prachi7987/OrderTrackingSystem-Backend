package com.order.app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductDto {
	 @NotBlank(message = "Product name is required")
	    @Size(max = 100, message = "Product name must not exceed 100 characters")
	    private String name;

	    @Size(max = 500, message = "Description must not exceed 500 characters")
	    private String description;

	    @NotNull(message = "Price is required")
	    @Min(value = 1, message = "Price must be at least 1")
	    private Double price;

	    @NotNull(message = "Stock is required")
	    @Min(value = 0, message = "Stock cannot be negative")
	    private Integer stock;

	    private String imageUrl;
}
