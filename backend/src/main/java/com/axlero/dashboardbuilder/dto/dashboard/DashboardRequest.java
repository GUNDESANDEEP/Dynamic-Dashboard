package com.axlero.dashboardbuilder.dto.dashboard;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DashboardRequest(
        @NotBlank String title,
        String description,
        @NotNull Long workspaceId
) {
}
