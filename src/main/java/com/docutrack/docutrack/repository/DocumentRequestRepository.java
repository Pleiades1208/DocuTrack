package com.docutrack.docutrack.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docutrack.docutrack.model.DocumentRequest;
import com.docutrack.docutrack.model.RequestStatus;
import com.docutrack.docutrack.model.User;

public interface DocumentRequestRepository extends JpaRepository<DocumentRequest, Long> {
    List<DocumentRequest> findByUserOrderByCreatedAtDesc(User user);
    List<DocumentRequest> findAllByOrderByCreatedAtDesc();
    List<DocumentRequest> findByStatusOrderByCreatedAtDesc(RequestStatus status);
    long countByStatus(RequestStatus status);
}