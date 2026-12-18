package com.docutrack.docutrack.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docutrack.docutrack.model.DocumentType;

public interface DocumentTypeRepository extends JpaRepository<DocumentType, Long> {
    Optional<DocumentType> findByNameIgnoreCase(String name);
}