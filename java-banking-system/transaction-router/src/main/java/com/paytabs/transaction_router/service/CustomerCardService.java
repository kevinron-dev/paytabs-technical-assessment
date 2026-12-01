package com.paytabs.transaction_router.service;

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

    public void validateOwnership(
            String username,
            String cardNumber) {

        String ownedCard = CUSTOMER_CARDS.get(username);

        if (ownedCard == null ||
                !ownedCard.equals(cardNumber)) {

            throw new AccessDeniedException(
                "You cannot transact with this card"
            );
        }
    }
}
