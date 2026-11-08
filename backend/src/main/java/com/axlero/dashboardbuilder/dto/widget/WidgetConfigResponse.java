package com.axlero.dashboardbuilder.dto.widget;

public record WidgetConfigResponse(
        Long id,
        String title,
        String chartType,
        String metricType,
        String sourceTable,
        String aggregateColumn,
        String groupByColumn,
        Integer positionX,
        Integer positionY,
        Integer width,
        Integer height
) {
}
