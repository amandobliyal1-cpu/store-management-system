
package com.store.controller;

import com.store.dto.UserCreateRequestDTO;
import com.store.dto.UserResponseDTO;
import com.store.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ADMIN can create employee accounts.
    // All newly created accounts are assigned CASHIER by UserService.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDTO createUser(
            @Valid @RequestBody UserCreateRequestDTO request
    ) {
        return userService.createUser(request);
    }

    // ADMIN can view the employee list.
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponseDTO> getAllEmployees() {
        return userService.getAllEmployees();
    }

    // ADMIN can remove employees.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteEmployee(@PathVariable Long id) {
        userService.deleteEmployee(id);
    }

    // ADMIN can deactivate employee accounts.
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDTO deactivateEmployee(@PathVariable Long id) {
        return userService.updateEmployeeStatus(id, false);
    }

    // ADMIN can activate employee accounts.
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDTO activateEmployee(@PathVariable Long id) {
        return userService.updateEmployeeStatus(id, true);
    }
}
