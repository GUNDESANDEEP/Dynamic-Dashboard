package com.axlero.dashboardbuilder.dto.dashboard;

import com.axlero.dashboardbuilder.dto.widget.WidgetConfigResponse;

import java.time.LocalDateTime;
import java.util.List;

public record DashboardResponse(
        Long id,
        String title,
        String description,
        Long workspaceId,
        String workspaceName,
        List<WidgetConfigResponse> widgets,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
