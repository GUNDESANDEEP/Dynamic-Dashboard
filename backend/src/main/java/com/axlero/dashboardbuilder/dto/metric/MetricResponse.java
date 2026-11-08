package com.axlero.dashboardbuilder.dto.metric;

import java.util.List;

public record MetricResponse(
        List<String> labels,
        List<Double> values,
        String metricType
) {
}
