
package com.paytabs.banking_engine.controller;

import com.paytabs.banking_engine.dto.TransactionHistoryResponse;
import com.paytabs.banking_engine.model.Card;
import com.paytabs.banking_engine.repository.CardRepository;
import com.paytabs.banking_engine.service.CardSecurityService;
import com.paytabs.banking_engine.service.CustomerCardService;
import com.paytabs.banking_engine.service.TransactionLogService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final CardRepository cardRepository;
    private final TransactionLogService logService;
    private final CustomerCardService customerCardService;
    private final CardSecurityService cardSecurity;

    public CustomerController(
            CardRepository cardRepository,
            TransactionLogService logService,
            CustomerCardService customerCardService,
            CardSecurityService cardSecurity) {

        this.cardRepository = cardRepository;
        this.logService = logService;
        this.customerCardService = customerCardService;
        this.cardSecurity = cardSecurity;
    }

    private String getCustomerCardId(Authentication auth) {
        String cardNumber =
            customerCardService.getCardNumber(auth.getName());

        return cardSecurity.generateCardId(cardNumber);
    }

    @GetMapping("/balance")
    public ResponseEntity<?> getBalance(Authentication auth) {

        Card card = cardRepository
            .findById(getCustomerCardId(auth))
            .orElse(null);

        if (card == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
            "cardNumber", card.getMaskedCardNumber(),
            "balance", card.getBalance(),
            "status", card.getStatus()
        ));
    }

    @GetMapping("/transactions")
    public List<TransactionHistoryResponse> getTransactions(
            Authentication auth) {

        return logService
            .getCardTransactions(getCustomerCardId(auth))
            .stream()
            .map(logService::toHistoryResponse)
            .toList();
    }
}
