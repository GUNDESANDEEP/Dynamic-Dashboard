package com.axlero.dashboardbuilder.controllers;

import com.axlero.dashboardbuilder.dto.admin.AdminResetPasswordRequest;
import com.axlero.dashboardbuilder.dto.admin.AdminStatsDto;
import com.axlero.dashboardbuilder.dto.admin.AdminUserDto;
import com.axlero.dashboardbuilder.exceptions.UnauthorizedException;
import com.axlero.dashboardbuilder.security.CustomUserDetails;
import com.axlero.dashboardbuilder.services.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin Management", description = "Endpoints for platform administrators")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    private CustomUserDetails verifyAdminAccess() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new UnauthorizedException("User is not authenticated");
        }

        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            throw new UnauthorizedException("Access denied: Administrative privileges required.");
        }

        return userDetails;
    }

    @GetMapping("/stats")
    @Operation(summary = "Get platform overview stats")
    public ResponseEntity<AdminStatsDto> getPlatformStats() {
        verifyAdminAccess();
        return ResponseEntity.ok(adminService.getPlatformStats());
    }

    @GetMapping("/users")
    @Operation(summary = "Get all registered users and their status")
    public ResponseEntity<List<AdminUserDto>> getAllUsers() {
        verifyAdminAccess();
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PutMapping("/users/{id}/toggle-status")
    @Operation(summary = "Activate or deactivate a user account")
    public ResponseEntity<AdminUserDto> toggleUserStatus(@PathVariable Long id) {
        CustomUserDetails admin = verifyAdminAccess();
        AdminUserDto updated = adminService.toggleUserStatus(id, admin.getId());
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/users/{id}/reset-password")
    @Operation(summary = "Reset a user's password")
    public ResponseEntity<AdminUserDto> resetUserPassword(@PathVariable Long id,
                                                          @Valid @RequestBody AdminResetPasswordRequest request) {
        verifyAdminAccess();
        AdminUserDto updated = adminService.resetUserPassword(id, request.newPassword());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Permanently delete a user and all of their workspaces, dashboards, and widgets")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        CustomUserDetails admin = verifyAdminAccess();
        adminService.deleteUserEntirely(id, admin.getId());
        return ResponseEntity.ok(Map.of(
                "message", "User and all associated workspaces, dashboards, and widgets have been permanently deleted."
        ));
    }
}
