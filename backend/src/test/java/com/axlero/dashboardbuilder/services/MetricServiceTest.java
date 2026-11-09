package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.metric.MetricRequest;
import com.axlero.dashboardbuilder.dto.metric.MetricResponse;
import com.axlero.dashboardbuilder.exceptions.BadRequestException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetricServiceTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query query;

    @InjectMocks
    private MetricService metricService;

    @Test
    @DisplayName("Should execute valid SUM aggregation query")
    void testExecuteMetric_SumAggregation_Success() {
        MetricRequest request = new MetricRequest(
                "sales_data",
                "SUM",
                "amount",
                "region",
                Map.of("status", "COMPLETED")
        );

        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.setParameter(anyString(), any())).thenReturn(query);
        
        List<Object> mockResults = List.of(
                new Object[]{"North", 15000.0},
                new Object[]{"South", 22000.0}
        );
        when(query.getResultList()).thenReturn(mockResults);

        MetricResponse response = metricService.executeMetric(request);

        assertNotNull(response);
        assertEquals("SUM", response.metricType());
        assertEquals(2, response.labels().size());
        assertEquals("North", response.labels().get(0));
        assertEquals(15000.0, response.values().get(0));
        assertEquals("South", response.labels().get(1));
        assertEquals(22000.0, response.values().get(1));
    }

    @Test
    @DisplayName("Should throw BadRequestException when table is not in whitelist")
    void testExecuteMetric_InvalidTable_ThrowsException() {
        MetricRequest request = new MetricRequest(
                "passwords_table; DROP TABLE users; --",
                "SUM",
                "amount",
                null,
                Collections.emptyMap()
        );

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                metricService.executeMetric(request)
        );

        assertTrue(ex.getMessage().contains("not allowed"));
    }

    @Test
    @DisplayName("Should throw BadRequestException when column has SQL injection payload")
    void testExecuteMetric_SqlInjectionColumn_ThrowsException() {
        MetricRequest request = new MetricRequest(
                "sales_data",
                "SUM",
                "amount; DROP TABLE sales_data;",
                null,
                Collections.emptyMap()
        );

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                metricService.executeMetric(request)
        );

        assertTrue(ex.getMessage().contains("Invalid aggregate column name"));
    }

    @Test
    @DisplayName("Should return single aggregated total when groupBy is null")
    void testExecuteMetric_NoGroupBy_ReturnsTotal() {
        MetricRequest request = new MetricRequest(
                "orders",
                "COUNT",
                "id",
                null,
                Collections.emptyMap()
        );

        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(150L));

        MetricResponse response = metricService.executeMetric(request);

        assertNotNull(response);
        assertEquals(1, response.labels().size());
        assertEquals("Total", response.labels().get(0));
        assertEquals(150.0, response.values().get(0));
    }
}

