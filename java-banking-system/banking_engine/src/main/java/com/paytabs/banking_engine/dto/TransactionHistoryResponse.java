
package com.paytabs.banking_engine.dto;

import com.paytabs.banking_engine.model.TransactionLog;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionHistoryResponse(
    String id,
    String maskedCardNumber,
    BigDecimal amount,
    String type,
    String status,
    String message,
    LocalDateTime timestamp
) {
    public static TransactionHistoryResponse from(
            TransactionLog log,
            String maskedCardNumber) {

        return new TransactionHistoryResponse(
            log.getId(),
            maskedCardNumber,
            log.getAmount(),
            log.getType(),
            log.getStatus(),
            log.getMessage(),
            log.getTimestamp()
        );
    }
}
