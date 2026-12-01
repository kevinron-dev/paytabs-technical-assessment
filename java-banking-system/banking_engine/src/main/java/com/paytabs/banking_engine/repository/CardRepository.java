package com.paytabs.banking_engine.repository;

import com.paytabs.banking_engine.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, String> {
}