package com.axlero.dashboardbuilder.repositories;

import com.axlero.dashboardbuilder.entities.CustomDataset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomDatasetRepository extends JpaRepository<CustomDataset, Long> {
    Optional<CustomDataset> findByTableName(String tableName);
    boolean existsByTableName(String tableName);
    void deleteByTableName(String tableName);
}

