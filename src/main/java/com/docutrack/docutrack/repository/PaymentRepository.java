package com.docutrack.docutrack.repository;

import com.docutrack.docutrack.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}