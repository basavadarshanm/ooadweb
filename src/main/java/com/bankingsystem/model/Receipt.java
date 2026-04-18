package com.bankingsystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "receipts")
public class Receipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String referenceNumber;

    @Column(nullable = false)
    private String sourceType;

    @Column(nullable = false)
    private Long sourceId;

    @Column(nullable = false)
    private String summary;

    @Column(nullable = false)
    private LocalDateTime generatedAt;

    public static ReceiptBuilder builder() {
        return new ReceiptBuilder();
    }

    public static class ReceiptBuilder {
        private final Receipt receipt = new Receipt();

        public ReceiptBuilder referenceNumber(String referenceNumber) {
            receipt.setReferenceNumber(referenceNumber);
            return this;
        }

        public ReceiptBuilder sourceType(String sourceType) {
            receipt.setSourceType(sourceType);
            return this;
        }

        public ReceiptBuilder sourceId(Long sourceId) {
            receipt.setSourceId(sourceId);
            return this;
        }

        public ReceiptBuilder summary(String summary) {
            receipt.setSummary(summary);
            return this;
        }

        public ReceiptBuilder generatedAt(LocalDateTime generatedAt) {
            receipt.setGeneratedAt(generatedAt);
            return this;
        }

        public Receipt build() {
            return receipt;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public Long getSourceId() {
        return sourceId;
    }

    public void setSourceId(Long sourceId) {
        this.sourceId = sourceId;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}
