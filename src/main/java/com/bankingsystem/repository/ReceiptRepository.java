package com.bankingsystem.repository;

import com.bankingsystem.model.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    Optional<Receipt> findByReferenceNumber(String referenceNumber);
}
