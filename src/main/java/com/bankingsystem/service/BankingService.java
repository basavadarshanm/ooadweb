package com.bankingsystem.service;

import com.bankingsystem.dto.BillPaymentRequestDto;
import com.bankingsystem.dto.TransferRequestDto;
import com.bankingsystem.model.Receipt;
import com.bankingsystem.model.Transaction;

import java.math.BigDecimal;
import java.util.List;

public interface BankingService {
    BigDecimal checkBalance(String customerEmail, String accountNumber);

    Receipt transferMoney(String customerEmail, TransferRequestDto requestDto);

    Receipt payBill(String customerEmail, BillPaymentRequestDto requestDto);

    List<Transaction> getTransactions(String customerEmail, String accountNumber);

    List<Transaction> getAllTransactions();
}
