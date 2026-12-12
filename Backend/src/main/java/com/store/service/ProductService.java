
package com.store.service;

import com.store.exception.ResourceNotFoundException;

import com.store.dto.ProductRequestDTO;
import com.store.dto.ProductResponseDTO;

import com.store.entity.Category;
import com.store.entity.Product;

import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import com.store.repository.InventoryRepository;
import com.store.repository.SaleItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;
    private final SaleItemRepository saleItemRepository;

    // Constructor Injection
    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            InventoryRepository inventoryRepository,
            SaleItemRepository saleItemRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.inventoryRepository = inventoryRepository;
        this.saleItemRepository = saleItemRepository;
    }

    // Convert Product Entity into ProductResponseDTO
    private ProductResponseDTO convertToDTO(Product product) {

        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getDescription(),
                product.getSellingPrice(),
                product.getCostPrice(),
                product.getGstRate(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                null,
                null
        );
    }

    private String generateSku(Category category, Long productId) {
        String prefix = category.getName().replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
        prefix = prefix.length() > 4 ? prefix.substring(0, 4) : prefix;
        if (prefix.isBlank()) prefix = "ITEM";
        return prefix + "-" + String.format(Locale.ROOT, "%05d", productId);
    }

    // Add Product
    public ProductResponseDTO addProduct(ProductRequestDTO dto) {

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found!")
                );

        Product product = new Product();

        product.setName(dto.getName());
        product.setSku("TMP-" + UUID.randomUUID());
        product.setDescription(dto.getDescription());
        product.setSellingPrice(dto.getSellingPrice());
        product.setCostPrice(dto.getCostPrice());
        product.setGstRate(dto.getGstRate());
        product.setCategory(category);

        Product savedProduct = productRepository.save(product);
        savedProduct.setSku(generateSku(category, savedProduct.getId()));
        savedProduct = productRepository.save(savedProduct);

        return convertToDTO(savedProduct);
    }

    // Get All Products
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get Product By ID
    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id
                        )
                );

        return convertToDTO(product);
    }

    // Update Product
    public ProductResponseDTO updateProduct(
            Long id, ProductRequestDTO dto) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id
                        )
                );

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found!")
                );

        if (existingProduct.getCategory() == null || !existingProduct.getCategory().getId().equals(category.getId())) {
            existingProduct.setSku(generateSku(category, existingProduct.getId()));
        }
        existingProduct.setName(dto.getName());
        existingProduct.setDescription(dto.getDescription());
        existingProduct.setSellingPrice(dto.getSellingPrice());
        existingProduct.setCostPrice(dto.getCostPrice());
        existingProduct.setGstRate(dto.getGstRate());
        existingProduct.setCategory(category);

        Product updatedProduct = productRepository.save(existingProduct);

        return convertToDTO(updatedProduct);
    }

    // Delete Product
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id
                        )
                );

        if (saleItemRepository.existsByProductId(id)) {
            throw new IllegalArgumentException("This product is part of sales history and cannot be permanently deleted.");
        }
        inventoryRepository.deleteByProductId(id);
        productRepository.delete(product);
    }
}
