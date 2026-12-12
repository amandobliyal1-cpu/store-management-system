
package com.store.service;

import com.store.dto.CustomerRequestDTO;
import com.store.dto.CustomerResponseDTO;
import com.store.entity.Customer;
import com.store.repository.CustomerRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Convert Customer entity to Response DTO
    private CustomerResponseDTO convertToDTO(Customer customer) {

        return new CustomerResponseDTO(
                customer.getId(),
                customer.getName(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getAddress()
        );
    }

    // Get all customers
    public List<CustomerResponseDTO> getAllCustomers() {

        return customerRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Update customer
    public CustomerResponseDTO updateCustomer(
            Long id,
            CustomerRequestDTO request) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found with id: " + id
                        ));

        if (request.getPhone() != null && !request.getPhone().isBlank()
                && customerRepository.existsByPhone(request.getPhone().trim())
                && !request.getPhone().trim().equals(customer.getPhone())) {

            throw new IllegalArgumentException(
                    "Customer phone number already exists"
            );
        }

        if (request.getEmail() != null
                && !request.getEmail().isBlank()
                && customerRepository.existsByEmail(request.getEmail())
                && !request.getEmail().equals(customer.getEmail())) {

            throw new IllegalArgumentException(
                    "Customer email already exists"
            );
        }

        customer.setName(request.getName().trim());
        customer.setPhone(request.getPhone() == null || request.getPhone().isBlank() ? null : request.getPhone().trim());
        customer.setEmail(request.getEmail() == null || request.getEmail().isBlank() ? null : request.getEmail().trim());
        customer.setAddress(request.getAddress());

        Customer updatedCustomer = customerRepository.save(customer);

        return convertToDTO(updatedCustomer);
    }
}
