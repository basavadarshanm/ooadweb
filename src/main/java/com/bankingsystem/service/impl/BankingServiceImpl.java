package com.bankingsystem.service.impl;

import com.bankingsystem.dto.BillPaymentRequestDto;
import com.bankingsystem.dto.TransferRequestDto;
import com.bankingsystem.exception.BusinessValidationException;
import com.bankingsystem.exception.ResourceNotFoundException;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.Receipt;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.repository.AccountRepository;
import com.bankingsystem.repository.TransactionRepository;
import com.bankingsystem.service.BankingService;
import com.bankingsystem.service.PaymentStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BankingServiceImpl implements BankingService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final Map<String, PaymentStrategy> strategyMap;

    public BankingServiceImpl(AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              List<PaymentStrategy> paymentStrategies) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.strategyMap = paymentStrategies.stream()
                .collect(Collectors.toMap(PaymentStrategy::strategyType, strategy -> strategy));
    }

    @Override
    public BigDecimal checkBalance(String customerEmail, String accountNumber) {
        Account account = findCustomerAccount(customerEmail, accountNumber);
        return account.getBalance();
    }

    @Override
    public Receipt transferMoney(String customerEmail, TransferRequestDto requestDto) {
        return strategyMap.get("TRANSFER").processTransfer(customerEmail, requestDto);
    }

    @Override
    public Receipt payBill(String customerEmail, BillPaymentRequestDto requestDto) {
        return strategyMap.get("BILL").processBillPayment(customerEmail, requestDto);
    }

    @Override
    public List<Transaction> getTransactions(String customerEmail, String accountNumber) {
        Account account = findCustomerAccount(customerEmail, accountNumber);
        return transactionRepository.findByFromAccountIdOrToAccountIdOrderByCreatedAtDesc(account.getId(), account.getId());
    }

    @Override
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    private Account findCustomerAccount(String customerEmail, String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (!account.getCustomer().getEmail().equalsIgnoreCase(customerEmail)) {
            throw new BusinessValidationException("You do not have access to this account");
        }
        return account;
    }
}
