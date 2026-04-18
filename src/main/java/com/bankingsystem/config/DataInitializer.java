package com.bankingsystem.config;

import com.bankingsystem.model.Account;
import com.bankingsystem.model.Customer;
import com.bankingsystem.model.Manager;
import com.bankingsystem.repository.AccountRepository;
import com.bankingsystem.repository.CustomerRepository;
import com.bankingsystem.repository.ManagerRepository;
import com.bankingsystem.util.AccountFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final ManagerRepository managerRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountFactory accountFactory;

    public DataInitializer(CustomerRepository customerRepository,
                           ManagerRepository managerRepository,
                           AccountRepository accountRepository,
                           PasswordEncoder passwordEncoder,
                           AccountFactory accountFactory) {
        this.customerRepository = customerRepository;
        this.managerRepository = managerRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountFactory = accountFactory;
    }

    @Override
    public void run(String... args) {
        if (managerRepository.findByEmail("manager@bank.com").isEmpty()) {
            Manager manager = new Manager();
            manager.setFullName("System Manager");
            manager.setEmail("manager@bank.com");
            manager.setPassword(passwordEncoder.encode("manager123"));
            managerRepository.save(manager);
        }

        if (customerRepository.findByEmail("customer@bank.com").isEmpty()) {
            Customer customer = new Customer();
            customer.setFullName("Demo Customer");
            customer.setEmail("customer@bank.com");
            customer.setPhoneNumber("9999999999");
            customer.setPassword(passwordEncoder.encode("customer123"));
            Customer saved = customerRepository.save(customer);

            Account a1 = accountFactory.createAccount(com.bankingsystem.model.AccountType.SAVINGS, new BigDecimal("5000"), saved);
            Account a2 = accountFactory.createAccount(com.bankingsystem.model.AccountType.CURRENT, new BigDecimal("2500"), saved);
            accountRepository.save(a1);
            accountRepository.save(a2);
        }
    }
}
