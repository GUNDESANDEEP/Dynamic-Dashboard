package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.workspace.WorkspaceRequest;
import com.axlero.dashboardbuilder.dto.workspace.WorkspaceResponse;
import com.axlero.dashboardbuilder.entities.User;
import com.axlero.dashboardbuilder.entities.Workspace;
import com.axlero.dashboardbuilder.exceptions.ResourceNotFoundException;
import com.axlero.dashboardbuilder.exceptions.UnauthorizedException;
import com.axlero.dashboardbuilder.repositories.UserRepository;
import com.axlero.dashboardbuilder.repositories.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final UserRepository userRepository;

    public WorkspaceService(WorkspaceRepository workspaceRepository,
                            UserRepository userRepository) {
        this.workspaceRepository = workspaceRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public WorkspaceResponse createWorkspace(WorkspaceRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Workspace workspace = new Workspace();
        workspace.setName(request.name());
        workspace.setDescription(request.description());
        workspace.setOwner(user);
        workspace.setCreatedAt(LocalDateTime.now());

        if (workspace.getMembers() == null) {
            workspace.setMembers(new HashSet<>());
        }
        workspace.getMembers().add(user);

        Workspace saved = workspaceRepository.save(workspace);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<WorkspaceResponse> getWorkspacesForUser(Long userId) {
        List<Workspace> workspaces = workspaceRepository.findAllAccessibleByUserId(userId);
        return workspaces.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public WorkspaceResponse getWorkspaceById(Long id, Long userId) {
        Workspace workspace = workspaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace", "id", id));

        if (!hasAccess(workspace, userId)) {
            throw new UnauthorizedException("You do not have access to this workspace");
        }

        return mapToResponse(workspace);
    }

    @Transactional
    public WorkspaceResponse updateWorkspace(Long id, WorkspaceRequest request, Long userId) {
        Workspace workspace = workspaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace", "id", id));

        if (!workspace.getOwner().getId().equals(userId)) {
            throw new UnauthorizedException("Only the workspace owner can update this workspace");
        }

        workspace.setName(request.name());
        workspace.setDescription(request.description());

        Workspace saved = workspaceRepository.save(workspace);
        return mapToResponse(saved);
    }

    @Transactional
    public void deleteWorkspace(Long id, Long userId) {
        Workspace workspace = workspaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace", "id", id));

        if (!workspace.getOwner().getId().equals(userId)) {
            throw new UnauthorizedException("Only the workspace owner can delete this workspace");
        }

        workspaceRepository.delete(workspace);
    }

    @Transactional
    public void addMember(Long workspaceId, Long memberUserId, Long requestingUserId) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace", "id", workspaceId));

        if (!workspace.getOwner().getId().equals(requestingUserId)) {
            throw new UnauthorizedException("Only the workspace owner can add members");
        }

        User member = userRepository.findById(memberUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", memberUserId));

        if (workspace.getMembers() == null) {
            workspace.setMembers(new HashSet<>());
        }
        workspace.getMembers().add(member);

        workspaceRepository.save(workspace);
    }

    private boolean hasAccess(Workspace workspace, Long userId) {
        if (workspace.getOwner().getId().equals(userId)) {
            return true;
        }
        if (workspace.getMembers() != null) {
            return workspace.getMembers().stream()
                    .anyMatch(member -> member.getId().equals(userId));
        }
        return false;
    }

    private WorkspaceResponse mapToResponse(Workspace workspace) {
        int memberCount = workspace.getMembers() != null ? workspace.getMembers().size() : 0;
        return new WorkspaceResponse(
                workspace.getId(),
                workspace.getName(),
                workspace.getDescription(),
                workspace.getOwner().getUsername(),
                memberCount,
                workspace.getCreatedAt()
        );
    }
}
