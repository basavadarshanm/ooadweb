package com.bankingsystem.controller;

import com.bankingsystem.dto.AccountCreateDto;
import com.bankingsystem.dto.BillPaymentRequestDto;
import com.bankingsystem.dto.TransferRequestDto;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.Receipt;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.service.BankingService;
import com.bankingsystem.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class CustomerController {

    private final CustomerService customerService;
    private final BankingService bankingService;

    public CustomerController(CustomerService customerService, BankingService bankingService) {
        this.customerService = customerService;
        this.bankingService = bankingService;
    }

    @GetMapping("/customer/dashboard")
    public String customerDashboard(Authentication authentication, Model model) {
        String email = authentication.getName();
        List<Account> accounts = customerService.getCustomerAccounts(email);
        model.addAttribute("accounts", accounts);
        model.addAttribute("customer", customerService.getCustomerByEmail(email));
        return "customer-dashboard";
    }

    @GetMapping("/customer/accounts/create")
    public String createAccountPage(Model model) {
        model.addAttribute("accountCreateDto", new AccountCreateDto());
        return "create-account";
    }

    @PostMapping("/customer/accounts/create")
    public String createAccount(Authentication authentication,
                                @Valid @ModelAttribute("accountCreateDto") AccountCreateDto accountCreateDto,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            return "create-account";
        }
        customerService.createAccount(authentication.getName(), accountCreateDto);
        model.addAttribute("successMessage", "Account created successfully");
        return "create-account";
    }

    @GetMapping("/customer/transfer")
    public String transferPage(Authentication authentication, Model model) {
        model.addAttribute("transferRequest", new TransferRequestDto());
        model.addAttribute("accounts", customerService.getCustomerAccounts(authentication.getName()));
        return "transfer-money";
    }

    @PostMapping("/customer/transfer")
    public String transfer(Authentication authentication,
                           @Valid @ModelAttribute("transferRequest") TransferRequestDto transferRequest,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("accounts", customerService.getCustomerAccounts(authentication.getName()));
            return "transfer-money";
        }

        Receipt receipt = bankingService.transferMoney(authentication.getName(), transferRequest);
        model.addAttribute("successMessage", "Transfer successful. Receipt: " + receipt.getReferenceNumber());
        model.addAttribute("accounts", customerService.getCustomerAccounts(authentication.getName()));
        return "transfer-money";
    }

    @GetMapping("/customer/bill-payment")
    public String billPaymentPage(Authentication authentication, Model model) {
        model.addAttribute("billPaymentRequest", new BillPaymentRequestDto());
        model.addAttribute("accounts", customerService.getCustomerAccounts(authentication.getName()));
        return "bill-payment";
    }

    @PostMapping("/customer/bill-payment")
    public String billPayment(Authentication authentication,
                              @Valid @ModelAttribute("billPaymentRequest") BillPaymentRequestDto billPaymentRequest,
                              BindingResult bindingResult,
                              Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("accounts", customerService.getCustomerAccounts(authentication.getName()));
            return "bill-payment";
        }

        Receipt receipt = bankingService.payBill(authentication.getName(), billPaymentRequest);
        model.addAttribute("successMessage", "Bill paid successfully. Receipt: " + receipt.getReferenceNumber());
        model.addAttribute("accounts", customerService.getCustomerAccounts(authentication.getName()));
        return "bill-payment";
    }

    @GetMapping("/customer/balance")
    public String checkBalance(Authentication authentication,
                               @RequestParam(value = "accountNumber", required = false) String accountNumber,
                               Model model) {
        List<Account> accounts = customerService.getCustomerAccounts(authentication.getName());
        model.addAttribute("accounts", accounts);
        if (accountNumber != null && !accountNumber.isBlank()) {
            BigDecimal balance = bankingService.checkBalance(authentication.getName(), accountNumber);
            model.addAttribute("balance", balance);
            model.addAttribute("selectedAccount", accountNumber);
        }
        return "check-balance";
    }

    @GetMapping("/customer/transactions")
    public String transactionHistory(Authentication authentication,
                                     @RequestParam(value = "accountNumber", required = false) String accountNumber,
                                     Model model) {
        List<Account> accounts = customerService.getCustomerAccounts(authentication.getName());
        model.addAttribute("accounts", accounts);
        if (accountNumber != null && !accountNumber.isBlank()) {
            List<Transaction> transactions = bankingService.getTransactions(authentication.getName(), accountNumber);
            model.addAttribute("transactions", transactions);
            model.addAttribute("selectedAccount", accountNumber);
        }
        return "transactions";
    }
}
