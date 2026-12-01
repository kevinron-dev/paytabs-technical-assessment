
package com.paytabs.banking_engine.service;

import com.paytabs.banking_engine.dto.*;
import com.paytabs.banking_engine.model.Card;
import com.paytabs.banking_engine.repository.CardRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.math.BigDecimal;
import java.util.HexFormat;

@Service
public class TransactionService {

    private final CardRepository cardRepository;
    private final TransactionLogService logService;
    private final CardSecurityService cardSecurity;

    public TransactionService(
            CardRepository cardRepository,
            TransactionLogService logService,
            CardSecurityService cardSecurity) {

        this.cardRepository = cardRepository;
        this.logService = logService;
        this.cardSecurity = cardSecurity;
    }

    private TransactionResponse result(
            TransactionRequest request,
            String status,
            String message,
            BigDecimal balance) {

        String cardId = null;

        if (request != null &&
                request.card_number() != null &&
                !request.card_number().isBlank()) {

            cardId = cardSecurity.generateCardId(
                request.card_number()
            );
        }

        logService.save(
            cardId,
            request == null ? null : request.amount(),
            request == null ? null : request.type(),
            status,
            message
        );

        return new TransactionResponse(
            status,
            message,
            balance
        );
    }

    @Transactional
    public TransactionResponse process(
            TransactionRequest request) {

        if (request == null ||
                request.card_number() == null ||
                request.pin() == null ||
                request.amount() == null ||
                request.type() == null ||
                request.card_number().isBlank() ||
                request.pin().isBlank()) {

            return result(
                request,
                "FAILED",
                "Missing required fields",
                null
            );
        }

        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return result(
                request,
                "FAILED",
                "Invalid amount",
                null
            );
        }

        if (!request.type().equals("withdraw") &&
                !request.type().equals("topup")) {

            return result(
                request,
                "FAILED",
                "Invalid transaction type",
                null
            );
        }

        String cardId = cardSecurity.generateCardId(
            request.card_number()
        );

        Card card = cardRepository
                .findById(cardId)
                .orElse(null);

        if (card == null) {
            return result(
                request,
                "FAILED",
                "Invalid card",
                null
            );
        }

        if (!"ACTIVE".equals(card.getStatus())) {
            return result(
                request,
                "FAILED",
                "Card is blocked",
                null
            );
        }

        if (!hashPin(request.pin()).equals(card.getPinHash())) {
            return result(
                request,
                "FAILED",
                "Invalid PIN",
                null
            );
        }

        BigDecimal balance = card.getBalance();
        BigDecimal amount = request.amount();

        if (request.type().equals("withdraw")) {

            if (balance.compareTo(amount) < 0) {
                return result(
                    request,
                    "FAILED",
                    "Insufficient balance",
                    balance
                );
            }

            balance = balance.subtract(amount);

        } else {
            balance = balance.add(amount);
        }

        card.setBalance(balance);
        cardRepository.save(card);

        return result(
            request,
            "SUCCESS",
            "Transaction successful",
            balance
        );
    }

    private String hashPin(String pin) {
        try {
            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                pin.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                "PIN hashing failed", e
            );
        }
    }
}
