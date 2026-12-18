package com.docutrack.docutrack.repository;

import com.docutrack.docutrack.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findTop100ByOrderByCreatedAtDesc();
    List<ActivityLog> findByRequestIdOrderByCreatedAtDesc(Long requestId);
}