package com.docutrack.docutrack.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private DocumentRequest request;

    @Column(nullable = false)
    private String referenceNumber;

    @Column(nullable = false)
    private String receiptFilename; // file saved in the uploads folder

    @Column(precision = 10, scale = 2)
    private BigDecimal amount;

    private LocalDateTime submittedAt;

    @PrePersist
    void onCreate() {
        submittedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public DocumentRequest getRequest() { return request; }
    public void setRequest(DocumentRequest request) { this.request = request; }
    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }
    public String getReceiptFilename() { return receiptFilename; }
    public void setReceiptFilename(String receiptFilename) { this.receiptFilename = receiptFilename; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
}