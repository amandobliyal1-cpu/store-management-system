
package com.store.controller;

import com.store.dto.InventoryResponseDTO;
import com.store.service.InventoryService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Only ADMIN can create initial inventory
    @PostMapping("/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    public InventoryResponseDTO addInventory(
            @PathVariable Long productId,
            @RequestBody Map<String, Integer> request) {

        return inventoryService.addInventory(
                productId,
                request.get("quantity"),
                request.get("reorderLevel")
        );
    }

    // Only ADMIN can manually add stock
    @PostMapping("/{productId}/stock-in")
    @PreAuthorize("hasRole('ADMIN')")
    public InventoryResponseDTO stockIn(
            @PathVariable Long productId,
            @RequestBody Map<String, Integer> request) {

        return inventoryService.stockIn(
                productId,
                request.get("quantity")
        );
    }

    // Only ADMIN can manually remove stock
    @PostMapping("/{productId}/stock-out")
    @PreAuthorize("hasRole('ADMIN')")
    public InventoryResponseDTO stockOut(
            @PathVariable Long productId,
            @RequestBody Map<String, Integer> request) {

        return inventoryService.stockOut(
                productId,
                request.get("quantity")
        );
    }

    // All authenticated employees can view inventory
    @GetMapping
    public List<InventoryResponseDTO> getAllInventory() {
        return inventoryService.getAllInventory();
    }

    // All authenticated employees can view low-stock inventory
    @GetMapping("/low-stock")
    public List<InventoryResponseDTO> getLowStockInventory() {
        return inventoryService.getLowStockInventory();
    }
}
