package com.order.app.controller;

import com.order.app.dto.ProductRequest;
import com.order.app.dto.ProductResponse;
import com.order.app.exception.ResourceNotFoundException;
import com.order.app.model.Product;
import com.order.app.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:4200", allowedHeaders = "*", allowCredentials = "true")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/admin")
    public Map<String, Object> getAllProducts(
            @RequestParam(required = false) String nameFilter,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending()); // ✅ Add sorting manually

        Page<ProductResponse> productPage = productService.getAllProducts(nameFilter, minPrice, maxPrice, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("content", productPage.getContent());
        response.put("currentPage", productPage.getNumber());
        response.put("totalItems", productPage.getTotalElements());
        response.put("totalPages", productPage.getTotalPages());

        return response;
    }

    
    @GetMapping("/customer")
    public Map<String, Object> getAllProductsForCustomer(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<ProductResponse> productPage = productService.getAllProductsForCustomer(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("content", productPage.getContent());
        response.put("currentPage", productPage.getNumber());
        response.put("totalItems", productPage.getTotalElements());
        response.put("totalPages", productPage.getTotalPages());
        //System.err.print("products "+response);
        return response;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@Valid @PathVariable Long id) {
        return new ResponseEntity<ProductResponse>(productService.getProductById(id),HttpStatus.OK);
    }
    
    
    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponse> addProduct(
            @RequestPart("product") ProductRequest request,
            @RequestPart("imageFile") MultipartFile file) {
        request.setImageFile(file);
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(productService.createProduct(request));
    }

    
    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponse> updateProduct(@Valid
            @PathVariable Long id,
            @RequestPart("product") ProductRequest request,
            @RequestPart(value = "imageFile", required = false) MultipartFile file) {

        request.setImageFile(file);
        ProductResponse updatedProduct = productService.updateProduct(id, request);
        return ResponseEntity.ok(updatedProduct);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Product deleted successfully");
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(400).body(Map.of("error", ex.getMessage()));
        }
    }
    
    @PutMapping("/status/{id}")
    public ResponseEntity<ProductResponse> toggleProductStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        ProductResponse updatedProduct = productService.toggleProductStatus(id, active);
        return ResponseEntity.ok(updatedProduct);
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductResponse>> getProductsByCategory(@PathVariable String category) {
        List<ProductResponse> response = productService.getProductsByCategory(category);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category/{category}/search")
    public ResponseEntity<List<ProductResponse>> searchProductsByCategory(
            @PathVariable String category,
            @RequestParam String keyword) {

        List<ProductResponse> response = productService.searchProductsByCategory(category, keyword);
        return ResponseEntity.ok(response);
    }

}
