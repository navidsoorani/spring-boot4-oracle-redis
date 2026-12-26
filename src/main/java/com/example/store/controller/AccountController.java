package com.example.store.controller;

import com.example.store.service.AccountService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @PostMapping("/{accountId}/debit")
    public Map<String, String> debit(
            @PathVariable Long accountId,
            @RequestParam BigDecimal amount) {

        String result = service.debit(
                accountId,
                amount
        );

        return Map.of(
                "status", "SUCCESS",
                "message", result
        );
    }
}
