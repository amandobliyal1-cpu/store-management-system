
package com.store.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerRequestDTO {

    @NotBlank(message = "Customer name is required")
    @Size(max = 80, message = "Customer name cannot exceed 80 characters")
    @Pattern(regexp = "^[\\p{L}][\\p{L} .\'-]*$", message = "Customer name may contain letters, spaces, apostrophes, dots and hyphens only")
    private String name;

    @Pattern(regexp = "^$|^[0-9]{10}$", message = "Phone number must contain exactly 10 digits")
    private String phone;

    @Email(message = "Please provide a valid email address")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;

    private String address;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
