package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.dataset.ColumnInfo;
import com.axlero.dashboardbuilder.dto.dataset.DatasetInfo;
import com.axlero.dashboardbuilder.dto.dataset.DatasetPreview;
import com.axlero.dashboardbuilder.exceptions.BadRequestException;
import com.axlero.dashboardbuilder.exceptions.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@Service
public class DatasetService {

    private static final Pattern SAFE_IDENTIFIER = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*$");

    @PersistenceContext
    private EntityManager entityManager;

    // Registry for custom uploaded datasets metadata
    private final Map<String, DatasetInfo> customDatasetRegistry = new ConcurrentHashMap<>();

    public List<DatasetInfo> getAllDatasets() {
        List<DatasetInfo> datasets = new ArrayList<>();

        // 1. Regional Sales Dataset
        long salesCount = getRowCount("sales_data");
        datasets.add(new DatasetInfo(
                "sales_data",
                "Regional Sales & Performance",
                "Enterprise revenue metrics, sales volume, product categories, and regional distribution (North, South, East, West).",
                salesCount,
                List.of(
                        new ColumnInfo("region", "Region", "STRING", false, true, List.of("North", "South", "East", "West")),
                        new ColumnInfo("category", "Product Category", "STRING", false, true, List.of("Electronics", "Apparel", "Furniture")),
                        new ColumnInfo("amount", "Sales Revenue ($)", "DOUBLE", true, false, List.of("12500.0", "8300.0", "22000.0")),
                        new ColumnInfo("quantity", "Quantity Sold", "INTEGER", true, false, List.of("45", "120", "75")),
                        new ColumnInfo("sale_date", "Sale Date", "DATE", false, true, List.of("2026-10-30", "2026-11-01"))
                )
        ));

        // 2. Users Dataset
        long userCount = getRowCount("users");
        datasets.add(new DatasetInfo(
                "users",
                "User Directory & Roles",
                "Registered team members, administrative privileges, and authentication records.",
                userCount,
                List.of(
                        new ColumnInfo("id", "User ID", "INTEGER", true, false, List.of("1", "2")),
                        new ColumnInfo("username", "Username", "STRING", false, true, List.of("sandeep", "admin")),
                        new ColumnInfo("email", "Email Address", "STRING", false, true, List.of("sandeep@axlero.com", "admin@axlero.com")),
                        new ColumnInfo("role", "Access Role", "STRING", false, true, List.of("ROLE_USER", "ROLE_ADMIN"))
                )
        ));

        // 3. Workspaces Dataset
        long workspaceCount = getRowCount("workspaces");
        datasets.add(new DatasetInfo(
                "workspaces",
                "Workspaces",
                "Organizational data workspaces and collaborative environments.",
                workspaceCount,
                List.of(
                        new ColumnInfo("id", "Workspace ID", "INTEGER", true, false, List.of("1")),
                        new ColumnInfo("name", "Workspace Name", "STRING", false, true, List.of("Default Workspace")),
                        new ColumnInfo("description", "Description", "STRING", false, true, List.of("General analytics"))
                )
        ));

        // 4. Dashboards Dataset
        long dashboardCount = getRowCount("dashboards");
        datasets.add(new DatasetInfo(
                "dashboards",
                "Dashboards",
                "Active analytical dashboards created across workspaces.",
                dashboardCount,
                List.of(
                        new ColumnInfo("id", "Dashboard ID", "INTEGER", true, false, List.of("1")),
                        new ColumnInfo("title", "Dashboard Title", "STRING", false, true, List.of("Executive Overview")),
                        new ColumnInfo("description", "Description", "STRING", false, true, List.of("Key performance indicators"))
                )
        ));

        // 5. Widget Configurations
        long widgetCount = getRowCount("widget_configs");
        datasets.add(new DatasetInfo(
                "widget_configs",
                "Widget Visualizations",
                "Configured chart widgets, visualization types (BAR, LINE, PIE, KPI), and metric aggregations.",
                widgetCount,
                List.of(
                        new ColumnInfo("id", "Widget ID", "INTEGER", true, false, List.of("1")),
                        new ColumnInfo("title", "Widget Title", "STRING", false, true, List.of("Sales by Region")),
                        new ColumnInfo("chart_type", "Chart Type", "STRING", false, true, List.of("BAR", "LINE", "PIE", "KPI")),
                        new ColumnInfo("metric_type", "Metric Function", "STRING", false, true, List.of("SUM", "COUNT", "AVG")),
                        new ColumnInfo("source_table", "Data Source", "STRING", false, true, List.of("sales_data"))
                )
        ));

        // Add any uploaded custom datasets
        datasets.addAll(customDatasetRegistry.values());

        return datasets;
    }

