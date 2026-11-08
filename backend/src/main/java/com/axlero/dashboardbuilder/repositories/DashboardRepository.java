package com.axlero.dashboardbuilder.repositories;

import com.axlero.dashboardbuilder.entities.Dashboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DashboardRepository extends JpaRepository<Dashboard, Long> {

    List<Dashboard> findByWorkspaceId(Long workspaceId);

    List<Dashboard> findByCreatedById(Long userId);
}
