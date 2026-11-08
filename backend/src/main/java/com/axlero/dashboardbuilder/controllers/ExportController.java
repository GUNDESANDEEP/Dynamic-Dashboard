package com.axlero.dashboardbuilder.controllers;

import com.axlero.dashboardbuilder.dto.metric.MetricRequest;
import com.axlero.dashboardbuilder.services.ExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/export")
@Tag(name = "Export")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    @PostMapping("/csv")
    @Operation(summary = "Export metric data as CSV", description = "Executes a metric query and returns the results as a downloadable CSV file")
    public ResponseEntity<byte[]> exportToCsv(@RequestBody MetricRequest request) {
        byte[] csvData = exportService.exportToCsv(request);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "dashboard-export.csv");
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=dashboard-export.csv");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvData);
    }

    @PostMapping("/excel")
    @Operation(summary = "Export metric data as Excel", description = "Executes a metric query and returns the results as a downloadable Excel file")
    public ResponseEntity<byte[]> exportToExcel(@RequestBody MetricRequest request) {
        byte[] excelData = exportService.exportToExcel(request);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=dashboard-export.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }
}
