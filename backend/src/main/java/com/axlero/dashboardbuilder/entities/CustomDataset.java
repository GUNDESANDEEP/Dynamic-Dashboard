package com.axlero.dashboardbuilder.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "custom_datasets")
public class CustomDataset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String tableName;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private Long rowCount;

    @Column(columnDefinition = "TEXT")
    private String columnsJson;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public CustomDataset() {
    }

    public CustomDataset(String name, String tableName, String description, Long rowCount, String columnsJson) {
        this.name = name;
        this.tableName = tableName;
        this.description = description;
        this.rowCount = rowCount;
        this.columnsJson = columnsJson;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getRowCount() {
        return rowCount;
    }

    public void setRowCount(Long rowCount) {
        this.rowCount = rowCount;
    }

    public String getColumnsJson() {
        return columnsJson;
    }

    public void setColumnsJson(String columnsJson) {
        this.columnsJson = columnsJson;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

