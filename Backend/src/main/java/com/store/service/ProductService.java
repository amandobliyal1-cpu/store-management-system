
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

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;
    private final SaleItemRepository saleItemRepository;
    private final JdbcTemplate jdbcTemplate;

    // Constructor Injection
    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            InventoryRepository inventoryRepository,
            SaleItemRepository saleItemRepository,
            JdbcTemplate jdbcTemplate) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.inventoryRepository = inventoryRepository;
        this.saleItemRepository = saleItemRepository;
        this.jdbcTemplate = jdbcTemplate;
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

    // Generate category-based SKU independently of Product ID
    private String generateSku(Category category) {

        // Lock category row
        Category lockedCategory = categoryRepository
                .findByIdForSkuUpdate(category.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found!")
                );

        // Generate category prefix
        String prefix = lockedCategory.getName()
                .replaceAll("[^A-Za-z0-9]", "")
                .toUpperCase(Locale.ROOT);

        prefix = prefix.length() > 4
                ? prefix.substring(0, 4)
                : prefix;

        if (prefix.isBlank()) {
            prefix = "ITEM";
        }

        // Create sequence if it doesn't exist
        jdbcTemplate.update("""
                INSERT INTO category_sku_sequences
                (category_id, next_number)
                VALUES (?, 1)
                ON DUPLICATE KEY UPDATE
                category_id = VALUES(category_id)
                """, lockedCategory.getId());

        // Get next available number with row lock
        Long nextNumber = jdbcTemplate.queryForObject(
                """
                SELECT next_number
                FROM category_sku_sequences
                WHERE category_id = ?
                FOR UPDATE
                """,
                Long.class,
                lockedCategory.getId()
        );

        // Increment sequence
        jdbcTemplate.update(
                """
                UPDATE category_sku_sequences
                SET next_number = next_number + 1
                WHERE category_id = ?
                """,
                lockedCategory.getId()
        );

        return prefix + "-" +
                String.format(Locale.ROOT, "%05d", nextNumber);
    }

    // Add Product
    public ProductResponseDTO addProduct(ProductRequestDTO dto) {

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found!")
                );

        Product product = new Product();

        product.setName(dto.getName());
        product.setSku(generateSku(category));
        product.setDescription(dto.getDescription());
        product.setSellingPrice(dto.getSellingPrice());
        product.setCostPrice(dto.getCostPrice());
        product.setGstRate(dto.getGstRate());
        product.setCategory(category);

        Product savedProduct = productRepository.save(product);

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

        // Generate a new category-based SKU only if category changes
        if (existingProduct.getCategory() == null ||
                !existingProduct.getCategory().getId().equals(category.getId())) {

            existingProduct.setSku(generateSku(category));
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
            throw new IllegalArgumentException(
                    "This product is part of sales history and cannot be permanently deleted."
            );
        }

        inventoryRepository.deleteByProductId(id);
        productRepository.delete(product);
    }
}
