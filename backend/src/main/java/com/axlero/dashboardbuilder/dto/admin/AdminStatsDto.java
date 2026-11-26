package com.axlero.dashboardbuilder.dto.admin;

public record AdminStatsDto(
        long totalUsers,
        long activeUsers,
        long totalWorkspaces,
        long totalDashboards,
        long totalDatasets
) {
}
