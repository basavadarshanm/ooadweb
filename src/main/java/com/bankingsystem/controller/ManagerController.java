package com.bankingsystem.controller;

import com.bankingsystem.dto.UserUpdateDto;
import com.bankingsystem.service.BankingService;
import com.bankingsystem.service.ManagerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ManagerController {

    private final ManagerService managerService;
    private final BankingService bankingService;

    public ManagerController(ManagerService managerService, BankingService bankingService) {
        this.managerService = managerService;
        this.bankingService = bankingService;
    }

    @GetMapping("/manager/dashboard")
    public String managerDashboard(Model model) {
        model.addAttribute("users", managerService.getAllUsers());
        model.addAttribute("transactions", bankingService.getAllTransactions());
        return "manager-dashboard";
    }

    @GetMapping("/manager/users")
    public String usersPage(Model model) {
        model.addAttribute("users", managerService.getAllUsers());
        return "manage-users";
    }

    @GetMapping("/manager/users/edit/{id}")
    public String editUserPage(@PathVariable Long id, Model model) {
        var user = managerService.getUserById(id);
        UserUpdateDto dto = new UserUpdateDto();
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        model.addAttribute("userId", id);
        model.addAttribute("userUpdateDto", dto);
        return "edit-user";
    }

    @PostMapping("/manager/users/edit/{id}")
    public String editUser(@PathVariable Long id,
                           @Valid @ModelAttribute("userUpdateDto") UserUpdateDto userUpdateDto,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("userId", id);
            return "edit-user";
        }

        managerService.updateUser(id, userUpdateDto);
        return "redirect:/manager/users";
    }

    @PostMapping("/manager/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        managerService.deleteUser(id);
        return "redirect:/manager/users";
    }
}
