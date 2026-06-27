package com.trafficanalysis.backend.service;

import com.trafficanalysis.backend.model.*;
import com.trafficanalysis.backend.repository.ReportRepository;
import com.trafficanalysis.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    @Value("${upload.dir}")
    private String uploadDir;

    public ReportService(ReportRepository reportRepository, UserRepository userRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
    }

    public Report createReport(String username, Double lat, Double lon,
                               String address, String category,
                               String description, MultipartFile photo) throws IOException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        Report report = new Report();
        report.setUser(user);
        report.setLat(lat);
        report.setLon(lon);
        report.setAddress(address);
        report.setCategory(category);
        report.setDescription(description);

        if (photo != null && !photo.isEmpty()) {
            String filename = UUID.randomUUID() + "_" + photo.getOriginalFilename();
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);
            Files.copy(photo.getInputStream(), uploadPath.resolve(filename),
                    StandardCopyOption.REPLACE_EXISTING);
            report.setPhotoPath(filename);
        }

        return reportRepository.save(report);
    }

    public List<Report> getApprovedReports() {
        return reportRepository.findByStatusOrderByCreatedAtDesc(ReportStatus.APPROVED);
    }

    public List<Report> getAllReports() {
        return reportRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Report> getUserReports(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
        return reportRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    public java.util.Map<String, Object> getStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total",    reportRepository.count());
        stats.put("pending",  reportRepository.countByStatus(ReportStatus.PENDING));
        stats.put("approved", reportRepository.countByStatus(ReportStatus.APPROVED));
        stats.put("rejected", reportRepository.countByStatus(ReportStatus.REJECTED));
        return stats;
    }

    public Report updateStatus(Long id, ReportStatus status, String adminNote) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bildirim bulunamadı"));
        report.setStatus(status);
        report.setAdminNote(adminNote);
        report.setReviewedAt(LocalDateTime.now());
        return reportRepository.save(report);
    }

    public void deleteReport(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bildirim bulunamadı"));
        if (report.getPhotoPath() != null) {
            try {
                Path photoPath = Paths.get(uploadDir).resolve(report.getPhotoPath());
                Files.deleteIfExists(photoPath);
            } catch (IOException ignored) {}
        }
        reportRepository.deleteById(id);
    }
}
