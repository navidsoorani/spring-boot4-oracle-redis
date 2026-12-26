package com.example.store.service;

import com.example.store.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class AccountService {

    private final RedisLockService lockService;
    private final AccountRepository repository;

    @Value("${app.lock.ttl-ms}")
    private long lockTtl;

    public AccountService(
            RedisLockService lockService,
            AccountRepository repository) {

        this.lockService = lockService;
        this.repository = repository;
    }

    public String debit(
            Long accountId,
            BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Amount must be positive"
            );
        }

        var lock = lockService.acquire(
                accountId,
                lockTtl
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Account is locked"
                )
        );

        try {

            Long token = lock.fencingToken();

            System.out.println(
                    "Fencing token: " + token
            );

            int updated = repository.debit(
                    accountId,
                    amount,
                    token
            );

            if (updated == 0) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stale token or transaction rejected"
                );
            }

            return "Transaction successful. Token: " + token;

        } finally {

            boolean released =
                    lockService.release(lock);

            System.out.println(
                    "Lock released: " + released
            );
        }
    }
}
