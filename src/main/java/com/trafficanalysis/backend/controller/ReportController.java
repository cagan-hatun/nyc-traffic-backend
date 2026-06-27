package com.trafficanalysis.backend.controller;

import com.trafficanalysis.backend.model.Report;
import com.trafficanalysis.backend.model.ReportStatus;
import com.trafficanalysis.backend.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/approved")
    public List<Report> getApproved() {
        return reportService.getApprovedReports();
    }

    @PostMapping
    public ResponseEntity<?> createReport(
            Authentication auth,
            @RequestParam Double lat,
            @RequestParam Double lon,
            @RequestParam(required = false) String address,
            @RequestParam String category,
            @RequestParam String description,
            @RequestParam(required = false) MultipartFile photo) {
        try {
            Report report = reportService.createReport(
                    auth.getName(), lat, lon, address, category, description, photo);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyReports(Authentication auth) {
        return ResponseEntity.ok(reportService.getUserReports(auth.getName()));
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok(reportService.getStats());
    }

    @GetMapping("/all")
    public List<Report> getAllReports() {
        return reportService.getAllReports();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReport(@PathVariable Long id) {
        try {
            reportService.deleteReport(id);
            return ResponseEntity.ok(Map.of("message", "Bildirim silindi"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String adminNote) {
        try {
            Report report = reportService.updateStatus(
                    id, ReportStatus.valueOf(status), adminNote);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
