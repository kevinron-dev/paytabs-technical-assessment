
package com.paytabs.banking_engine.service;

import com.paytabs.banking_engine.dto.TransactionHistoryResponse;
import com.paytabs.banking_engine.model.TransactionLog;
import com.paytabs.banking_engine.model.Card;
import com.paytabs.banking_engine.repository.CardRepository;
import com.paytabs.banking_engine.repository.TransactionLogRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionLogService {

    private final TransactionLogRepository repository;
    private final CardRepository cardRepository;
    private final CardSecurityService cardSecurityService;

    public TransactionLogService(
            TransactionLogRepository repository,
            CardRepository cardRepository,
            CardSecurityService cardSecurityService) {

        this.repository = repository;
        this.cardRepository = cardRepository;
        this.cardSecurityService = cardSecurityService;
    }

    // Existing method: used by transaction processing.
    public void save(
            String cardId,
            BigDecimal amount,
            String type,
            String status,
            String message) {

        TransactionLog log = new TransactionLog(
                cardId,
                amount,
                type,
                status,
                message
        );

        repository.save(log);
    }

    // New method: records a router-declined transaction.
    public void saveRouterDecline(
            String cardNumber,
            BigDecimal amount,
            String type) {

        if (cardNumber == null ||
                !cardNumber.matches("\\d{16}") ||
                amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0 ||
                (!"withdraw".equals(type) &&
                 !"topup".equals(type)) ||
                cardNumber.startsWith("4")) {
            throw new IllegalArgumentException(
                    "Invalid unsupported-range audit event"
            );
        }

        String cardId =
                cardSecurityService.generateCardId(cardNumber);

        String masked =
                "**** **** **** " +
                cardNumber.substring(cardNumber.length() - 4);

        TransactionLog log = new TransactionLog(
                cardId,
                amount,
                type,
                "FAILED",
                "Card range not supported"
        );

        log.setMaskedCardNumber(masked);

        repository.save(log);
    }

    public List<TransactionLog> getAllTransactions() {
        return repository.findAll();
    }

    public List<TransactionLog> getCardTransactions(
            String cardId) {

        return repository.findByCardNumber(cardId);
    }

    public TransactionHistoryResponse toHistoryResponse(
            TransactionLog log) {

        String masked = log.getMaskedCardNumber();

        if (masked == null) {
            masked = "UNKNOWN";

            String cardId = log.getCardNumber();

            if (cardId != null) {
                Card card = cardRepository.findById(cardId)
                        .orElse(null);

                if (card != null) {
                    masked = card.getMaskedCardNumber();
                }
            }
        }

        return TransactionHistoryResponse.from(log, masked);
    }
}
