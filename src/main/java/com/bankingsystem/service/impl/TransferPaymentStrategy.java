package com.bankingsystem.service.impl;

import com.bankingsystem.dto.BillPaymentRequestDto;
import com.bankingsystem.dto.TransferRequestDto;
import com.bankingsystem.exception.BusinessValidationException;
import com.bankingsystem.exception.InsufficientBalanceException;
import com.bankingsystem.exception.ResourceNotFoundException;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.Receipt;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.repository.AccountRepository;
import com.bankingsystem.repository.ReceiptRepository;
import com.bankingsystem.repository.TransactionRepository;
import com.bankingsystem.service.PaymentStrategy;
import com.bankingsystem.util.ReceiptReferenceGenerator;
import com.bankingsystem.util.TransactionFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class TransferPaymentStrategy implements PaymentStrategy {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final ReceiptRepository receiptRepository;
    private final TransactionFactory transactionFactory;
    private final ReceiptReferenceGenerator receiptReferenceGenerator;

    public TransferPaymentStrategy(AccountRepository accountRepository,
                                   TransactionRepository transactionRepository,
                                   ReceiptRepository receiptRepository,
                                   TransactionFactory transactionFactory,
                                   ReceiptReferenceGenerator receiptReferenceGenerator) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.receiptRepository = receiptRepository;
        this.transactionFactory = transactionFactory;
        this.receiptReferenceGenerator = receiptReferenceGenerator;
    }

    @Override
    public String strategyType() {
        return "TRANSFER";
    }

    // Strategy Pattern: transfer business rules isolated from bill-payment rules.
    @Override
    @Transactional
    public Receipt processTransfer(String customerEmail, TransferRequestDto requestDto) {
        String transferMode = requestDto.getTransferMode() == null
            ? ""
            : requestDto.getTransferMode().trim().toUpperCase();
        if (!transferMode.equals("SELF") && !transferMode.equals("OTHER")) {
            throw new BusinessValidationException("Invalid transfer mode. Choose SELF or OTHER");
        }

        Account fromAccount = accountRepository.findByAccountNumber(requestDto.getFromAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Source account not found"));
        Account toAccount = accountRepository.findByAccountNumber(requestDto.getToAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found"));

        if (!fromAccount.getCustomer().getEmail().equalsIgnoreCase(customerEmail)) {
            throw new BusinessValidationException("You cannot transfer from another user's account");
        }

        if (fromAccount.getAccountNumber().equals(toAccount.getAccountNumber())) {
            throw new BusinessValidationException("Source and destination accounts cannot be same");
        }

        if (transferMode.equals("SELF")
                && !toAccount.getCustomer().getEmail().equalsIgnoreCase(customerEmail)) {
            throw new BusinessValidationException("For self transfer, destination must be one of your accounts");
        }

        if (fromAccount.getBalance().compareTo(requestDto.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for transfer");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(requestDto.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(requestDto.getAmount()));
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction transaction = transactionFactory.createTransfer(
                fromAccount,
                toAccount,
                requestDto.getAmount(),
                requestDto.getDescription()
        );
        Transaction saved = transactionRepository.save(transaction);

        Receipt receipt = Receipt.builder()
                .referenceNumber(receiptReferenceGenerator.generate())
                .sourceType("TRANSFER")
                .sourceId(saved.getId())
                .summary("Transfer of " + saved.getAmount() + " from "
                        + fromAccount.getAccountNumber() + " to " + toAccount.getAccountNumber())
                .generatedAt(LocalDateTime.now())
                .build();
        return receiptRepository.save(receipt);
    }

    @Override
    public Receipt processBillPayment(String customerEmail, BillPaymentRequestDto requestDto) {
        throw new UnsupportedOperationException("Transfer strategy does not support bill payment");
    }
}
