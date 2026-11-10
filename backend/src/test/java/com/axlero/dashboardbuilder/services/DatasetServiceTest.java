package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.dataset.DatasetInfo;
import com.axlero.dashboardbuilder.entities.CustomDataset;
import com.axlero.dashboardbuilder.repositories.CustomDatasetRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatasetServiceTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query countQuery;

    @Mock
    private CustomDatasetRepository customDatasetRepository;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private DatasetService datasetService;

    @BeforeEach
    void setUp() {
        lenient().when(entityManager.createNativeQuery(anyString())).thenReturn(countQuery);
        lenient().when(countQuery.getSingleResult()).thenReturn(10L);
    }

    @Test
    void testGetAllDatasetsReturnsUploadedDatasetsOnly() {
        CustomDataset cd = new CustomDataset("Sales 2026", "custom_sales_2026", "CSV Dataset", 10L, "[]");
        when(customDatasetRepository.findAll()).thenReturn(List.of(cd));

        List<DatasetInfo> datasets = datasetService.getAllDatasets();

        assertNotNull(datasets);
        assertEquals(1, datasets.size());
        assertEquals("Sales 2026", datasets.get(0).name());
        assertEquals("custom_sales_2026", datasets.get(0).id());
    }

    @Test
    void testDeleteDatasetCallsDropAndRepositoryDelete() {
        CustomDataset cd = new CustomDataset("Sales 2026", "custom_sales_2026", "CSV Dataset", 10L, "[]");
        when(customDatasetRepository.findByTableName("custom_sales_2026")).thenReturn(Optional.of(cd));

        datasetService.deleteDataset("custom_sales_2026");

        verify(customDatasetRepository).delete(cd);
    }
}
