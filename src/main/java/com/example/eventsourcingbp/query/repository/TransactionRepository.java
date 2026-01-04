package com.example.eventsourcingbp.query.repository;

import com.example.eventsourcingbp.query.entities.AccountTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<AccountTransaction,Long> {
    AccountTransaction findTop1ByAccountIdOrderByTimestampDesc(String accountId);
}