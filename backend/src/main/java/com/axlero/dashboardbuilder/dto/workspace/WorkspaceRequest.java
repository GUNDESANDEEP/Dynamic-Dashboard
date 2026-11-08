package com.axlero.dashboardbuilder.dto.workspace;

import jakarta.validation.constraints.NotBlank;

public record WorkspaceRequest(
        @NotBlank String name,
        String description
) {
}
