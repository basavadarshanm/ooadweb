package com.bankingsystem;

import com.bankingsystem.model.Transaction;
import com.bankingsystem.util.TransactionFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

class TransactionFactoryTest {

    @Test
    void shouldCreateBillPaymentTransaction() {
        TransactionFactory factory = new TransactionFactory();
        Transaction tx = factory.createBillPayment(null, new BigDecimal("100"), "Utility bill");
        Assertions.assertEquals("BILL_PAYMENT", tx.getTransactionType());
        Assertions.assertEquals(new BigDecimal("100"), tx.getAmount());
    }
}