    public DatasetPreview getDatasetPreview(String id, int limit) {
        if (!MetricService.isTableAllowed(id)) {
            throw new ResourceNotFoundException("Dataset not found: " + id);
        }

        int maxRows = Math.min(Math.max(limit, 1), 50);
        String sql = "SELECT * FROM " + id.toLowerCase().trim();

        try {
            List<Map<String, Object>> rows = new ArrayList<>();
            List<ColumnInfo> columns = new ArrayList<>();

            org.hibernate.Session session = entityManager.unwrap(org.hibernate.Session.class);
            session.doWork(connection -> {
                try (java.sql.Statement stmt = connection.createStatement();
                     java.sql.ResultSet rs = stmt.executeQuery(sql)) {
                    java.sql.ResultSetMetaData md = rs.getMetaData();
                    int colCount = md.getColumnCount();
                    for (int i = 1; i <= colCount; i++) {
                        String colName = md.getColumnLabel(i).toLowerCase();
                        int colType = md.getColumnType(i);
                        boolean isNum = (colType == java.sql.Types.INTEGER ||
                                        colType == java.sql.Types.BIGINT ||
                                        colType == java.sql.Types.DOUBLE ||
                                        colType == java.sql.Types.FLOAT ||
                                        colType == java.sql.Types.DECIMAL ||
                                        colType == java.sql.Types.NUMERIC);
                        columns.add(new ColumnInfo(colName, colName.toUpperCase(), isNum ? "NUMERIC" : "STRING", isNum, !isNum, List.of()));
                    }

                    int count = 0;
                    while (rs.next() && count < maxRows) {
                        Map<String, Object> rowMap = new LinkedHashMap<>();
                        for (int i = 1; i <= colCount; i++) {
                            rowMap.put(md.getColumnLabel(i).toLowerCase(), rs.getObject(i));
                        }
                        rows.add(rowMap);
                        count++;
                    }
                }
            });

            DatasetInfo datasetInfo = getAllDatasets().stream()
                    .filter(d -> d.id().equalsIgnoreCase(id))
                    .findFirst()
                    .orElse(null);

            String displayName = datasetInfo != null ? datasetInfo.name() : id;
            return new DatasetPreview(id, displayName, columns, rows);
        } catch (Exception e) {
            throw new BadRequestException("Failed to load dataset preview: " + e.getMessage());
        }
    }

