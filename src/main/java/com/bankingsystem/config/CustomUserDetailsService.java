package com.bankingsystem.config;

import com.bankingsystem.model.Customer;
import com.bankingsystem.model.Manager;
import com.bankingsystem.repository.CustomerRepository;
import com.bankingsystem.repository.ManagerRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;
    private final ManagerRepository managerRepository;

    public CustomUserDetailsService(CustomerRepository customerRepository, ManagerRepository managerRepository) {
        this.customerRepository = customerRepository;
        this.managerRepository = managerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByEmail(email).orElse(null);
        if (customer != null) {
            return new CustomUserDetails(customer.getId(), customer.getEmail(), customer.getPassword(), "ROLE_CUSTOMER");
        }

        Manager manager = managerRepository.findByEmail(email).orElse(null);
        if (manager != null) {
            return new CustomUserDetails(manager.getId(), manager.getEmail(), manager.getPassword(), "ROLE_MANAGER");
        }

        throw new UsernameNotFoundException("Invalid email or password");
    }
}
