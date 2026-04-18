package com.bankingsystem.service;

import com.bankingsystem.dto.BillPaymentRequestDto;
import com.bankingsystem.dto.TransferRequestDto;
import com.bankingsystem.model.Receipt;

public interface PaymentStrategy {
    String strategyType();

    Receipt processTransfer(String customerEmail, TransferRequestDto requestDto);

    Receipt processBillPayment(String customerEmail, BillPaymentRequestDto requestDto);
}
