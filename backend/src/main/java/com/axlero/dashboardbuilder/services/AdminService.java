package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.admin.AdminStatsDto;
import com.axlero.dashboardbuilder.dto.admin.AdminUserDto;
import com.axlero.dashboardbuilder.entities.Dashboard;
import com.axlero.dashboardbuilder.entities.User;
import com.axlero.dashboardbuilder.entities.Workspace;
import com.axlero.dashboardbuilder.entities.enums.Role;
import com.axlero.dashboardbuilder.exceptions.BadRequestException;
import com.axlero.dashboardbuilder.exceptions.ResourceNotFoundException;
import com.axlero.dashboardbuilder.repositories.CustomDatasetRepository;
import com.axlero.dashboardbuilder.repositories.DashboardRepository;
import com.axlero.dashboardbuilder.repositories.UserRepository;
import com.axlero.dashboardbuilder.repositories.WorkspaceRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class AdminService {

    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final DashboardRepository dashboardRepository;
    private final CustomDatasetRepository customDatasetRepository;
    private final PasswordEncoder passwordEncoder;

    @PersistenceContext
    private EntityManager entityManager;

    public AdminService(UserRepository userRepository,
                        WorkspaceRepository workspaceRepository,
                        DashboardRepository dashboardRepository,
                        CustomDatasetRepository customDatasetRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.workspaceRepository = workspaceRepository;
        this.dashboardRepository = dashboardRepository;
        this.customDatasetRepository = customDatasetRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public AdminStatsDto getPlatformStats() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.findAll().stream().filter(User::isActive).count();
        long totalWorkspaces = workspaceRepository.count();
        long totalDashboards = dashboardRepository.count();
        long totalDatasets = customDatasetRepository.count();

        return new AdminStatsDto(totalUsers, activeUsers, totalWorkspaces, totalDashboards, totalDatasets);
    }

    @Transactional(readOnly = true)
    public List<AdminUserDto> getAllUsers() {
        List<User> users = new ArrayList<>(userRepository.findAll());
        users.sort((a, b) -> Long.compare(b.getId(), a.getId()));
        List<AdminUserDto> result = new ArrayList<>();

        for (User u : users) {
            result.add(toAdminUserDto(u));
        }

        return result;
    }

    public AdminUserDto toggleUserStatus(Long userId, Long currentAdminId) {
        if (userId.equals(currentAdminId)) {
            throw new BadRequestException("Administrators cannot deactivate their own account.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        user.setActive(!user.isActive());
        User saved = userRepository.save(user);

        return toAdminUserDto(saved);
    }

    public AdminUserDto resetUserPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetRequested(false);
        user.setResetRequestedAt(null);
        User saved = userRepository.save(user);

        return toAdminUserDto(saved);
    }

    /**
     * Permanently deletes a user and cascades deletion to all memberships,
     * dashboards created by the user, and workspaces owned by the user (with their widgets).
     */
    public void deleteUserEntirely(Long userId, Long currentAdminId) {
        if (userId.equals(currentAdminId)) {
            throw new BadRequestException("Administrators cannot delete their own account.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (user.getRole() == Role.ROLE_ADMIN) {
            throw new BadRequestException("Cannot delete an administrator account.");
        }

        // 1. Remove user from any shared workspace memberships
        List<Workspace> allWorkspaces = workspaceRepository.findAll();
        for (Workspace ws : allWorkspaces) {
            if (ws.getMembers().removeIf(member -> member.getId().equals(userId))) {
                workspaceRepository.save(ws);
            }
        }

        // 2. Delete all dashboards created by this user (including inside other owners' workspaces)
        List<Dashboard> createdDashboards = dashboardRepository.findByCreatedById(userId);
        for (Dashboard dashboard : createdDashboards) {
            if (dashboard.getWorkspace() != null) {
                dashboard.getWorkspace().getDashboards().remove(dashboard);
            }
            dashboardRepository.delete(dashboard);
        }
        entityManager.flush();

        // 3. Delete all workspaces owned by this user (cascades remaining dashboards & widgets)
        List<Workspace> ownedWorkspaces = workspaceRepository.findByOwnerId(userId);
        for (Workspace ws : ownedWorkspaces) {
            ws.getMembers().clear();
            workspaceRepository.delete(ws);
        }
        entityManager.flush();

        // 4. Delete the user record permanently
        userRepository.delete(user);
        entityManager.flush();
    }

    private AdminUserDto toAdminUserDto(User u) {
        int wsCount = 0;
        try {
            wsCount = workspaceRepository.findAllAccessibleByUserId(u.getId()).size();
        } catch (Exception ignored) {
        }

        return new AdminUserDto(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getRole().name(),
                u.isActive(),
                u.isPasswordResetRequested(),
                u.getResetRequestedAt(),
                u.getCreatedAt(),
                u.getLastLoginAt(),
                wsCount
        );
    }
}
