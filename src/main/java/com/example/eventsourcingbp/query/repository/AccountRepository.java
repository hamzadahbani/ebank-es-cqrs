package com.example.eventsourcingbp.query.repository;

import com.example.eventsourcingbp.query.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account,String> {
}
