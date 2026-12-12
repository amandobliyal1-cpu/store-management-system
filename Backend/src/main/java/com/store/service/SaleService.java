
package com.store.service;

import com.store.dto.SaleItemRequestDTO;
import com.store.dto.SaleItemResponseDTO;
import com.store.dto.SaleRequestDTO;
import com.store.dto.SaleResponseDTO;

import com.store.entity.Customer;
import com.store.entity.Inventory;
import com.store.entity.Product;
import com.store.entity.Sale;
import com.store.entity.SaleItem;
import com.store.entity.User;
import com.store.enums.SaleStatus;
import com.store.exception.ResourceNotFoundException;

import com.store.repository.CustomerRepository;
import com.store.repository.InventoryRepository;
import com.store.repository.ProductRepository;
import com.store.repository.SaleItemRepository;
import com.store.repository.SaleRepository;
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
import java.util.List;
import java.util.Map;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final DemoPaymentService demoPaymentService;

    public SaleService(
            SaleRepository saleRepository,
            SaleItemRepository saleItemRepository,
            ProductRepository productRepository,
            InventoryRepository inventoryRepository,
            CustomerRepository customerRepository,
            UserRepository userRepository,
            DemoPaymentService demoPaymentService) {

        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.demoPaymentService = demoPaymentService;
    }

    private User getLoggedInUser() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        String username = authentication.getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Logged-in employee not found"));
    }

    private boolean isAdmin(User user) {
        return user.getRole() == com.store.enums.Role.ADMIN;
    }

    private SaleResponseDTO convertToDTO(Sale sale) {

        List<SaleItemResponseDTO> items =
                saleItemRepository.findBySaleId(sale.getId())
                        .stream()
                        .map(item -> new SaleItemResponseDTO(
                                item.getId(),
                                item.getProduct().getId(),
                                item.getProduct().getName(),
                                item.getProduct().getSku(),
                                item.getQuantity(),
                                item.getOriginalUnitPrice(),
                                item.getDiscountPercentage(),
                                item.getDiscountAmount(),
                                item.getFestivalPromotion(),
                                item.getUnitPrice(),
                                item.getGstRate(),
                                item.getSubtotal(),
                                item.getTaxAmount()
                        ))
                        .toList();

        return new SaleResponseDTO(
                sale.getId(),
                sale.getSaleDate(),
                sale.getSubtotal(),
                sale.getTaxAmount(),
                sale.getTotalAmount(),
                sale.getPaymentMethod(),
                sale.getStatus() == null ? SaleStatus.COMPLETED : sale.getStatus(),
                sale.getVoidedAt(),
                sale.getVoidedBy() == null ? null : sale.getVoidedBy().getId(),

                sale.getCustomer() != null
                        ? sale.getCustomer().getId() : null,

                sale.getCustomer() != null
                        ? sale.getCustomer().getName() : null,

                sale.getCustomer() != null
                        ? sale.getCustomer().getPhone() : null,

                items
        );
    }

    // Create a new sale
    @Transactional
    public SaleResponseDTO createSale(SaleRequestDTO request) {

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "Sale must contain at least one product");
        }

        // Identify the authenticated employee
        User createdBy = getLoggedInUser();

        Customer customer = null;
        if (request.getCustomerId() != null) {
            customer = customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found with id: " + request.getCustomerId()));
        } else {
            String name = request.getCustomerName() == null || request.getCustomerName().isBlank() ? null : request.getCustomerName().trim();
            String phone = request.getCustomerPhone() == null || request.getCustomerPhone().isBlank() ? null : request.getCustomerPhone().trim();
            String email = request.getCustomerEmail() == null || request.getCustomerEmail().isBlank() ? null : request.getCustomerEmail().trim();

            // no details at all means a walk-in sale with no customer record
            if (name != null || phone != null || email != null) {
                if (phone != null) customer = customerRepository.findByPhone(phone).orElse(null);
                if (customer == null && email != null) customer = customerRepository.findByEmail(email).orElse(null);
                if (customer == null) {
                    customer = new Customer();
                    customer.setName("Walk-in");
                }
                // blank fields must not erase details that are already saved
                if (name != null) customer.setName(name);
                if (phone != null) customer.setPhone(phone);
                if (email != null) customer.setEmail(email);
                customer = customerRepository.save(customer);
            }
        }

        BigDecimal totalSubtotal = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;

        List<SaleItem> saleItems = new ArrayList<>();

        Map<Long, Inventory> inventories = new HashMap<>();
        Map<Long, Integer> requiredQuantities = new HashMap<>();

        for (SaleItemRequestDTO itemRequest : request.getItems()) {

            Product product = productRepository.findById(
                    itemRequest.getProductId()
            ).orElseThrow(() ->
                    new IllegalArgumentException(
                            "Product not found with id: "
                                    + itemRequest.getProductId()
                    ));

            Inventory inventory = inventoryRepository
                    .findByProductId(product.getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Inventory not found for product id: "
                                            + product.getId()
                            ));

            if (itemRequest.getQuantity() == null
                    || itemRequest.getQuantity() <= 0) {
                throw new IllegalArgumentException(
                        "Quantity must be greater than zero");
            }

            BigDecimal originalPrice = product.getSellingPrice();

            if (originalPrice == null
                    || originalPrice.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Invalid selling price for product: "
                                + product.getName()
                );
            }

            BigDecimal discountPercentage = BigDecimal.ZERO;
            BigDecimal discountAmount = BigDecimal.ZERO;
            BigDecimal discountedPrice = originalPrice.setScale(2, RoundingMode.HALF_UP);

            BigDecimal gstRate = product.getGstRate();

            if (gstRate == null
                    || gstRate.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Invalid GST rate for product: "
                                + product.getName());
            }

            BigDecimal subtotal = discountedPrice
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal taxAmount = subtotal
                    .multiply(gstRate)
                    .divide(
                            new BigDecimal("100"),
                            2,
                            RoundingMode.HALF_UP
                    );

            if (product.getCostPrice() == null
                    || product.getCostPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Invalid cost price for product: "
                                + product.getName()
                );
            }

            SaleItem saleItem = new SaleItem();

            saleItem.setProduct(product);
            saleItem.setQuantity(itemRequest.getQuantity());

            saleItem.setOriginalUnitPrice(originalPrice);
            saleItem.setDiscountPercentage(discountPercentage);
            saleItem.setDiscountAmount(discountAmount);
            saleItem.setFestivalPromotion(false);
            saleItem.setUnitPrice(discountedPrice);

            saleItem.setCostPrice(product.getCostPrice());

            saleItem.setGstRate(gstRate);
            saleItem.setSubtotal(subtotal);
            saleItem.setTaxAmount(taxAmount);

            saleItems.add(saleItem);

            totalSubtotal = totalSubtotal.add(subtotal);
            totalTax = totalTax.add(taxAmount);

            inventories.put(product.getId(), inventory);

            requiredQuantities.merge(
                    product.getId(),
                    itemRequest.getQuantity(),
                    Integer::sum
            );
        }

        // Acquire inventory locks in ascending product ID order to reduce deadlocks.
        requiredQuantities.keySet().stream().sorted().forEach(productId -> {
            Inventory locked = inventoryRepository.findByProductIdForUpdate(productId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Inventory not found for product id: " + productId));
            inventories.put(productId, locked);
        });

        // Validate stock before changing inventory
        for (Map.Entry<Long, Integer> entry
                : requiredQuantities.entrySet()) {

            Inventory inventory = inventories.get(entry.getKey());

            if (inventory.getQuantity() < entry.getValue()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product id: "
                                + entry.getKey()
                );
            }
        }

        // Create sale and record its creator
        Sale sale = new Sale();

        sale.setSaleDate(LocalDateTime.now());
        sale.setSubtotal(totalSubtotal);
        sale.setTaxAmount(totalTax);
        sale.setTotalAmount(totalSubtotal.add(totalTax));
        String paymentMethod = request.getPaymentMethod() == null ? "CASH" : request.getPaymentMethod().toUpperCase();
        if (!List.of("CASH", "CARD").contains(paymentMethod)) {
            throw new IllegalArgumentException("Unsupported payment method.");
        }
        demoPaymentService.consume(request.getPaymentReference(), paymentMethod, totalSubtotal.add(totalTax));
        sale.setPaymentMethod(paymentMethod);
        sale.setCustomer(customer);
        sale.setCreatedBy(createdBy);

        sale = saleRepository.save(sale);

        for (SaleItem item : saleItems) {
            item.setSale(sale);
        }

        saleItemRepository.saveAll(saleItems);

        // Deduct inventory after successful validation
        for (Map.Entry<Long, Integer> entry
                : requiredQuantities.entrySet()) {

            Inventory inventory = inventories.get(entry.getKey());

            inventory.setQuantity(
                    inventory.getQuantity() - entry.getValue()
            );

            inventoryRepository.save(inventory);
        }

        return convertToDTO(sale);
    }

    // ADMIN: all sales
    // CASHIER: only their own sales
    @Transactional(readOnly = true)
    public List<SaleResponseDTO> getAllSales() {

        User user = getLoggedInUser();

        List<Sale> sales;

        if (isAdmin(user)) {
            sales = saleRepository.findAll();
        } else {
            sales = saleRepository.findByCreatedBy_Id(user.getId());
        }

        return sales.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Only ADMIN can view full customer purchase history
    @Transactional(readOnly = true)
    public List<SaleResponseDTO> getSalesByCustomerId(Long customerId) {

        User user = getLoggedInUser();

        if (!isAdmin(user)) {
            throw new AccessDeniedException(
                    "You do not have permission to view customer purchase history");
        }

        if (!customerRepository.existsById(customerId)) {
            throw new IllegalArgumentException(
                    "Customer not found with id: " + customerId
            );
        }

        return saleRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
}
