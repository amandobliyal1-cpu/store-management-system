
package com.store.service;

import com.store.dto.UserCreateRequestDTO;
import com.store.dto.UserResponseDTO;
import com.store.entity.User;
import com.store.enums.Role;
import com.store.exception.DuplicateResourceException;
import com.store.repository.UserRepository;
import com.store.repository.SaleRepository;
import com.store.repository.SaleReturnRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SaleRepository saleRepository;
    private final SaleReturnRepository saleReturnRepository;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            SaleRepository saleRepository,
            SaleReturnRepository saleReturnRepository
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.saleRepository = saleRepository;
        this.saleReturnRepository = saleReturnRepository;
    }

    // ADMIN creates employee accounts. New accounts are always CASHIER.
    // Passwords are always stored as BCrypt hashes.
    @Transactional
    public UserResponseDTO createUser(UserCreateRequestDTO request) {

        User admin = getCurrentUser();

        if (admin.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only ADMIN can create users");
        }

        if (userRepository.existsByUsername(request.getUsername().trim())) {
            throw new DuplicateResourceException("Username already exists");
        }

        String email = request.getEmail() == null || request.getEmail().isBlank()
                ? null
                : request.getEmail().trim();

        if (email != null && userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already exists");
        }

        String phone = request.getPhone() == null || request.getPhone().isBlank()
                ? null
                : request.getPhone().trim();

        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException("Phone number already exists");
        }

        User user = new User();

        user.setUsername(request.getUsername().trim());
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Role is assigned by the backend, never by the frontend request.
        user.setRole(Role.CASHIER);

        user.setActive(true);
        user.setCreatedBy(admin);

        return convertToDTO(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllEmployees() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // ADMIN can activate or deactivate staff, but cannot deactivate own account.
    @Transactional
    public UserResponseDTO updateEmployeeStatus(Long userId, boolean active) {

        User admin = getCurrentUser();

        if (admin.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only ADMIN can manage users");
        }

        if (admin.getId().equals(userId) && !active) {
            throw new AccessDeniedException("You cannot deactivate your own account");
        }

        User employee = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found with id: " + userId));

        employee.setActive(active);

        return convertToDTO(userRepository.save(employee));
    }

    @Transactional
    public void deleteEmployee(Long userId) {

        User admin = getCurrentUser();

        if (admin.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only ADMIN can remove employees");
        }

        if (admin.getId().equals(userId)) {
            throw new AccessDeniedException("You cannot remove your own account");
        }

        User employee = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found with id: " + userId));

        if (employee.getRole() == Role.ADMIN
                && Boolean.TRUE.equals(employee.getActive())
                && userRepository.countByRoleAndActiveTrue(Role.ADMIN) <= 1) {

            throw new IllegalArgumentException(
                    "The last active ADMIN account cannot be removed"
            );
        }

        // Do not delete employees who have sales or return history.
        if (saleRepository.existsByCreatedBy_Id(userId)
                || saleRepository.existsByVoidedBy_Id(userId)
                || saleReturnRepository.existsByRequestedBy_Id(userId)) {

            throw new IllegalArgumentException(
                    "This employee has sales or return history. Deactivate the account instead of deleting it."
            );
        }

        userRepository.clearCreatedBy(userId);
        userRepository.delete(employee);
    }

    private User getCurrentUser() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() ->
                        new AccessDeniedException("Logged-in user not found"));
    }

    private UserResponseDTO convertToDTO(User user) {

        return new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getActive(),
                user.getCreatedBy() == null ? null : user.getCreatedBy().getId(),
                user.getCreatedAt()
        );
    }
}
