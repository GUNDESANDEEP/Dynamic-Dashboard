package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.metric.MetricRequest;
import com.axlero.dashboardbuilder.dto.metric.MetricResponse;
import com.axlero.dashboardbuilder.entities.SalesData;
import com.axlero.dashboardbuilder.exceptions.BadRequestException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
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

    private static final Set<String> ALLOWED_TABLES = java.util.concurrent.ConcurrentHashMap.newKeySet();
    static {
        ALLOWED_TABLES.addAll(Set.of(
                "users", "workspaces", "dashboards", "widget_configs",
                "sales_data", "orders", "products", "customers"
        ));
    }

    public static void registerAllowedTable(String table) {
        if (table != null && !table.isBlank()) {
            ALLOWED_TABLES.add(table.toLowerCase().trim());
        }
    }

    public static boolean isTableAllowed(String table) {
        return table != null && ALLOWED_TABLES.contains(table.toLowerCase().trim());
    }

    public static Set<String> getAllowedTables() {
        return Collections.unmodifiableSet(ALLOWED_TABLES);
    }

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
            // For COUNT, aggregate column can default to id
            if ("COUNT".equals(metricFunction)) {
                aggregateColumn = "id";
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

        // 5. Use JPA Criteria API for mapped entities (e.g. SalesData) as mandated by Week 2 specifications
        if ("sales_data".equals(sourceTable)) {
            try {
                return executeWithCriteriaApi(SalesData.class, metricFunction, aggregateColumn, groupByColumn, hasGroupBy, request.filters());
            } catch (Exception e) {
                // If Criteria API column navigation fails (e.g. unknown field), fall back to safe native query
            }
        }

        // 6. Safe native query fallback with strict validation and parameterized filters
        return executeWithNativeQuery(sourceTable, metricFunction, aggregateColumn, groupByColumn, hasGroupBy, request.filters());
    }

    private <T> MetricResponse executeWithCriteriaApi(Class<T> entityClass, String metricFunction,
                                                      String aggregateColumn, String groupByColumn,
                                                      boolean hasGroupBy, Map<String, String> filters) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
        Root<T> root = cq.from(entityClass);

        Expression<?> aggExpression = switch (metricFunction) {
            case "SUM" -> cb.sum(root.get(aggregateColumn).as(Double.class));
            case "COUNT" -> cb.count(root.get(aggregateColumn));
            case "AVG" -> cb.avg(root.get(aggregateColumn).as(Double.class));
            case "MIN" -> cb.min(root.get(aggregateColumn).as(Double.class));
            case "MAX" -> cb.max(root.get(aggregateColumn).as(Double.class));
            default -> throw new BadRequestException("Unsupported metric: " + metricFunction);
        };

        if (hasGroupBy) {
            cq.multiselect(root.get(groupByColumn), aggExpression);
            cq.groupBy(root.get(groupByColumn));
        } else {
            cq.multiselect(aggExpression);
        }

        if (filters != null && !filters.isEmpty()) {
            List<Predicate> predicates = new ArrayList<>();
            for (Map.Entry<String, String> entry : filters.entrySet()) {
                String filterColumn = entry.getKey().trim();
                if (!COLUMN_PATTERN.matcher(filterColumn).matches()) {
                    throw new BadRequestException("Invalid filter column name: " + filterColumn);
                }
                predicates.add(cb.equal(root.get(filterColumn), entry.getValue()));
            }
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        List<Object[]> results = entityManager.createQuery(cq).getResultList();

        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();

        if (results == null || results.isEmpty()) {
            if (!hasGroupBy) {
                labels.add("Total");
                values.add(0.0);
            }
            return new MetricResponse(labels, values, metricFunction);
        }

        if (hasGroupBy) {
            for (Object[] row : results) {
                String label = row[0] != null ? row[0].toString() : "null";
                double val = row[1] != null ? ((Number) row[1]).doubleValue() : 0.0;
                labels.add(label);
                values.add(val);
            }
        } else {
            labels.add("Total");
            Object[] row = results.get(0);
            double val = (row != null && row.length > 0 && row[0] != null) ? ((Number) row[0]).doubleValue() : 0.0;
            values.add(val);
        }

        return new MetricResponse(labels, values, metricFunction);
    }

    private MetricResponse executeWithNativeQuery(String sourceTable, String metricFunction,
                                                  String aggregateColumn, String groupByColumn,
                                                  boolean hasGroupBy, Map<String, String> filters) {
        StringBuilder sql = new StringBuilder();
        if (hasGroupBy) {
            sql.append("SELECT ").append(groupByColumn).append(", ");
        } else {
            sql.append("SELECT ");
        }
        sql.append(metricFunction).append("(").append(aggregateColumn).append(") ");
        sql.append("FROM ").append(sourceTable);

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

        if (hasGroupBy) {
            sql.append(" GROUP BY ").append(groupByColumn);
        }

        Query query = entityManager.createNativeQuery(sql.toString());
        for (int i = 0; i < paramNames.size(); i++) {
            query.setParameter(paramNames.get(i), paramValues.get(i));
        }

        @SuppressWarnings("unchecked")
        List<Object> resultList = query.getResultList();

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
