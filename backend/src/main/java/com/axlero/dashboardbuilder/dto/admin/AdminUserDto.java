package com.axlero.dashboardbuilder.dto.admin;

import java.time.LocalDateTime;

public record AdminUserDto(
        Long id,
        String username,
        String email,
        String role,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt,
        int workspaceCount
) {
}
