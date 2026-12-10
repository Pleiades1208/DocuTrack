package com.docutrack.docutrack.repository;

import com.docutrack.docutrack.model.DocumentRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRequestRepository extends JpaRepository<DocumentRequest, Long> {
}