    public DatasetInfo uploadCsvDataset(String name, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a valid CSV file");
        }
        if (name == null || name.isBlank()) {
            name = file.getOriginalFilename();
            if (name != null && name.contains(".")) {
                name = name.substring(0, name.lastIndexOf("."));
            }
        }
        String cleanName = name.trim().toLowerCase().replaceAll("[^a-z0-9_]", "_");
        if (cleanName.isBlank() || !Character.isLetter(cleanName.charAt(0))) {
            cleanName = "custom_" + cleanName;
        }
        String tableName = cleanName.startsWith("custom_") ? cleanName : "custom_" + cleanName;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.isBlank()) {
                throw new BadRequestException("CSV file is empty or missing headers");
            }

            String[] rawHeaders = headerLine.split(",");
            List<String> colNames = new ArrayList<>();
            List<ColumnInfo> colInfos = new ArrayList<>();

            for (int i = 0; i < rawHeaders.length; i++) {
                String raw = rawHeaders[i].trim().replaceAll("^\"|\"$", "");
                String safeCol = raw.toLowerCase().replaceAll("[^a-z0-9_]", "_");
                if (safeCol.isBlank() || !Character.isLetter(safeCol.charAt(0))) {
                    safeCol = "col_" + (i + 1);
                }
                colNames.add(safeCol);
            }

            // Read sample rows to infer column types
            List<String[]> dataRows = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null && dataRows.size() < 1000) {
                if (!line.isBlank()) {
                    String[] cells = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    dataRows.add(cells);
                }
            }

            // Infer numeric vs categorical
            for (int colIdx = 0; colIdx < colNames.size(); colIdx++) {
                String col = colNames.get(colIdx);
                boolean isNumeric = true;
                List<String> samples = new ArrayList<>();

                for (String[] row : dataRows) {
                    if (colIdx < row.length) {
                        String val = row[colIdx].trim().replaceAll("^\"|\"$", "");
                        if (!val.isBlank() && samples.size() < 4) {
                            samples.add(val);
                        }
                        if (!val.isBlank()) {
                            try {
                                Double.parseDouble(val);
                            } catch (NumberFormatException e) {
                                isNumeric = false;
                            }
                        }
                    }
                }

                String type = isNumeric ? "DOUBLE PRECISION" : "VARCHAR(255)";
                colInfos.add(new ColumnInfo(col, rawHeaders[colIdx].trim(), isNumeric ? "DOUBLE" : "STRING", isNumeric, !isNumeric, samples));
            }

            // Dynamically create table in database
            StringBuilder createSql = new StringBuilder("CREATE TABLE IF NOT EXISTS ").append(tableName).append(" (id BIGSERIAL PRIMARY KEY");
            for (ColumnInfo ci : colInfos) {
                createSql.append(", ").append(ci.name()).append(" ").append(ci.numeric() ? "DOUBLE PRECISION" : "VARCHAR(255)");
            }
            createSql.append(")");

            entityManager.joinTransaction();
            entityManager.createNativeQuery(createSql.toString()).executeUpdate();

            // Insert rows
            for (String[] row : dataRows) {
                StringBuilder insertSql = new StringBuilder("INSERT INTO ").append(tableName).append(" (");
                StringBuilder valSql = new StringBuilder("VALUES (");
                boolean first = true;

                for (int i = 0; i < colNames.size(); i++) {
                    if (i < row.length) {
                        if (!first) {
                            insertSql.append(", ");
                            valSql.append(", ");
                        }
                        first = false;
                        insertSql.append(colNames.get(i));

                        String rawVal = row[i].trim().replaceAll("^\"|\"$", "");
                        if (colInfos.get(i).numeric()) {
                            try {
                                double d = Double.parseDouble(rawVal);
                                valSql.append(d);
                            } catch (Exception e) {
                                valSql.append("0.0");
                            }
                        } else {
                            valSql.append("'").append(rawVal.replace("'", "''")).append("'");
                        }
                    }
                }
                insertSql.append(") ").append(valSql).append(")");
                entityManager.createNativeQuery(insertSql.toString()).executeUpdate();
            }

            // Register table in MetricService whitelist
            MetricService.registerAllowedTable(tableName);

            DatasetInfo datasetInfo = new DatasetInfo(
                    tableName,
                    name,
                    "Custom uploaded dataset containing " + dataRows.size() + " records.",
                    dataRows.size(),
                    colInfos
            );
            customDatasetRegistry.put(tableName, datasetInfo);

            return datasetInfo;
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("Failed to import CSV: " + e.getMessage());
        }
    }

    private long getRowCount(String tableName) {
        try {
            Query query = entityManager.createNativeQuery("SELECT COUNT(*) FROM " + tableName);
            Object result = query.getSingleResult();
            if (result instanceof Number num) {
                return num.longValue();
            }
        } catch (Exception ignored) {
        }
        return 0L;
    }
}
