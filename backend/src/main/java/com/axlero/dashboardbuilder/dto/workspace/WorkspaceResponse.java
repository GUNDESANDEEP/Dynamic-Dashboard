package com.axlero.dashboardbuilder.dto.workspace;

import java.time.LocalDateTime;

public record WorkspaceResponse(
        Long id,
        String name,
        String description,
        String ownerUsername,
        int memberCount,
        LocalDateTime createdAt
) {
}
