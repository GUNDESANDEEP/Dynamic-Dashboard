package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.widget.WidgetConfigRequest;
import com.axlero.dashboardbuilder.dto.widget.WidgetConfigResponse;
import com.axlero.dashboardbuilder.entities.Dashboard;
import com.axlero.dashboardbuilder.entities.WidgetConfig;
import com.axlero.dashboardbuilder.entities.Workspace;
import com.axlero.dashboardbuilder.entities.enums.ChartType;
import com.axlero.dashboardbuilder.entities.enums.MetricType;
import com.axlero.dashboardbuilder.exceptions.ResourceNotFoundException;
import com.axlero.dashboardbuilder.exceptions.UnauthorizedException;
import com.axlero.dashboardbuilder.repositories.DashboardRepository;
import com.axlero.dashboardbuilder.repositories.WidgetConfigRepository;
import com.axlero.dashboardbuilder.repositories.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class WidgetConfigService {

    private final WidgetConfigRepository widgetConfigRepository;
    private final DashboardRepository dashboardRepository;
    private final WorkspaceRepository workspaceRepository;

    public WidgetConfigService(WidgetConfigRepository widgetConfigRepository,
                               DashboardRepository dashboardRepository,
                               WorkspaceRepository workspaceRepository) {
        this.widgetConfigRepository = widgetConfigRepository;
        this.dashboardRepository = dashboardRepository;
        this.workspaceRepository = workspaceRepository;
    }

    public WidgetConfigResponse addWidget(Long dashboardId, WidgetConfigRequest request, Long userId) {
        Dashboard dashboard = dashboardRepository.findById(dashboardId)
                .orElseThrow(() -> new ResourceNotFoundException("Dashboard", "id", dashboardId));

        verifyDashboardAccess(dashboard, userId);

        WidgetConfig widget = new WidgetConfig();
        widget.setTitle(request.title());
        widget.setChartType(ChartType.valueOf(request.chartType()));
        widget.setMetricType(MetricType.valueOf(request.metricType()));
        widget.setSourceTable(request.sourceTable());
        widget.setAggregateColumn(request.aggregateColumn());
        widget.setGroupByColumn(request.groupByColumn());
        widget.setFilterJson(request.filterJson());
        widget.setPositionX(request.positionX());
        widget.setPositionY(request.positionY());
        widget.setWidth(request.width());
        widget.setHeight(request.height());
        widget.setDashboard(dashboard);

        WidgetConfig saved = widgetConfigRepository.save(widget);
        return mapToResponse(saved);
    }

    public WidgetConfigResponse updateWidget(Long widgetId, WidgetConfigRequest request, Long userId) {
        WidgetConfig widget = widgetConfigRepository.findById(widgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Widget", "id", widgetId));

        verifyDashboardAccess(widget.getDashboard(), userId);

        widget.setTitle(request.title());
        widget.setChartType(ChartType.valueOf(request.chartType()));
        widget.setMetricType(MetricType.valueOf(request.metricType()));
        widget.setSourceTable(request.sourceTable());
        widget.setAggregateColumn(request.aggregateColumn());
        widget.setGroupByColumn(request.groupByColumn());
        widget.setFilterJson(request.filterJson());
        widget.setPositionX(request.positionX());
        widget.setPositionY(request.positionY());
        widget.setWidth(request.width());
        widget.setHeight(request.height());

        WidgetConfig saved = widgetConfigRepository.save(widget);
        return mapToResponse(saved);
    }

    public void deleteWidget(Long widgetId, Long userId) {
        WidgetConfig widget = widgetConfigRepository.findById(widgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Widget", "id", widgetId));

        verifyDashboardAccess(widget.getDashboard(), userId);

        widgetConfigRepository.delete(widget);
    }

    @Transactional(readOnly = true)
    public List<WidgetConfigResponse> getWidgetsByDashboard(Long dashboardId, Long userId) {
        Dashboard dashboard = dashboardRepository.findById(dashboardId)
                .orElseThrow(() -> new ResourceNotFoundException("Dashboard", "id", dashboardId));

        verifyDashboardAccess(dashboard, userId);

        List<WidgetConfig> widgets = widgetConfigRepository.findByDashboardId(dashboardId);
        return widgets.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private void verifyDashboardAccess(Dashboard dashboard, Long userId) {
        Workspace workspace = dashboard.getWorkspace();
        boolean isOwner = workspace.getOwner().getId().equals(userId);
        boolean isMember = workspace.getMembers() != null &&
                workspace.getMembers().stream().anyMatch(m -> m.getId().equals(userId));

        if (!isOwner && !isMember) {
            throw new UnauthorizedException("You do not have access to this dashboard's workspace");
        }
    }

    private WidgetConfigResponse mapToResponse(WidgetConfig widget) {
        return new WidgetConfigResponse(
                widget.getId(),
                widget.getTitle(),
                widget.getChartType() != null ? widget.getChartType().name() : null,
                widget.getMetricType() != null ? widget.getMetricType().name() : null,
                widget.getSourceTable(),
                widget.getAggregateColumn(),
                widget.getGroupByColumn(),
                widget.getPositionX(),
                widget.getPositionY(),
                widget.getWidth(),
                widget.getHeight()
        );
    }
}
