package com.axlero.dashboardbuilder.controllers;

import com.axlero.dashboardbuilder.dto.widget.WidgetConfigRequest;
import com.axlero.dashboardbuilder.dto.widget.WidgetConfigResponse;
import com.axlero.dashboardbuilder.security.CustomUserDetails;
import com.axlero.dashboardbuilder.services.WidgetConfigService;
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
@RequestMapping("/api/widgets")
@Tag(name = "Widgets")
public class WidgetController {

    private final WidgetConfigService widgetConfigService;

    public WidgetController(WidgetConfigService widgetConfigService) {
        this.widgetConfigService = widgetConfigService;
    }

    private Long getCurrentUserId() {
        org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new com.axlero.dashboardbuilder.exceptions.UnauthorizedException("User is not authenticated");
        }
        return userDetails.getId();
    }

    @PostMapping("/dashboard/{dashboardId}")
    @Operation(summary = "Add widget to dashboard", description = "Creates a new widget on the specified dashboard")
    public ResponseEntity<WidgetConfigResponse> addWidget(@PathVariable Long dashboardId,
                                                           @Valid @RequestBody WidgetConfigRequest request) {
        WidgetConfigResponse response = widgetConfigService.addWidget(dashboardId, request, getCurrentUserId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/dashboard/{dashboardId}")
    @Operation(summary = "Get widgets by dashboard", description = "Returns all widgets on a dashboard")
    public ResponseEntity<List<WidgetConfigResponse>> getWidgetsByDashboard(@PathVariable Long dashboardId) {
        List<WidgetConfigResponse> widgets = widgetConfigService.getWidgetsByDashboard(dashboardId, getCurrentUserId());
        return ResponseEntity.ok(widgets);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update widget", description = "Updates a widget if the user has dashboard access")
    public ResponseEntity<WidgetConfigResponse> updateWidget(@PathVariable Long id,
                                                              @Valid @RequestBody WidgetConfigRequest request) {
        WidgetConfigResponse response = widgetConfigService.updateWidget(id, request, getCurrentUserId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete widget", description = "Deletes a widget if the user has dashboard access")
    public ResponseEntity<Void> deleteWidget(@PathVariable Long id) {
        widgetConfigService.deleteWidget(id, getCurrentUserId());
        return ResponseEntity.noContent().build();
    }
}
