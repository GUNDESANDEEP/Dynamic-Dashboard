package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.metric.MetricRequest;
import com.axlero.dashboardbuilder.dto.metric.MetricResponse;
import com.axlero.dashboardbuilder.exceptions.BadRequestException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class MetricService {

    private static final Set<String> ALLOWED_TABLES = Set.of(
            "users", "workspaces", "dashboards", "widget_configs",
            "sales_data", "orders", "products", "customers"
    );

    private static final Pattern COLUMN_PATTERN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*$");

    @PersistenceContext
    private EntityManager entityManager;

    @Cacheable(value = "metrics", key = "#request.hashCode()")
    public MetricResponse executeMetric(MetricRequest request) {
        // 1. Validate source table against whitelist
        if (request.sourceTable() == null || request.sourceTable().isBlank()) {
            throw new BadRequestException("Source table is required");
        }
        String sourceTable = request.sourceTable().toLowerCase().trim();
        if (!ALLOWED_TABLES.contains(sourceTable)) {
            throw new BadRequestException("Table '" + sourceTable + "' is not allowed. Allowed tables: " + ALLOWED_TABLES);
        }

        // 2. Validate metric type
        if (request.metricType() == null || request.metricType().isBlank()) {
            throw new BadRequestException("Metric type is required");
        }
        String metricFunction = request.metricType().toUpperCase().trim();
        if (!Set.of("SUM", "COUNT", "AVG", "MIN", "MAX").contains(metricFunction)) {
            throw new BadRequestException("Invalid metric type: " + metricFunction);
        }

        // 3. Validate aggregate column
        String aggregateColumn = request.aggregateColumn();
        if (aggregateColumn != null && !aggregateColumn.isBlank()) {
            aggregateColumn = aggregateColumn.trim();
            if (!COLUMN_PATTERN.matcher(aggregateColumn).matches()) {
                throw new BadRequestException("Invalid aggregate column name: " + aggregateColumn);
            }
        } else {
            // For COUNT, aggregate column can be *
            if ("COUNT".equals(metricFunction)) {
                aggregateColumn = "*";
            } else {
                throw new BadRequestException("Aggregate column is required for " + metricFunction);
            }
        }

        // 4. Validate group by column
        String groupByColumn = request.groupByColumn();
        boolean hasGroupBy = groupByColumn != null && !groupByColumn.isBlank();
        if (hasGroupBy) {
            groupByColumn = groupByColumn.trim();
            if (!COLUMN_PATTERN.matcher(groupByColumn).matches()) {
                throw new BadRequestException("Invalid group by column name: " + groupByColumn);
            }
        }

        // 5. Build safe native SQL query
        StringBuilder sql = new StringBuilder();
        if (hasGroupBy) {
            sql.append("SELECT ").append(groupByColumn).append(", ");
        } else {
            sql.append("SELECT ");
        }
        sql.append(metricFunction).append("(").append(aggregateColumn).append(") ");
        sql.append("FROM ").append(sourceTable);

        // 6. Build WHERE clause from filters
        Map<String, String> filters = request.filters();
        List<String> paramNames = new ArrayList<>();
        List<String> paramValues = new ArrayList<>();

        if (filters != null && !filters.isEmpty()) {
            sql.append(" WHERE ");
            int i = 0;
            List<String> conditions = new ArrayList<>();
            for (Map.Entry<String, String> entry : filters.entrySet()) {
                String filterColumn = entry.getKey().trim();
                if (!COLUMN_PATTERN.matcher(filterColumn).matches()) {
                    throw new BadRequestException("Invalid filter column name: " + filterColumn);
                }
                String paramName = "param_" + i;
                conditions.add(filterColumn + " = :" + paramName);
                paramNames.add(paramName);
                paramValues.add(entry.getValue());
                i++;
            }
            sql.append(String.join(" AND ", conditions));
        }

        // 7. Add GROUP BY clause
        if (hasGroupBy) {
            sql.append(" GROUP BY ").append(groupByColumn);
        }

        // 8. Execute query
        Query query = entityManager.createNativeQuery(sql.toString());
        for (int i = 0; i < paramNames.size(); i++) {
            query.setParameter(paramNames.get(i), paramValues.get(i));
        }

        @SuppressWarnings("unchecked")
        List<Object> resultList = query.getResultList();

        // 9. Map results to MetricResponse
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();

        if (resultList == null || resultList.isEmpty()) {
            if (!hasGroupBy) {
                labels.add("Total");
                values.add(0.0);
            }
            return new MetricResponse(labels, values, metricFunction);
        }

        if (hasGroupBy) {
            for (Object row : resultList) {
                Object[] cols = (Object[]) row;
                String label = cols[0] != null ? cols[0].toString() : "null";
                double value = cols[1] != null ? ((Number) cols[1]).doubleValue() : 0.0;
                labels.add(label);
                values.add(value);
            }
        } else {
            labels.add("Total");
            Object singleResult = resultList.get(0);
            double value = singleResult != null ? ((Number) singleResult).doubleValue() : 0.0;
            values.add(value);
        }

        return new MetricResponse(labels, values, metricFunction);
    }
}
