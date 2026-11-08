package com.axlero.dashboardbuilder.repositories;

import com.axlero.dashboardbuilder.entities.SalesData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesDataRepository extends JpaRepository<SalesData, Long>, JpaSpecificationExecutor<SalesData> {
}

