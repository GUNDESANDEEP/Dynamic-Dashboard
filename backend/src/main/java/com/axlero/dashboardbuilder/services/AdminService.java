package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.admin.AdminStatsDto;
import com.axlero.dashboardbuilder.dto.admin.AdminUserDto;
import com.axlero.dashboardbuilder.entities.User;
import com.axlero.dashboardbuilder.exceptions.BadRequestException;
import com.axlero.dashboardbuilder.exceptions.ResourceNotFoundException;
import com.axlero.dashboardbuilder.repositories.CustomDatasetRepository;
import com.axlero.dashboardbuilder.repositories.DashboardRepository;
import com.axlero.dashboardbuilder.repositories.UserRepository;
import com.axlero.dashboardbuilder.repositories.WorkspaceRepository;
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

    public AdminService(UserRepository userRepository,
                        WorkspaceRepository workspaceRepository,
                        DashboardRepository dashboardRepository,
                        CustomDatasetRepository customDatasetRepository) {
        this.userRepository = userRepository;
        this.workspaceRepository = workspaceRepository;
        this.dashboardRepository = dashboardRepository;
        this.customDatasetRepository = customDatasetRepository;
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
        List<User> users = userRepository.findAll();
        List<AdminUserDto> result = new ArrayList<>();

        for (User u : users) {
            int wsCount = 0;
            try {
                wsCount = workspaceRepository.findAllAccessibleByUserId(u.getId()).size();
            } catch (Exception ignored) {
            }

            result.add(new AdminUserDto(
                    u.getId(),
                    u.getUsername(),
                    u.getEmail(),
                    u.getRole().name(),
                    u.isActive(),
                    u.getCreatedAt(),
                    u.getLastLoginAt(),
                    wsCount
            ));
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

        int wsCount = workspaceRepository.findAllAccessibleByUserId(saved.getId()).size();

        return new AdminUserDto(
                saved.getId(),
                saved.getUsername(),
                saved.getEmail(),
                saved.getRole().name(),
                saved.isActive(),
                saved.getCreatedAt(),
                saved.getLastLoginAt(),
                wsCount
        );
    }
}
