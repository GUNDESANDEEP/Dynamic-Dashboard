package com.axlero.dashboardbuilder.controllers;

import com.axlero.dashboardbuilder.dto.dataset.DatasetInfo;
import com.axlero.dashboardbuilder.dto.dataset.DatasetPreview;
import com.axlero.dashboardbuilder.services.DatasetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/datasets")
public class DatasetController {

    private final DatasetService datasetService;

    public DatasetController(DatasetService datasetService) {
        this.datasetService = datasetService;
    }

    @GetMapping
    public ResponseEntity<List<DatasetInfo>> getAllDatasets() {
        return ResponseEntity.ok(datasetService.getAllDatasets());
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<DatasetPreview> getDatasetPreview(
            @PathVariable String id,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(datasetService.getDatasetPreview(id, limit));
    }

    @PostMapping("/upload")
    @Transactional
    public ResponseEntity<DatasetInfo> uploadDataset(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "name", required = false) String name) {
        DatasetInfo created = datasetService.uploadCsvDataset(name, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteDataset(@PathVariable String id) {
        datasetService.deleteDataset(id);
        return ResponseEntity.noContent().build();
    }
}

