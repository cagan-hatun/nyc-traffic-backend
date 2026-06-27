package com.trafficanalysis.backend.repository;

import com.trafficanalysis.backend.model.Report;
import com.trafficanalysis.backend.model.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByStatusOrderByCreatedAtDesc(ReportStatus status);
    List<Report> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Report> findAllByOrderByCreatedAtDesc();
    long countByStatus(com.trafficanalysis.backend.model.ReportStatus status);
}
