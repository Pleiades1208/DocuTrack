package com.docutrack.docutrack.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.docutrack.docutrack.model.DocumentRequest;
import com.docutrack.docutrack.model.DocumentType;
import com.docutrack.docutrack.model.RequestStatus;
import com.docutrack.docutrack.model.User;

public interface DocumentRequestRepository extends JpaRepository<DocumentRequest, Long> {
    List<DocumentRequest> findByUserOrderByCreatedAtDesc(User user);
    List<DocumentRequest> findAllByOrderByCreatedAtDesc();
    List<DocumentRequest> findByStatusOrderByCreatedAtDesc(RequestStatus status);
    long countByStatus(RequestStatus status);
    boolean existsByDocumentType(DocumentType documentType);

    @Query("select d.name as name, count(r) as requests, sum(r.copies) as copies " +
           "from DocumentRequest r join r.documentType d " +
           "group by d.id, d.name order by count(r) desc")
    List<DocumentCount> findDocumentCounts();
}