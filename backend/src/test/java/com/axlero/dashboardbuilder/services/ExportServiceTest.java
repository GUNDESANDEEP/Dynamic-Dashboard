package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.metric.MetricRequest;
import com.axlero.dashboardbuilder.dto.metric.MetricResponse;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExportServiceTest {

    @Mock
    private MetricService metricService;

    @InjectMocks
    private ExportService exportService;

    @Test
    @DisplayName("Should generate valid CSV with headers and rows")
    void testExportToCsv_Success() {
        MetricRequest request = new MetricRequest("sales_data", "SUM", "amount", "region", Collections.emptyMap());
        MetricResponse mockResponse = new MetricResponse(
                List.of("North", "South"),
                List.of(100.0, 200.0),
                "SUM"
        );
        when(metricService.executeMetric(any())).thenReturn(mockResponse);

        byte[] csvBytes = exportService.exportToCsv(request);
        String csvContent = new String(csvBytes, StandardCharsets.UTF_8);

        assertTrue(csvContent.contains("Label,Value"));
        assertTrue(csvContent.contains("North,100.0"));
        assertTrue(csvContent.contains("South,200.0"));
    }

    @Test
    @DisplayName("Should generate valid Excel workbook using Apache POI")
    void testExportToExcel_Success() throws Exception {
        MetricRequest request = new MetricRequest("sales_data", "SUM", "amount", "region", Collections.emptyMap());
        MetricResponse mockResponse = new MetricResponse(
                List.of("Electronics", "Clothing"),
                List.of(5000.0, 3000.0),
                "SUM"
        );
        when(metricService.executeMetric(any())).thenReturn(mockResponse);

        byte[] excelBytes = exportService.exportToExcel(request);

        assertNotNull(excelBytes);
        assertTrue(excelBytes.length > 0);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excelBytes))) {
            Sheet sheet = workbook.getSheet("Dashboard Data");
            assertNotNull(sheet);
            assertEquals("Label", sheet.getRow(0).getCell(0).getStringCellValue());
            assertEquals("Value", sheet.getRow(0).getCell(1).getStringCellValue());
            assertEquals("Electronics", sheet.getRow(1).getCell(0).getStringCellValue());
            assertEquals(5000.0, sheet.getRow(1).getCell(1).getNumericCellValue());
        }
    }
}

