
package com.store.controller;

import com.store.dto.ApiResponse;
import com.store.dto.ProductRequestDTO;
import com.store.dto.ProductResponseDTO;
import com.store.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ADMIN can add products

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ProductResponseDTO> addProduct(
            @Valid @RequestBody ProductRequestDTO dto) {

        ProductResponseDTO product = productService.addProduct(dto);

        return new ApiResponse<>(
                "Product created successfully",
                product
        );
    }

    // All authenticated employees can view products
    @GetMapping
    public ApiResponse<List<ProductResponseDTO>> getAllProducts() {

        List<ProductResponseDTO> products =
                productService.getAllProducts();

        return new ApiResponse<>(
                "Products fetched successfully",
                products
        );
    }

    // All authenticated employees can view a product
    @GetMapping("/{id}")
    public ApiResponse<ProductResponseDTO> getProductById(
            @PathVariable Long id) {

        ProductResponseDTO product =
                productService.getProductById(id);

        return new ApiResponse<>(
                "Product fetched successfully",
                product
        );
    }

    // Only ADMIN can update products/prices
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ProductResponseDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO dto) {

        ProductResponseDTO product =
                productService.updateProduct(id, dto);

        return new ApiResponse<>(
                "Product updated successfully",
                product
        );
    }

    // Only ADMIN can delete products
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<String> deleteProduct(
            @PathVariable Long id) {

        productService.deleteProduct(id);

        return new ApiResponse<>(
                "Product deleted successfully",
                null
        );
    }
}
