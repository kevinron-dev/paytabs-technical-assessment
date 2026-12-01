package com.paytabs.banking_engine.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "cards")
public class Card {

    @Id
    @Column(name = "card_id", length = 64)
    private String cardId;

    @Column(name = "last_four", length = 4, nullable = false)
    private String lastFour;

    private String cardHolder;

    @Column(nullable = false)
    private String pinHash;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false)
    private String status;

    public Card() {
    }

    public Card(
            String cardId,
            String lastFour,
            String cardHolder,
            String pinHash,
            BigDecimal balance,
            String status) {

        this.cardId = cardId;
        this.lastFour = lastFour;
        this.cardHolder = cardHolder;
        this.pinHash = pinHash;
        this.balance = balance;
        this.status = status;
    }

    public String getCardId() {
        return cardId;
    }

    public String getLastFour() {
        return lastFour;
    }

    public String getMaskedCardNumber() {
        return "**** **** **** " + lastFour;
    }

    public String getCardHolder() {
        return cardHolder;
    }

    public String getPinHash() {
        return pinHash;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
