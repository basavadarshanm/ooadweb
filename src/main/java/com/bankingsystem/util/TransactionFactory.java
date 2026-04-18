package com.bankingsystem.util;

import com.bankingsystem.model.Account;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.model.TransactionStatus;
import com.bankingsystem.model.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class TransactionFactory {

    // Factory Pattern + Builder Pattern: encapsulates construction logic.
    public Transaction createTransfer(Account from, Account to, BigDecimal amount, String description) {
        return Transaction.builder()
                .fromAccount(from)
                .toAccount(to)
                .amount(amount)
                .transactionType(TransactionType.TRANSFER.name())
                .status(TransactionStatus.SUCCESS.name())
                .createdAt(LocalDateTime.now())
                .description(description)
                .build();
    }

    public Transaction createBillPayment(Account from, BigDecimal amount, String description) {
        return Transaction.builder()
                .fromAccount(from)
                .toAccount(null)
                .amount(amount)
                .transactionType(TransactionType.BILL_PAYMENT.name())
                .status(TransactionStatus.SUCCESS.name())
                .createdAt(LocalDateTime.now())
                .description(description)
                .build();
    }
}
