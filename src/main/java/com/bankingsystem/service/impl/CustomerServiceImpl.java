package com.bankingsystem.service.impl;

import com.bankingsystem.dto.AccountCreateDto;
import com.bankingsystem.dto.RegistrationRequestDto;
import com.bankingsystem.exception.BusinessValidationException;
import com.bankingsystem.exception.ResourceNotFoundException;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.AccountType;
import com.bankingsystem.model.Customer;
import com.bankingsystem.repository.AccountRepository;
import com.bankingsystem.repository.CustomerRepository;
import com.bankingsystem.service.CustomerService;
import com.bankingsystem.util.AccountFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final AccountFactory accountFactory;
    private final PasswordEncoder passwordEncoder;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               AccountRepository accountRepository,
                               AccountFactory accountFactory,
                               PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.accountFactory = accountFactory;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Customer registerCustomer(RegistrationRequestDto requestDto) {
        if (customerRepository.existsByEmail(requestDto.getEmail())) {
            throw new BusinessValidationException("Email already exists");
        }

        Customer customer = new Customer();
        customer.setFullName(requestDto.getFullName());
        customer.setEmail(requestDto.getEmail());
        customer.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        customer.setPhoneNumber(requestDto.getPhoneNumber());
        return customerRepository.save(customer);
    }

    @Override
    public Customer getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    @Override
    public Account createAccount(String customerEmail, AccountCreateDto accountCreateDto) {
        Customer customer = getCustomerByEmail(customerEmail);
        long accountCount = accountRepository.findByCustomerId(customer.getId()).size();
        if (accountCount >= 5) {
            throw new BusinessValidationException("You can create a maximum of 5 accounts");
        }

        AccountType accountType;
        try {
            accountType = AccountType.valueOf(accountCreateDto.getAccountType().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessValidationException("Invalid account type. Use SAVINGS or CURRENT");
        }

        Account account = accountFactory.createAccount(accountType, accountCreateDto.getInitialDeposit(), customer);
        return accountRepository.save(account);
    }

    @Override
    public List<Account> getCustomerAccounts(String customerEmail) {
        Customer customer = getCustomerByEmail(customerEmail);
        return accountRepository.findByCustomerId(customer.getId());
    }
}
