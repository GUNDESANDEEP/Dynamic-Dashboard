package com.axlero.dashboardbuilder.repositories;

import com.axlero.dashboardbuilder.entities.WidgetConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WidgetConfigRepository extends JpaRepository<WidgetConfig, Long> {

    List<WidgetConfig> findByDashboardId(Long dashboardId);

    void deleteByDashboardId(Long dashboardId);
}
