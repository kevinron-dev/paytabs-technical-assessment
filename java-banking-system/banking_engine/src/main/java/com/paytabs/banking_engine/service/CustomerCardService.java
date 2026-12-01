package com.paytabs.banking_engine.service;

import java.util.Map;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class CustomerCardService {

    private static final Map<String, String> CUSTOMER_CARDS =
        Map.of(
            "customer1", "4123456789012345",
            "customer2", "4567890123456789"
        );

    public String getCardNumber(String username) {
        String cardNumber = CUSTOMER_CARDS.get(username);

        if (cardNumber == null) {
            throw new AccessDeniedException(
                "No card linked to this customer"
            );
        }

        return cardNumber;
    }

    public boolean ownsCard(
            String username,
            String cardNumber) {

        return cardNumber != null &&
            cardNumber.equals(CUSTOMER_CARDS.get(username));
    }
}
