
package com.paytabs.banking_engine.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction_logs")
public class TransactionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // Contains the HMAC card identifier, never the full PAN.
    private String cardNumber;

    // Only the last four digits are visible.
    private String maskedCardNumber;

    private BigDecimal amount;
    private String type;
    private String status;
    private String message;
    private LocalDateTime timestamp;

    public TransactionLog() {}

    public TransactionLog(
            String cardNumber,
            BigDecimal amount,
            String type,
            String status,
            String message) {

        this.cardNumber = cardNumber;
        this.amount = amount;
        this.type = type;
        this.status = status;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }

    public void setMaskedCardNumber(String maskedCardNumber) {
        this.maskedCardNumber = maskedCardNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
