package com.axlero.dashboardbuilder.dto.metric;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record MetricRequest(
        @NotBlank String sourceTable,
        @NotBlank String metricType,
        @NotBlank String aggregateColumn,
        String groupByColumn,
        Map<String, String> filters
) {
}
