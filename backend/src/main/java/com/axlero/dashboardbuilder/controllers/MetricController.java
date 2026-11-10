package com.axlero.dashboardbuilder.controllers;

import com.axlero.dashboardbuilder.dto.metric.MetricRequest;
import com.axlero.dashboardbuilder.dto.metric.MetricResponse;
import com.axlero.dashboardbuilder.services.MetricService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/metrics")
@Tag(name = "Metrics")
public class MetricController {

    private final MetricService metricService;

    public MetricController(MetricService metricService) {
        this.metricService = metricService;
    }

    @PostMapping({"/execute", "/aggregate"})
    @Operation(summary = "Execute a metric query", description = "Executes a dynamic metric query against a whitelisted table and returns aggregated results")
    public ResponseEntity<MetricResponse> executeMetric(@Valid @RequestBody MetricRequest request) {
        MetricResponse response = metricService.executeMetric(request);
        return ResponseEntity.ok(response);
    }
}
