package com.paytabs.banking_engine.service;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CardSecurityService {

    private final SecretKeySpec secretKey;

    public CardSecurityService(
            @Value("${banking.card.hmac-key}") String key) {

        if (key == null || key.length() < 32) {
            throw new IllegalArgumentException(
                "Card HMAC key must contain at least 32 characters"
            );
        }

        this.secretKey = new SecretKeySpec(
            key.getBytes(StandardCharsets.UTF_8),
            "HmacSHA256"
        );
    }

    public String generateCardId(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank()) {
            throw new IllegalArgumentException(
                "Card number is required"
            );
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKey);

            byte[] hash = mac.doFinal(
                cardNumber.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                "Card identifier generation failed", e
            );
        }
    }

    public String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }

        return "**** **** **** " +
            cardNumber.substring(cardNumber.length() - 4);
    }
}
