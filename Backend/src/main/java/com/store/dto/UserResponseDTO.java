
package com.store.dto;

import com.store.enums.Role;
import java.time.LocalDateTime;

public class UserResponseDTO {

    private Long id;
    private String username;
    private String email;
    private String phone;
    private Role role;
    private Boolean active;
    private Long createdById;
    private LocalDateTime createdAt;

    public UserResponseDTO(
            Long id,
            String username,
            String email,
            String phone,
            Role role,
            Boolean active,
            Long createdById,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.active = active;
        this.createdById = createdById;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() { return phone; }

    public Role getRole() {
        return role;
    }

    public Boolean getActive() {
        return active;
    }


    public Long getCreatedById() {
        return createdById;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
