package com.paytabs.banking_engine.repository;

import com.paytabs.banking_engine.model.TransactionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionLogRepository
        extends JpaRepository<TransactionLog, String> {

    List<TransactionLog> findByCardNumber(String cardNumber);
}
