
package com.paytabs.banking_engine.controller;

import com.paytabs.banking_engine.dto.TransactionHistoryResponse;
import com.paytabs.banking_engine.service.CardSecurityService;
import com.paytabs.banking_engine.service.TransactionLogService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionHistoryController {

    private final TransactionLogService logService;
    private final CardSecurityService cardSecurity;

    public TransactionHistoryController(
            TransactionLogService logService,
            CardSecurityService cardSecurity) {

        this.logService = logService;
        this.cardSecurity = cardSecurity;
    }

    @GetMapping
    public List<TransactionHistoryResponse> getAllTransactions() {

        return logService.getAllTransactions()
            .stream()
            .map(logService::toHistoryResponse)
            .toList();
    }

    @GetMapping("/card/{cardNumber}")
    public List<TransactionHistoryResponse> getCardTransactions(
            @PathVariable String cardNumber) {

        String cardId = cardSecurity.generateCardId(cardNumber);

        return logService.getCardTransactions(cardId)
            .stream()
            .map(logService::toHistoryResponse)
            .toList();
    }
}
