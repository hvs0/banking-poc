package com.banking.poc.system2.repository;

import com.banking.poc.system2.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    // Spring Data JPA will implement this automatically
    Optional<Card> findByCardNumber(String cardNumber);
}
