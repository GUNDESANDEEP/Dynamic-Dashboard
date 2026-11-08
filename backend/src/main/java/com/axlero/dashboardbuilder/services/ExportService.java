package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.metric.MetricRequest;
import com.axlero.dashboardbuilder.dto.metric.MetricResponse;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class ExportService {

    private final MetricService metricService;

    public ExportService(MetricService metricService) {
        this.metricService = metricService;
    }

    public byte[] exportToCsv(MetricRequest request) {
        MetricResponse response = metricService.executeMetric(request);
        StringBuilder csv = new StringBuilder();
        csv.append("Label,Value\n");

        List<String> labels = response.labels();
        List<Double> values = response.values();

        for (int i = 0; i < labels.size(); i++) {
            String label = labels.get(i);
            // Escape CSV values that contain commas or quotes
            if (label.contains(",") || label.contains("\"") || label.contains("\n")) {
                label = "\"" + label.replace("\"", "\"\"") + "\"";
            }
            csv.append(label).append(",").append(values.get(i)).append("\n");
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportToExcel(MetricRequest request) {
        MetricResponse response = metricService.executeMetric(request);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Dashboard Data");

            // Create header row with bold font
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);
            Cell labelHeader = headerRow.createCell(0);
            labelHeader.setCellValue("Label");
            labelHeader.setCellStyle(headerStyle);

            Cell valueHeader = headerRow.createCell(1);
            valueHeader.setCellValue("Value");
            valueHeader.setCellStyle(headerStyle);

            // Write data rows
            List<String> labels = response.labels();
            List<Double> values = response.values();

            for (int i = 0; i < labels.size(); i++) {
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(labels.get(i));
                row.createCell(1).setCellValue(values.get(i));
            }

            // Auto-size columns
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate Excel file", e);
        }
    }

    public byte[] exportDashboardToCsv(List<MetricRequest> requests) {
        StringBuilder csv = new StringBuilder();

        for (int i = 0; i < requests.size(); i++) {
            MetricRequest request = requests.get(i);
            MetricResponse response = metricService.executeMetric(request);

            // Section header
            csv.append("--- Section ").append(i + 1);
            if (request.sourceTable() != null) {
                csv.append(": ").append(request.sourceTable());
            }
            csv.append(" (").append(response.metricType()).append(") ---\n");
            csv.append("Label,Value\n");

            List<String> labels = response.labels();
            List<Double> values = response.values();

            for (int j = 0; j < labels.size(); j++) {
                String label = labels.get(j);
                if (label.contains(",") || label.contains("\"") || label.contains("\n")) {
                    label = "\"" + label.replace("\"", "\"\"") + "\"";
                }
                csv.append(label).append(",").append(values.get(j)).append("\n");
            }

            csv.append("\n");
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportDashboardToExcel(List<MetricRequest> requests) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            for (int i = 0; i < requests.size(); i++) {
                MetricRequest request = requests.get(i);
                MetricResponse response = metricService.executeMetric(request);

                String sheetName = "Data " + (i + 1);
                if (request.sourceTable() != null) {
                    // Sheet names cannot exceed 31 chars and cannot contain certain characters
                    String tableName = request.sourceTable();
                    if (tableName.length() > 25) {
                        tableName = tableName.substring(0, 25);
                    }
                    sheetName = tableName + " (" + (i + 1) + ")";
                }
                Sheet sheet = workbook.createSheet(sheetName);

                // Create header row
                Row headerRow = sheet.createRow(0);
                Cell labelHeader = headerRow.createCell(0);
                labelHeader.setCellValue("Label");
                labelHeader.setCellStyle(headerStyle);

                Cell valueHeader = headerRow.createCell(1);
                valueHeader.setCellValue("Value");
                valueHeader.setCellStyle(headerStyle);

                // Write data rows
                List<String> labels = response.labels();
                List<Double> values = response.values();

                for (int j = 0; j < labels.size(); j++) {
                    Row row = sheet.createRow(j + 1);
                    row.createCell(0).setCellValue(labels.get(j));
                    row.createCell(1).setCellValue(values.get(j));
                }

                sheet.autoSizeColumn(0);
                sheet.autoSizeColumn(1);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate Excel file", e);
        }
    }
}
