package com.bankingsystem.util;

import com.bankingsystem.model.Account;
import com.bankingsystem.model.AccountType;
import com.bankingsystem.model.Customer;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AccountFactory {

    private final AccountNumberGenerator accountNumberGenerator;

    public AccountFactory(AccountNumberGenerator accountNumberGenerator) {
        this.accountNumberGenerator = accountNumberGenerator;
    }

    // Factory Pattern: central creation for account objects.
    public Account createAccount(AccountType accountType, BigDecimal initialDeposit, Customer customer) {
        Account account = new Account();
        account.setAccountNumber(accountNumberGenerator.generate());
        account.setAccountType(accountType.name());
        account.setBalance(initialDeposit);
        account.setCustomer(customer);
        return account;
    }
}
