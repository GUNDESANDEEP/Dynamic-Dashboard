package com.axlero.dashboardbuilder.dto.dataset;

import java.util.List;

public record ColumnInfo(
        String name,
        String label,
        String type,
        boolean numeric,
        boolean categorical,
        List<String> sampleValues
) {
}

