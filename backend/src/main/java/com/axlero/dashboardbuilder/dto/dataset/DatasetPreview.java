package com.axlero.dashboardbuilder.dto.dataset;

import java.util.List;
import java.util.Map;

public record DatasetPreview(
        String id,
        String name,
        List<ColumnInfo> columns,
        List<Map<String, Object>> rows
) {
}

