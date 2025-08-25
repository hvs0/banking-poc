package com.banking.poc.system2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.banking.poc.system2.model.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUsername(String username);
    List<Transaction> findByCardNumber(String cardNumber);
}
