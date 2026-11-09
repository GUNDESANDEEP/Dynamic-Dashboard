package com.axlero.dashboardbuilder.controllers;

import com.axlero.dashboardbuilder.dto.dashboard.DashboardRequest;
import com.axlero.dashboardbuilder.dto.dashboard.DashboardResponse;
import com.axlero.dashboardbuilder.security.CustomUserDetails;
import com.axlero.dashboardbuilder.services.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboards")
@Tag(name = "Dashboards")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    private Long getCurrentUserId() {
        org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new com.axlero.dashboardbuilder.exceptions.UnauthorizedException("User is not authenticated");
        }
        return userDetails.getId();
    }

    @PostMapping
    @Operation(summary = "Create a dashboard", description = "Creates a new dashboard in the specified workspace")
    public ResponseEntity<DashboardResponse> createDashboard(@Valid @RequestBody DashboardRequest request) {
        DashboardResponse response = dashboardService.createDashboard(request, getCurrentUserId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/workspace/{workspaceId}")
    @Operation(summary = "Get dashboards by workspace", description = "Returns all dashboards in a workspace")
    public ResponseEntity<List<DashboardResponse>> getDashboardsByWorkspace(@PathVariable Long workspaceId) {
        List<DashboardResponse> dashboards = dashboardService.getDashboardsByWorkspace(workspaceId, getCurrentUserId());
        return ResponseEntity.ok(dashboards);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get dashboard by ID", description = "Returns a specific dashboard if the user has access")
    public ResponseEntity<DashboardResponse> getDashboardById(@PathVariable Long id) {
        DashboardResponse response = dashboardService.getDashboardById(id, getCurrentUserId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update dashboard", description = "Updates a dashboard if the user has workspace access")
    public ResponseEntity<DashboardResponse> updateDashboard(@PathVariable Long id,
                                                              @Valid @RequestBody DashboardRequest request) {
        DashboardResponse response = dashboardService.updateDashboard(id, request, getCurrentUserId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete dashboard", description = "Deletes a dashboard if the user has workspace access")
    public ResponseEntity<Void> deleteDashboard(@PathVariable Long id) {
        dashboardService.deleteDashboard(id, getCurrentUserId());
        return ResponseEntity.noContent().build();
    }
}
