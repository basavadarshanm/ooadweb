package com.bankingsystem.service.impl;

import com.bankingsystem.dto.UserUpdateDto;
import com.bankingsystem.exception.ResourceNotFoundException;
import com.bankingsystem.model.Customer;
import com.bankingsystem.repository.CustomerRepository;
import com.bankingsystem.service.ManagerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ManagerServiceImpl implements ManagerService {

    private final CustomerRepository customerRepository;

    public ManagerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public List<Customer> getAllUsers() {
        return customerRepository.findAll();
    }

    @Override
    public Customer getUserById(Long userId) {
        return customerRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    public Customer updateUser(Long userId, UserUpdateDto userUpdateDto) {
        Customer customer = getUserById(userId);
        customer.setFullName(userUpdateDto.getFullName());
        customer.setEmail(userUpdateDto.getEmail());
        customer.setPhoneNumber(userUpdateDto.getPhoneNumber());
        return customerRepository.save(customer);
    }

    @Override
    public void deleteUser(Long userId) {
        Customer customer = getUserById(userId);
        customerRepository.delete(customer);
    }
}
