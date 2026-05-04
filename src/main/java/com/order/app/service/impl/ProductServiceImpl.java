package com.order.app.service.impl;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.order.app.dto.ProductRequest;
import com.order.app.dto.ProductResponse;
import com.order.app.enums.Role;
import com.order.app.exception.ResourceNotFoundException;
import com.order.app.model.Product;
import com.order.app.model.User;
import com.order.app.repo.OrderItemRepository;
import com.order.app.repo.ProductRepository;
import com.order.app.repo.UserRepository;
import com.order.app.service.FileStorageService;
import com.order.app.service.ProductService;
import com.order.app.utils.JwtToken;

@Service
public class ProductServiceImpl implements ProductService{
	@Autowired
    private ProductRepository productRepository;
	@Autowired
	private JwtToken jwtUtils;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private OrderItemRepository orderItemRepository;
	@Autowired
	private SimpMessagingTemplate messagingTemplate;
	
	private static final List<String> ALLOWED_TYPES = List.of(
	        "image/png",
	        "image/jpeg",
	        "image/jpg",
	        "image/gif",
	        "image/webp"
	    );

	@Override
	public Page<ProductResponse> getAllProducts(String nameFilter, Double minPrice, Double maxPrice, Pageable pageable) {
	    Page<Product> products;
	    

	    if (nameFilter != null && minPrice != null && maxPrice != null) {
	        products = productRepository.findByNameContainingIgnoreCaseAndPriceBetweenAndIsActiveTrue(
	            nameFilter, minPrice, maxPrice, pageable);
	    } else if (nameFilter != null) {
	        products = productRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(nameFilter, pageable);
	    } else if (minPrice != null && maxPrice != null) {
	        products = productRepository.findByPriceBetweenAndIsActiveTrue(minPrice, maxPrice, pageable);
	    } else {
	    	 products = productRepository.findAll(pageable);
	    }

	    return products.map(product -> {
	        ProductResponse response = new ProductResponse();
	        BeanUtils.copyProperties(product, response);
	        return response;
	    });
	}



    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        ProductResponse response = new ProductResponse();
        BeanUtils.copyProperties(product, response);
        return response;
    }

    @Override
    public ProductResponse createProduct(ProductRequest request) {
    	
    	 if (request.getStock() == 0 || request.getStock() <= 0) {
    	        throw new RuntimeException("Stock must be greater than 0");
    	    }
    	 
    	 if (request.getPrice() <= 0 || request.getStock() <= 0) {
    		    throw new IllegalArgumentException("Price and stock must be greater than 0");
    		}


        Product product = new Product();
        BeanUtils.copyProperties(request, product, "imageFile");
        
        product.setCategory(request.getCategory());

        MultipartFile file = request.getImageFile();
        if (file != null && !file.isEmpty()) {
        	
        	if (!ALLOWED_TYPES.contains(file.getContentType())) {
                throw new IllegalStateException("Invalid file type. Only PNG, JPG, JPEG,WEBP, GIF are allowed.");
            }
        	
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            try {
                Path uploadDir = Paths.get("uploads");
                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                }
                Path path = uploadDir.resolve(fileName);
                Files.write(path, file.getBytes());

                product.setImageUrl(fileName);
            } catch (IOException e) {
                throw new RuntimeException("File upload failed", e);
            }
        } else if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }

        Product savedProduct = productRepository.save(product);

        ProductResponse response = new ProductResponse();
        BeanUtils.copyProperties(savedProduct, response);
        return response;
    }



    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        
        if (request.getStock() == 0 || request.getStock() <= 0) {
	        throw new RuntimeException("Stock must be greater than 0");
	    }
        if (request.getPrice() <= 0 || request.getStock() <= 0) {
		    throw new IllegalArgumentException("Price and stock must be greater than 0");
		}


        BeanUtils.copyProperties(request, product, "id", "imageFile", "imageUrl");
        
        product.setCategory(request.getCategory());

        MultipartFile file = request.getImageFile();
        if (file != null && !file.isEmpty()) {
        	
        	if (!ALLOWED_TYPES.contains(file.getContentType())) {
                throw new IllegalStateException("Invalid file type. Only PNG, JPG, JPEG, GIF are allowed.");
            }
        	
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            try {
                Path uploadDir = Paths.get("uploads");
                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                }

                Path path = uploadDir.resolve(fileName);
                Files.write(path, file.getBytes());

                if (product.getImageUrl() != null) {
                    Path oldImagePath = uploadDir.resolve(product.getImageUrl());
                    Files.deleteIfExists(oldImagePath);
                }

                product.setImageUrl(fileName);
            } catch (IOException e) {
                throw new RuntimeException("File upload failed", e);
            }
        } else if (request.getImageUrl() != null) {

            product.setImageUrl(request.getImageUrl());
        }
        Product updated = productRepository.save(product);
        
        messagingTemplate.convertAndSend("/topic/products", updated);

        ProductResponse response = new ProductResponse();
        BeanUtils.copyProperties(updated, response);
        return response;
    }


    @Override
    public void deleteProduct(Long id) {
    	
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        
        long count = orderItemRepository.countByProductId(id);

        if (count > 0) {

            throw new IllegalStateException("Product not deleted because linked orders!");
        }
        else
        productRepository.delete(product);
    }
    
    
    @Override
    public ProductResponse toggleProductStatus(Long id, boolean active) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product with ID " + id + " not found"));

        product.setIsActive(active); // set directly
        
       
        Product updatedProduct = productRepository.save(product);
        
        messagingTemplate.convertAndSend("/topic/products", updatedProduct);

        ProductResponse response = new ProductResponse();
        BeanUtils.copyProperties(updatedProduct, response);
        return response;
    }

    @Override
    public Page<ProductResponse> getAllProductsForCustomer(Pageable pageable) {
        Page<Product> products = productRepository.findAllActiveNotDeleted(pageable);

        return products.map(product -> {
            ProductResponse response = new ProductResponse();
            BeanUtils.copyProperties(product, response);
            return response;
        });
    }
    @Override
    public List<ProductResponse> getProductsByCategory(String category) {
        List<Product> products = productRepository.findByIsActiveTrueAndCategory(category);

        // Mapping to DTO inside service
        return products.stream().map(product -> {
            ProductResponse pr = new ProductResponse();
            BeanUtils.copyProperties(product, pr);
            return pr;
        }).collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> searchProductsByCategory(String category, String keyword) {
        List<Product> products = productRepository.findByIsActiveTrueAndCategoryAndNameContainingIgnoreCase(category, keyword);

        return products.stream().map(product -> {
            ProductResponse pr = new ProductResponse();
            BeanUtils.copyProperties(product, pr);
            return pr;
        }).collect(Collectors.toList());
    }

}
