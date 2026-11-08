package com.axlero.dashboardbuilder.dto.user;

public record UserDTO(
        Long id,
        String username,
        String email,
        String role
) {
}
