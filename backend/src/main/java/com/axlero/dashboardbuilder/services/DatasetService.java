package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.dataset.ColumnInfo;
import com.axlero.dashboardbuilder.dto.dataset.DatasetInfo;
import com.axlero.dashboardbuilder.dto.dataset.DatasetPreview;
import com.axlero.dashboardbuilder.entities.CustomDataset;
import com.axlero.dashboardbuilder.exceptions.BadRequestException;
import com.axlero.dashboardbuilder.exceptions.ResourceNotFoundException;
import com.axlero.dashboardbuilder.repositories.CustomDatasetRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class DatasetService {

    private static final Pattern SAFE_IDENTIFIER = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*$");

    @PersistenceContext
    private EntityManager entityManager;

    private final CustomDatasetRepository customDatasetRepository;
    private final ObjectMapper objectMapper;

    public DatasetService(CustomDatasetRepository customDatasetRepository, ObjectMapper objectMapper) {
        this.customDatasetRepository = customDatasetRepository;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void initAllowedTables() {
        try {
            List<CustomDataset> existing = customDatasetRepository.findAll();
            for (CustomDataset cd : existing) {
                MetricService.registerAllowedTable(cd.getTableName());
            }
        } catch (Exception ignored) {
        }
    }

    public List<DatasetInfo> getAllDatasets() {
        List<CustomDataset> datasets = customDatasetRepository.findAll();
        List<DatasetInfo> result = new ArrayList<>();

        for (CustomDataset cd : datasets) {
            List<ColumnInfo> columns = parseColumns(cd.getColumnsJson());
            long count = getRowCount(cd.getTableName());
            result.add(new DatasetInfo(
                    cd.getTableName(),
                    cd.getName(),
                    cd.getDescription() != null ? cd.getDescription() : "Custom uploaded dataset containing " + count + " records.",
                    count,
                    columns
            ));
        }

        return result;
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

            Optional<CustomDataset> custom = customDatasetRepository.findByTableName(id.toLowerCase().trim());
            String displayName = custom.map(CustomDataset::getName).orElse(id);

            return new DatasetPreview(id, displayName, columns, rows);
        } catch (Exception e) {
            throw new BadRequestException("Failed to load dataset preview: " + e.getMessage());
        }
    }

    @Transactional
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

        // Add short timestamp to ensure table name uniqueness
        String tableName = (cleanName.startsWith("custom_") ? cleanName : "custom_" + cleanName)
                + "_" + (System.currentTimeMillis() % 1000000);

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
            while ((line = reader.readLine()) != null && dataRows.size() < 5000) {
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

                colInfos.add(new ColumnInfo(col, rawHeaders[colIdx].trim(), isNumeric ? "DOUBLE PRECISION" : "VARCHAR(255)", isNumeric, !isNumeric, samples));
            }

            // Dynamically create table in PostgreSQL/H2 database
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

            // Serialize column metadata to JSON
            String columnsJson = objectMapper.writeValueAsString(colInfos);

            // Save CustomDataset entity in PostgreSQL for permanent persistence
            CustomDataset customDataset = new CustomDataset(
                    name,
                    tableName,
                    "Uploaded CSV dataset with " + dataRows.size() + " records.",
                    (long) dataRows.size(),
                    columnsJson
            );
            customDatasetRepository.save(customDataset);

            return new DatasetInfo(
                    tableName,
                    name,
                    customDataset.getDescription(),
                    dataRows.size(),
                    colInfos
            );
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("Failed to import CSV: " + e.getMessage());
        }
    }

    @Transactional
    public void deleteDataset(String idOrTableName) {
        CustomDataset customDataset = customDatasetRepository.findByTableName(idOrTableName)
                .or(() -> {
                    try {
                        Long id = Long.parseLong(idOrTableName);
                        return customDatasetRepository.findById(id);
                    } catch (NumberFormatException e) {
                        return Optional.empty();
                    }
                })
                .orElseThrow(() -> new ResourceNotFoundException("Dataset not found: " + idOrTableName));

        String tableName = customDataset.getTableName();

        // 1. Drop database table
        try {
            entityManager.joinTransaction();
            entityManager.createNativeQuery("DROP TABLE IF EXISTS " + tableName).executeUpdate();
        } catch (Exception ignored) {
        }

        // 2. Delete metadata record from custom_datasets
        customDatasetRepository.delete(customDataset);
    }

    private List<ColumnInfo> parseColumns(String columnsJson) {
        if (columnsJson == null || columnsJson.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(columnsJson, new TypeReference<List<ColumnInfo>>() {});
        } catch (Exception e) {
            return List.of();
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
