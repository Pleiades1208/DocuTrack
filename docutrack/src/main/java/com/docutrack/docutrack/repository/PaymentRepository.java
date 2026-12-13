package com.docutrack.docutrack.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docutrack.docutrack.model.DocumentRequest;
import com.docutrack.docutrack.model.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findTopByRequestOrderBySubmittedAtDesc(DocumentRequest request);
    Optional<Payment> findByReceiptFilename(String receiptFilename);
    List<Payment> findByRequestOrderBySubmittedAtDesc(DocumentRequest request);
}