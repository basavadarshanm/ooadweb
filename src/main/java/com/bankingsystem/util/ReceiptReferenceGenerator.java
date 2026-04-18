package com.bankingsystem.util;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ReceiptReferenceGenerator {

    public String generate() {
        return "RCP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
