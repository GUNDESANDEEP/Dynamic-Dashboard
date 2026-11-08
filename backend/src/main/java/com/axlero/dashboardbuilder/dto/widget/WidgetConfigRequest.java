package com.axlero.dashboardbuilder.dto.widget;

import jakarta.validation.constraints.NotBlank;

public record WidgetConfigRequest(
        @NotBlank String title,
        @NotBlank String chartType,
        @NotBlank String metricType,
        @NotBlank String sourceTable,
        String aggregateColumn,
        String groupByColumn,
        String filterJson,
        Integer positionX,
        Integer positionY,
        Integer width,
        Integer height
) {
}
