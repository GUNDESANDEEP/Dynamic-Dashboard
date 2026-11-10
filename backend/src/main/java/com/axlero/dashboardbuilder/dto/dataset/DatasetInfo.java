package com.axlero.dashboardbuilder.dto.dataset;

import java.util.List;

public record DatasetInfo(
        String id,
        String name,
        String description,
        long rowCount,
        List<ColumnInfo> columns
) {
}

