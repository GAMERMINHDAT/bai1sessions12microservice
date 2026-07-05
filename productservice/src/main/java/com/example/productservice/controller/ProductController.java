package com.example.productservice.controller;

import com.example.productservice.dto.ProductCreateDTO;
import com.example.productservice.dto.ProductResponseDTO;
import com.example.productservice.dto.ProductUpdateDTO;
import com.example.productservice.service.ProductService;
import jakarta.validation.Valid;  // ✅ ĐÚNG cho Spring Boot 3.x
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductService productService;

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProduct(@PathVariable Long id) {
        long startTime = System.currentTimeMillis();

        logger.info("📥 Received request for product id: {}", id);
        ProductResponseDTO product = productService.getProductDTOById(id);

        long endTime = System.currentTimeMillis();
        logger.info("⏱️ Total response time: {} ms", (endTime - startTime));

        if (product != null) {
            return ResponseEntity.ok(product);
        } else {
            logger.warn("⚠️ Product not found with id: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(
            @Valid @RequestBody ProductCreateDTO createDTO) {  // ✅ Sử dụng @Valid
        logger.info("📝 Creating new product: {}", createDTO.getName());
        ProductResponseDTO created = productService.createProduct(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductUpdateDTO updateDTO) {  // ✅ Sử dụng @Valid
        logger.info("🔄 Updating product id: {}", id);
        ProductResponseDTO updated = productService.updateProduct(id, updateDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        logger.info("🗑️ Deleting product id: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}