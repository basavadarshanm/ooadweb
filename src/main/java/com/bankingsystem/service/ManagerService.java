package com.bankingsystem.service;

import com.bankingsystem.dto.UserUpdateDto;
import com.bankingsystem.model.Customer;

import java.util.List;

public interface ManagerService {
    List<Customer> getAllUsers();

    Customer getUserById(Long userId);

    Customer updateUser(Long userId, UserUpdateDto userUpdateDto);

    void deleteUser(Long userId);
}
