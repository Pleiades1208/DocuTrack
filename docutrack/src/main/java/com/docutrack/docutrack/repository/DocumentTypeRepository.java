package com.docutrack.docutrack.repository;

import com.docutrack.docutrack.model.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentTypeRepository extends JpaRepository<DocumentType, Long> {
}
