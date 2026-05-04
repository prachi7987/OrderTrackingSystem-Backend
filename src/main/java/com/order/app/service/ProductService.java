package com.order.app.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.order.app.dto.ProductRequest;
import com.order.app.dto.ProductResponse;
import com.order.app.model.Product;

public interface ProductService {

    
	public Page<ProductResponse> getAllProducts(String nameFilter, Double minPrice, Double maxPrice, Pageable pageable);

    ProductResponse getProductById(Long id);

    ProductResponse createProduct(ProductRequest request);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);
    
    public ProductResponse toggleProductStatus(Long id, boolean active);
    
    Page<ProductResponse> getAllProductsForCustomer(Pageable pageable);
    
    public List<ProductResponse> getProductsByCategory(String category);
    List<ProductResponse> searchProductsByCategory(String category, String keyword);
    
}
