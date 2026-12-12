
package com.store.service;

import com.store.dto.SaleReturnItemRequestDTO;
import com.store.dto.SaleReturnItemResponseDTO;
import com.store.dto.SaleReturnRequestDTO;
import com.store.dto.SaleReturnResponseDTO;
import com.store.entity.Inventory;
import com.store.entity.Sale;
import com.store.entity.SaleItem;
import com.store.entity.SaleReturn;
import com.store.entity.SaleReturnItem;
import com.store.entity.User;
import com.store.enums.ReturnStatus;
import com.store.enums.SaleStatus;
import com.store.exception.ResourceNotFoundException;
import com.store.repository.InventoryRepository;
import com.store.repository.SaleItemRepository;
import com.store.repository.SaleRepository;
import com.store.repository.SaleReturnItemRepository;
import com.store.repository.SaleReturnRepository;
import com.store.repository.UserRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class SaleReturnService {

    private final SaleReturnRepository saleReturnRepository;
    private final SaleReturnItemRepository saleReturnItemRepository;
    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;

    public SaleReturnService(
            SaleReturnRepository saleReturnRepository,
            SaleReturnItemRepository saleReturnItemRepository,
            SaleRepository saleRepository,
            SaleItemRepository saleItemRepository,
            InventoryRepository inventoryRepository,
            UserRepository userRepository) {

        this.saleReturnRepository = saleReturnRepository;
        this.saleReturnItemRepository = saleReturnItemRepository;
        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
        this.inventoryRepository = inventoryRepository;
        this.userRepository = userRepository;
    }

    private User getLoggedInUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException("Authenticated employee account not found"));
    }

    private SaleReturnResponseDTO convertToDTO(SaleReturn saleReturn) {

        List<SaleReturnItemResponseDTO> itemDTOs =
                saleReturnItemRepository.findBySaleReturnId(saleReturn.getId())
                        .stream()
                        .map(item -> {
                            SaleItem saleItem = item.getSaleItem();

                            return new SaleReturnItemResponseDTO(
                                    item.getId(),
                                    saleItem.getId(),
                                    saleItem.getProduct().getId(),
                                    saleItem.getProduct().getName(),
                                    saleItem.getProduct().getSku(),
                                    item.getQuantity(),
                                    item.getUnitPrice(),
                                    item.getGstRate(),
                                    item.getSubtotal(),
                                    item.getTaxAmount()
                            );
                        })
                        .toList();

        SaleReturnResponseDTO dto = new SaleReturnResponseDTO(
                saleReturn.getId(),
                saleReturn.getSale().getId(),
                saleReturn.getReturnDate(),
                saleReturn.getSubtotal(),
                saleReturn.getTaxAmount(),
                saleReturn.getTotalRefund(),
                saleReturn.getStatus(),
                saleReturn.getRequestedBy() == null
                        ? null : saleReturn.getRequestedBy().getId(),
                itemDTOs
        );

        dto.setInvoiceNumber(saleReturn.getSale().getInvoiceNumber());
        dto.setReturnReason(saleReturn.getReturnReason());
        dto.setReturnDescription(saleReturn.getReturnDescription());

        return dto;
    }

    @Transactional(readOnly = true)
    public List<com.store.dto.ReturnableSaleItemDTO> getReturnableItemsByInvoice(
            String invoiceNumber) {

        Sale sale = findByInvoiceNumber(invoiceNumber);

        if (sale.getStatus() == SaleStatus.VOIDED) {
            throw new IllegalArgumentException(
                    "Returns cannot be processed against a voided sale");
        }

        return saleItemRepository.findBySaleId(sale.getId())
                .stream()
                .map(item -> {

                    Long returned =
                            saleReturnItemRepository.sumNonRejectedReturnedQuantity(item.getId());

                    int returnedQty = returned == null ? 0 : returned.intValue();

                    int remaining = Math.max(
                            0,
                            item.getQuantity() - returnedQty
                    );

                    com.store.dto.ReturnableSaleItemDTO dto =
                            new com.store.dto.ReturnableSaleItemDTO(
                                    sale.getId(),
                                    item.getId(),
                                    sale.getSaleDate(),
                                    sale.getCustomer() == null
                                            ? null : sale.getCustomer().getName(),
                                    item.getQuantity(),
                                    returnedQty,
                                    remaining,
                                    item.getUnitPrice(),
                                    item.getGstRate()
                            );

                    dto.setInvoiceNumber(sale.getInvoiceNumber());
                    dto.setProductName(item.getProduct().getName());
                    dto.setSku(item.getProduct().getSku());

                    return dto;
                })
                .toList();
    }

    private Sale findByInvoiceNumber(String invoiceNumber) {

        String value = invoiceNumber.trim().toUpperCase();
        String idPart = value.substring(value.lastIndexOf('-') + 1);

        if (!value.matches("INV-\\d{4}-\\d{1,18}")) {
            throw new IllegalArgumentException(
                    "Enter the invoice number like INV-2026-001");
        }

        return saleRepository.findById(Long.parseLong(idPart))
                .filter(sale -> sale.getInvoiceNumber().equals(value))
                .orElseThrow(() ->
                        new ResourceNotFoundException("Invoice not found: " + value));
    }

    @Transactional
    public SaleReturnResponseDTO createSaleReturn(SaleReturnRequestDTO request) {

        User actor = getLoggedInUser();

        Sale sale = saleRepository.findByIdForUpdate(request.getSaleId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Sale not found with id: " + request.getSaleId()));

        if (sale.getStatus() == SaleStatus.VOIDED) {
            throw new IllegalArgumentException(
                    "Returns cannot be processed against a voided sale");
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one return item is required");
        }

        BigDecimal totalSubtotal = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;

        Set<Long> processedSaleItemIds = new HashSet<>();
        List<SaleReturnItem> returnItems = new ArrayList<>();

        for (SaleReturnItemRequestDTO itemRequest : request.getItems()) {

            if (itemRequest.getSaleItemId() == null
                    || itemRequest.getQuantity() == null
                    || itemRequest.getQuantity() <= 0) {

                throw new IllegalArgumentException(
                        "Valid sale item ID and return quantity are required");
            }

            Long saleItemId = itemRequest.getSaleItemId();

            if (!processedSaleItemIds.add(saleItemId)) {
                throw new IllegalArgumentException(
                        "Duplicate sale item ID in return request: " + saleItemId);
            }

            SaleItem saleItem = saleItemRepository.findById(saleItemId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Sale item not found with id: " + saleItemId));

            if (!saleItem.getSale().getId().equals(sale.getId())) {
                throw new IllegalArgumentException(
                        "Sale item does not belong to sale id: " + sale.getId());
            }

            Long returnedBefore =
                    saleReturnItemRepository.sumNonRejectedReturnedQuantity(saleItemId);

            int remaining = saleItem.getQuantity()
                    - (returnedBefore == null ? 0 : returnedBefore.intValue());

            int returnQuantity = itemRequest.getQuantity();

            if (returnQuantity > remaining) {
                throw new IllegalArgumentException(
                        "Cannot return " + returnQuantity
                                + " units. Remaining returnable quantity: " + remaining);
            }

            BigDecimal subtotal = saleItem.getUnitPrice()
                    .multiply(BigDecimal.valueOf(returnQuantity))
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal taxAmount = subtotal
                    .multiply(saleItem.getGstRate())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            totalSubtotal = totalSubtotal.add(subtotal);
            totalTax = totalTax.add(taxAmount);

            SaleReturnItem returnItem = new SaleReturnItem();

            returnItem.setSaleItem(saleItem);
            returnItem.setQuantity(returnQuantity);
            returnItem.setUnitPrice(saleItem.getUnitPrice());
            returnItem.setGstRate(saleItem.getGstRate());
            returnItem.setSubtotal(subtotal);
            returnItem.setTaxAmount(taxAmount);

            returnItems.add(returnItem);
        }

        SaleReturn saleReturn = new SaleReturn();

        saleReturn.setSale(sale);
        saleReturn.setReturnDate(LocalDateTime.now());
        saleReturn.setSubtotal(totalSubtotal);
        saleReturn.setTaxAmount(totalTax);
        saleReturn.setTotalRefund(totalSubtotal.add(totalTax));
        saleReturn.setRequestedBy(actor);
        saleReturn.setStatus(ReturnStatus.COMPLETED);
        saleReturn.setReturnReason(request.getReturnReason().trim());

        String description = request.getReturnDescription();

        saleReturn.setReturnDescription(
                description == null || description.isBlank()
                        ? null : description.trim()
        );

        SaleReturn saved = saleReturnRepository.save(saleReturn);

        for (SaleReturnItem item : returnItems) {
            item.setSaleReturn(saved);
        }

        saleReturnItemRepository.saveAll(returnItems);

        // Restore inventory immediately because the return is completed.
        restoreInventory(returnItems);

        return convertToDTO(saved);
    }

    private void restoreInventory(List<SaleReturnItem> returnItems) {

        Map<Long, Integer> quantities = new HashMap<>();

        for (SaleReturnItem item : returnItems) {
            quantities.merge(
                    item.getSaleItem().getProduct().getId(),
                    item.getQuantity(),
                    Integer::sum
            );
        }

        Map<Long, Inventory> locked = new HashMap<>();

        quantities.keySet().stream().sorted().forEach(productId -> {

            Inventory inventory =
                    inventoryRepository.findByProductIdForUpdate(productId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Inventory not found for product id: " + productId));

            locked.put(productId, inventory);
        });

        quantities.forEach((productId, quantity) -> {

            Inventory inventory = locked.get(productId);

            inventory.setQuantity(inventory.getQuantity() + quantity);

            inventoryRepository.save(inventory);
        });
    }

    @Transactional(readOnly = true)
    public List<SaleReturnResponseDTO> getMySaleReturnRequests() {

        User actor = getLoggedInUser();

        return saleReturnRepository.findByRequestedById(actor.getId())
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SaleReturnResponseDTO> getAllSaleReturns() {

        return saleReturnRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
}
