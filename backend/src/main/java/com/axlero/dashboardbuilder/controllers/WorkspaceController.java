package com.axlero.dashboardbuilder.controllers;

import com.axlero.dashboardbuilder.dto.workspace.WorkspaceRequest;
import com.axlero.dashboardbuilder.dto.workspace.WorkspaceResponse;
import com.axlero.dashboardbuilder.security.CustomUserDetails;
import com.axlero.dashboardbuilder.services.WorkspaceService;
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
@RequestMapping("/api/workspaces")
@Tag(name = "Workspaces")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    private Long getCurrentUserId() {
        org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new com.axlero.dashboardbuilder.exceptions.UnauthorizedException("User is not authenticated");
        }
        return userDetails.getId();
    }

    @PostMapping
    @Operation(summary = "Create a workspace", description = "Creates a new workspace for the authenticated user")
    public ResponseEntity<WorkspaceResponse> createWorkspace(@Valid @RequestBody WorkspaceRequest request) {
        WorkspaceResponse response = workspaceService.createWorkspace(request, getCurrentUserId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get all workspaces", description = "Returns all workspaces accessible by the authenticated user")
    public ResponseEntity<List<WorkspaceResponse>> getWorkspaces() {
        List<WorkspaceResponse> workspaces = workspaceService.getWorkspacesForUser(getCurrentUserId());
        return ResponseEntity.ok(workspaces);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get workspace by ID", description = "Returns a specific workspace if the user has access")
    public ResponseEntity<WorkspaceResponse> getWorkspaceById(@PathVariable Long id) {
        WorkspaceResponse response = workspaceService.getWorkspaceById(id, getCurrentUserId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update workspace", description = "Updates a workspace owned by the authenticated user")
    public ResponseEntity<WorkspaceResponse> updateWorkspace(@PathVariable Long id,
                                                              @Valid @RequestBody WorkspaceRequest request) {
        WorkspaceResponse response = workspaceService.updateWorkspace(id, request, getCurrentUserId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete workspace", description = "Deletes a workspace owned by the authenticated user")
    public ResponseEntity<Void> deleteWorkspace(@PathVariable Long id) {
        workspaceService.deleteWorkspace(id, getCurrentUserId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/members/{userId}")
    @Operation(summary = "Add member to workspace", description = "Adds a user as a member to the workspace (owner only)")
    public ResponseEntity<Void> addMember(@PathVariable Long id, @PathVariable Long userId) {
        workspaceService.addMember(id, userId, getCurrentUserId());
        return ResponseEntity.ok().build();
    }
}
