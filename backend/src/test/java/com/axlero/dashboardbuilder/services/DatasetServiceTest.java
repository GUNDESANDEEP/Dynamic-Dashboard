package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.dataset.DatasetInfo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatasetServiceTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query countQuery;

    @InjectMocks
    private DatasetService datasetService;

    @BeforeEach
    void setUp() {
        lenient().when(entityManager.createNativeQuery(anyString())).thenReturn(countQuery);
        lenient().when(countQuery.getSingleResult()).thenReturn(12L);
    }

    @Test
    void testGetAllDatasetsContainsSalesData() {
        List<DatasetInfo> datasets = datasetService.getAllDatasets();

        assertNotNull(datasets);
        assertFalse(datasets.isEmpty());

        DatasetInfo salesDataset = datasets.stream()
                .filter(d -> "sales_data".equalsIgnoreCase(d.id()))
                .findFirst()
                .orElse(null);

        assertNotNull(salesDataset);
        assertEquals("Regional Sales & Performance", salesDataset.name());
        assertTrue(salesDataset.columns().stream().anyMatch(c -> "region".equals(c.name())));
        assertTrue(salesDataset.columns().stream().anyMatch(c -> "amount".equals(c.name()) && c.numeric()));
    }

    @Test
    void testGetAllDatasetsContainsDefaultCatalogs() {
        List<DatasetInfo> datasets = datasetService.getAllDatasets();

        List<String> ids = datasets.stream().map(DatasetInfo::id).toList();
        assertTrue(ids.contains("sales_data"));
        assertTrue(ids.contains("users"));
        assertTrue(ids.contains("workspaces"));
        assertTrue(ids.contains("dashboards"));
        assertTrue(ids.contains("widget_configs"));
    }
}

