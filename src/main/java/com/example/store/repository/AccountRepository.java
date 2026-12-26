package com.example.store.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public class AccountRepository {

    private final JdbcTemplate jdbc;

    public AccountRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int debit(
            Long accountId,
            BigDecimal amount,
            Long fencingToken) {

        String sql = """
            UPDATE ACCOUNTS
            SET BALANCE = BALANCE - ?,
                LAST_FENCING_TOKEN = ?
            WHERE ACCOUNT_ID = ?
              AND LAST_FENCING_TOKEN < ?
              AND BALANCE >= ?
            """;

        return jdbc.update(
                sql,
                amount,
                fencingToken,
                accountId,
                fencingToken,
                amount
        );
    }
}
