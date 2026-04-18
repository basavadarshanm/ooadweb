package com.bankingsystem.service;

import com.bankingsystem.dto.AccountCreateDto;
import com.bankingsystem.dto.RegistrationRequestDto;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.Customer;

import java.util.List;

public interface CustomerService {
    Customer registerCustomer(RegistrationRequestDto requestDto);

    Customer getCustomerByEmail(String email);

    Account createAccount(String customerEmail, AccountCreateDto accountCreateDto);

    List<Account> getCustomerAccounts(String customerEmail);
}
