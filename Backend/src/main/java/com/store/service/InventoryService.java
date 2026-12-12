
package com.store.service;

import com.store.dto.InventoryResponseDTO;
import com.store.entity.Inventory;
import com.store.entity.Product;
import com.store.exception.DuplicateResourceException;
import com.store.exception.ResourceNotFoundException;
import com.store.repository.InventoryRepository;
import com.store.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductRepository productRepository) {

        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    // Convert Inventory entity into DTO
    private InventoryResponseDTO convertToDTO(Inventory inventory) {

        Product product = inventory.getProduct();

        return new InventoryResponseDTO(
                inventory.getId(),
                inventory.getQuantity(),
                inventory.getReorderLevel(),
                product.getId(),
                product.getName(),
                product.getSku()
        );
    }

    // Add initial inventory
    public InventoryResponseDTO addInventory(
            Long productId,
            Integer quantity,
            Integer reorderLevel) {

        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative or null");
        }

        if (reorderLevel == null || reorderLevel < 0) {
            throw new IllegalArgumentException(
                    "Reorder level cannot be negative or null");
        }

        if (inventoryRepository.existsByProductId(productId)) {
            throw new DuplicateResourceException(
                    "Inventory already exists for this product");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + productId));

        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setQuantity(quantity);
        inventory.setReorderLevel(reorderLevel);

        Inventory savedInventory = inventoryRepository.save(inventory);

        return convertToDTO(savedInventory);
    }

    // Increase stock
    public InventoryResponseDTO stockIn(Long productId, Integer quantity) {

        validateStockQuantity(quantity);

        Inventory inventory = getInventoryEntityForUpdate(productId);

        inventory.setQuantity(inventory.getQuantity() + quantity);

        Inventory updatedInventory = inventoryRepository.save(inventory);

        return convertToDTO(updatedInventory);
    }

    // Decrease stock
    public InventoryResponseDTO stockOut(Long productId, Integer quantity) {

        validateStockQuantity(quantity);

        Inventory inventory = getInventoryEntityForUpdate(productId);

        if (inventory.getQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock available");
        }

        inventory.setQuantity(inventory.getQuantity() - quantity);

        Inventory updatedInventory = inventoryRepository.save(inventory);

        return convertToDTO(updatedInventory);
    }

    // Internal method to get Inventory entity
    private Inventory getInventoryEntityByProductId(Long productId) {

        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for product id: " + productId));
    }

    private Inventory getInventoryEntityForUpdate(Long productId) {
        return inventoryRepository.findByProductIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for product id: " + productId));
    }

    // Get all inventory
    @Transactional(readOnly = true)
    public List<InventoryResponseDTO> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get low stock inventory
    @Transactional(readOnly = true)
    public List<InventoryResponseDTO> getLowStockInventory() {

        return inventoryRepository.findAll()
                .stream()
                .filter(inventory ->
                        inventory.getQuantity() <= inventory.getReorderLevel())
                .map(this::convertToDTO)
                .toList();
    }

    // Validate stock quantity
    private void validateStockQuantity(Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Stock quantity must be greater than zero");
        }
    }
}
