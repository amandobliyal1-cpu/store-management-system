package com.store.dto;

import com.store.enums.Role;

public class AuthResponseDTO {

    private String token;
    private String tokenType;
    private Long userId;
    private String username;
    private String email;
    private Role role;

    public AuthResponseDTO(
            String token,
            Long userId,
            String username,
            String email,
            Role role) {

        this.token = token;
        this.tokenType = "Bearer";
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }
}