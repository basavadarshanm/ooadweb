package com.bankingsystem.service.impl;

import com.bankingsystem.dto.BillPaymentRequestDto;
import com.bankingsystem.dto.TransferRequestDto;
import com.bankingsystem.exception.BusinessValidationException;
import com.bankingsystem.exception.InsufficientBalanceException;
import com.bankingsystem.exception.ResourceNotFoundException;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.BillPayment;
import com.bankingsystem.model.Receipt;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.repository.AccountRepository;
import com.bankingsystem.repository.BillPaymentRepository;
import com.bankingsystem.repository.ReceiptRepository;
import com.bankingsystem.repository.TransactionRepository;
import com.bankingsystem.service.PaymentStrategy;
import com.bankingsystem.util.ReceiptReferenceGenerator;
import com.bankingsystem.util.TransactionFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class BillPaymentStrategy implements PaymentStrategy {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final BillPaymentRepository billPaymentRepository;
    private final ReceiptRepository receiptRepository;
    private final TransactionFactory transactionFactory;
    private final ReceiptReferenceGenerator receiptReferenceGenerator;

    public BillPaymentStrategy(AccountRepository accountRepository,
                               TransactionRepository transactionRepository,
                               BillPaymentRepository billPaymentRepository,
                               ReceiptRepository receiptRepository,
                               TransactionFactory transactionFactory,
                               ReceiptReferenceGenerator receiptReferenceGenerator) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.billPaymentRepository = billPaymentRepository;
        this.receiptRepository = receiptRepository;
        this.transactionFactory = transactionFactory;
        this.receiptReferenceGenerator = receiptReferenceGenerator;
    }

    @Override
    public String strategyType() {
        return "BILL";
    }

    @Override
    public Receipt processTransfer(String customerEmail, TransferRequestDto requestDto) {
        throw new UnsupportedOperationException("Bill strategy does not support transfer");
    }

    // Strategy Pattern: bill payment has separate behavior from transfer.
    @Override
    @Transactional
    public Receipt processBillPayment(String customerEmail, BillPaymentRequestDto requestDto) {
        Account account = accountRepository.findByAccountNumber(requestDto.getAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (!account.getCustomer().getEmail().equalsIgnoreCase(customerEmail)) {
            throw new BusinessValidationException("You cannot pay bills from another user's account");
        }

        if (account.getBalance().compareTo(requestDto.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for bill payment");
        }

        account.setBalance(account.getBalance().subtract(requestDto.getAmount()));
        accountRepository.save(account);

        Transaction transaction = transactionFactory.createBillPayment(
                account,
                requestDto.getAmount(),
                "Bill payment to " + requestDto.getBillerName()
        );
        Transaction savedTransaction = transactionRepository.save(transaction);

        Receipt receipt = Receipt.builder()
                .referenceNumber(receiptReferenceGenerator.generate())
                .sourceType("BILL_PAYMENT")
                .sourceId(savedTransaction.getId())
                .summary("Bill payment of " + requestDto.getAmount() + " to " + requestDto.getBillerName())
                .generatedAt(LocalDateTime.now())
                .build();
        Receipt savedReceipt = receiptRepository.save(receipt);

        BillPayment billPayment = new BillPayment();
        billPayment.setAccount(account);
        billPayment.setAmount(requestDto.getAmount());
        billPayment.setBillerName(requestDto.getBillerName());
        billPayment.setBillerAccountNumber(requestDto.getBillerAccountNumber());
        billPayment.setPaidAt(LocalDateTime.now());
        billPayment.setReceipt(savedReceipt);
        billPaymentRepository.save(billPayment);

        return savedReceipt;
    }
}
