package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.dashboard.DashboardRequest;
import com.axlero.dashboardbuilder.dto.dashboard.DashboardResponse;
import com.axlero.dashboardbuilder.dto.widget.WidgetConfigResponse;
import com.axlero.dashboardbuilder.entities.Dashboard;
import com.axlero.dashboardbuilder.entities.User;
import com.axlero.dashboardbuilder.entities.WidgetConfig;
import com.axlero.dashboardbuilder.entities.Workspace;
import com.axlero.dashboardbuilder.exceptions.ResourceNotFoundException;
import com.axlero.dashboardbuilder.exceptions.UnauthorizedException;
import com.axlero.dashboardbuilder.repositories.DashboardRepository;
import com.axlero.dashboardbuilder.repositories.UserRepository;
import com.axlero.dashboardbuilder.repositories.WidgetConfigRepository;
import com.axlero.dashboardbuilder.repositories.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DashboardService {

    private final DashboardRepository dashboardRepository;
    private final WorkspaceRepository workspaceRepository;
    private final UserRepository userRepository;
    private final WidgetConfigRepository widgetConfigRepository;

    public DashboardService(DashboardRepository dashboardRepository,
                            WorkspaceRepository workspaceRepository,
                            UserRepository userRepository,
                            WidgetConfigRepository widgetConfigRepository) {
        this.dashboardRepository = dashboardRepository;
        this.workspaceRepository = workspaceRepository;
        this.userRepository = userRepository;
        this.widgetConfigRepository = widgetConfigRepository;
    }

    public DashboardResponse createDashboard(DashboardRequest request, Long userId) {
        Workspace workspace = workspaceRepository.findById(request.workspaceId())
                .orElseThrow(() -> new ResourceNotFoundException("Workspace", "id", request.workspaceId()));

        verifyWorkspaceAccess(workspace, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Dashboard dashboard = new Dashboard();
        dashboard.setTitle(request.title());
        dashboard.setDescription(request.description());
        dashboard.setWorkspace(workspace);
        dashboard.setCreatedBy(user);
        dashboard.setCreatedAt(LocalDateTime.now());
        dashboard.setUpdatedAt(LocalDateTime.now());

        Dashboard saved = dashboardRepository.save(dashboard);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<DashboardResponse> getDashboardsByWorkspace(Long workspaceId, Long userId) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace", "id", workspaceId));

        verifyWorkspaceAccess(workspace, userId);

        List<Dashboard> dashboards = dashboardRepository.findByWorkspaceId(workspaceId);
        return dashboards.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardById(Long id, Long userId) {
        Dashboard dashboard = dashboardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dashboard", "id", id));

        verifyWorkspaceAccess(dashboard.getWorkspace(), userId);

        return mapToResponse(dashboard);
    }

    public DashboardResponse updateDashboard(Long id, DashboardRequest request, Long userId) {
        Dashboard dashboard = dashboardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dashboard", "id", id));

        verifyWorkspaceAccess(dashboard.getWorkspace(), userId);

        dashboard.setTitle(request.title());
        dashboard.setDescription(request.description());
        dashboard.setUpdatedAt(LocalDateTime.now());

        if (request.workspaceId() != null && !request.workspaceId().equals(dashboard.getWorkspace().getId())) {
            Workspace newWorkspace = workspaceRepository.findById(request.workspaceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Workspace", "id", request.workspaceId()));
            verifyWorkspaceAccess(newWorkspace, userId);
            dashboard.setWorkspace(newWorkspace);
        }

        Dashboard saved = dashboardRepository.save(dashboard);
        return mapToResponse(saved);
    }

    public void deleteDashboard(Long id, Long userId) {
        Dashboard dashboard = dashboardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dashboard", "id", id));

        verifyWorkspaceAccess(dashboard.getWorkspace(), userId);

        dashboardRepository.delete(dashboard);
    }

    private void verifyWorkspaceAccess(Workspace workspace, Long userId) {
        boolean isOwner = workspace.getOwner().getId().equals(userId);
        boolean isMember = workspace.getMembers() != null &&
                workspace.getMembers().stream().anyMatch(m -> m.getId().equals(userId));

        if (!isOwner && !isMember) {
            throw new UnauthorizedException("You do not have access to this workspace");
        }
    }

    private DashboardResponse mapToResponse(Dashboard dashboard) {
        List<WidgetConfigResponse> widgetResponses;

        if (dashboard.getWidgets() != null && !dashboard.getWidgets().isEmpty()) {
            widgetResponses = dashboard.getWidgets().stream()
                    .map(this::mapWidgetToResponse)
                    .collect(Collectors.toList());
        } else {
            widgetResponses = Collections.emptyList();
        }

        return new DashboardResponse(
                dashboard.getId(),
                dashboard.getTitle(),
                dashboard.getDescription(),
                dashboard.getWorkspace().getId(),
                dashboard.getWorkspace().getName(),
                widgetResponses,
                dashboard.getCreatedAt(),
                dashboard.getUpdatedAt()
        );
    }

    private WidgetConfigResponse mapWidgetToResponse(WidgetConfig widget) {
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
