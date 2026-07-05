// src/main/java/com/example/productservice/service/ProductService.java

package com.example.productservice.service;

import com.example.productservice.dto.ProductCreateDTO;
import com.example.productservice.dto.ProductResponseDTO;
import com.example.productservice.dto.ProductUpdateDTO;
import com.example.productservice.entity.Product;
import com.example.productservice.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    /**
     * Lấy sản phẩm theo ID với caching
     * Cache-aside pattern: kiểm tra cache trước, nếu không có thì query DB
     */
    @Cacheable(value = "products", key = "#id", unless = "#result == null")
    public Product getProductById(Long id) {
        logger.info("🔄 Querying database for product id: {}", id);
        long startTime = System.currentTimeMillis();

        Product product = productRepository.findById(id).orElse(null);

        long endTime = System.currentTimeMillis();
        logger.info("⏱️ DB Query took: {} ms", (endTime - startTime));

        return product;
    }

    /**
     * Lấy sản phẩm và trả về DTO
     */
    public ProductResponseDTO getProductDTOById(Long id) {
        Product product = getProductById(id);
        return ProductResponseDTO.fromEntity(product);
    }

    /**
     * Tạo sản phẩm mới từ CreateDTO
     */
    @Transactional
    public ProductResponseDTO createProduct(ProductCreateDTO createDTO) {
        logger.info("📝 Creating new product: {}", createDTO.getName());

        Product product = new Product();
        product.setName(createDTO.getName());
        product.setDescription(createDTO.getDescription());
        product.setImageUrl(createDTO.getImageUrl());
        product.setPrice(createDTO.getPrice());
        product.setStockQuantity(createDTO.getStockQuantity());
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        Product saved = productRepository.save(product);
        logger.info("✅ Product created with id: {}", saved.getId());

        return new ProductResponseDTO(saved);
    }

    /**
     * Cập nhật sản phẩm và xóa cache
     */
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public ProductResponseDTO updateProduct(Long id, ProductUpdateDTO updateDTO) {
        logger.info("🔄 Updating product id: {} - Cache will be evicted", id);

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        // Cập nhật các trường không null
        if (updateDTO.getName() != null) {
            existingProduct.setName(updateDTO.getName());
        }
        if (updateDTO.getDescription() != null) {
            existingProduct.setDescription(updateDTO.getDescription());
        }
        if (updateDTO.getImageUrl() != null) {
            existingProduct.setImageUrl(updateDTO.getImageUrl());
        }
        if (updateDTO.getPrice() != null) {
            existingProduct.setPrice(updateDTO.getPrice());
        }
        if (updateDTO.getStockQuantity() != null) {
            existingProduct.setStockQuantity(updateDTO.getStockQuantity());
        }

        existingProduct.setUpdatedAt(LocalDateTime.now());

        Product updated = productRepository.save(existingProduct);
        logger.info("✅ Product updated successfully, cache evicted for id: {}", id);

        return new ProductResponseDTO(updated);
    }

    /**
     * Xóa sản phẩm và xóa cache
     */
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Long id) {
        logger.info("🗑️ Deleting product id: {} - Cache will be evicted", id);

        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }

        productRepository.deleteById(id);
        logger.info("✅ Product deleted successfully, cache evicted for id: {}", id);
    }
}