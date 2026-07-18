package com.restaurant.reservation.dto;

import com.restaurant.reservation.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private Long userId;
    private String name;
    private String email;
    private Role role;
}
