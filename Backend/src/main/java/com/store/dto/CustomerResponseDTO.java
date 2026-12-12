
package com.store.dto;

public class CustomerResponseDTO {

    private Long id;
    private String name;
    private String phone;
    private String email;
    private String address;

    public CustomerResponseDTO(
            Long id,
            String name,
            String phone,
            String email,
            String address) {

        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }
}
