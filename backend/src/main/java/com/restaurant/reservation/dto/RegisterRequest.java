package com.restaurant.reservation.dto;

import com.restaurant.reservation.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    private String name;

    @Email @NotBlank
    private String email;

    @NotBlank
    private String password;

    private String phone;

    // CUSTOMER, STAFF, ADMIN - defaults to CUSTOMER if not sent
    private Role role;
}
